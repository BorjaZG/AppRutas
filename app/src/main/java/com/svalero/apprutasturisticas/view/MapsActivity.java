package com.svalero.apprutasturisticas.view;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.mapbox.geojson.Point;
import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.MapView;
import com.mapbox.maps.Style;
import com.mapbox.maps.plugin.annotation.AnnotationConfig;
import com.mapbox.maps.plugin.annotation.AnnotationPlugin;
import com.mapbox.maps.plugin.annotation.AnnotationPluginImplKt;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions;
import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.contract.MapsContract;
import com.svalero.apprutasturisticas.db.AppDatabase;
import com.svalero.apprutasturisticas.domain.PuntoLocalEntity;
import com.svalero.apprutasturisticas.dto.PuntoInteresDto;
import com.svalero.apprutasturisticas.presenter.MapsPresenter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapsActivity extends BaseMenuActivity implements MapsContract.View {

    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private MapView mapView;
    private PointAnnotationManager pointAnnotationManager;
    private MapsPresenter presenter;

    // ✅ GPS
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Point miUbicacion = null;
    private PointAnnotation miUbicacionAnnotation = null;
    private boolean ubicacionObtenida = false;

    // Room
    private AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Cache
    private List<PuntoInteresDto> puntosApiCache = new ArrayList<>();
    private List<PuntoLocalEntity> puntosLocalCache = new ArrayList<>();

    // Iconos (creados 1 vez)
    private Bitmap iconApi;
    private Bitmap iconLocal;
    private Bitmap iconMiUbicacion;

    // Para mostrar nombre al tocar (id annotation -> nombre)
    private final Map<Long, String> annotationNameMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        setTitle(getString(R.string.menu_mapa));

        db = AppDatabase.getInstance(this);

        // ✅ Inicializar GPS
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        configurarLocationCallback();

        mapView = findViewById(R.id.mapView);
        presenter = new MapsPresenter(this);

        iconApi = bitmapFromDrawableRes(android.R.drawable.ic_menu_myplaces);
        iconLocal = bitmapFromDrawableRes(android.R.drawable.star_big_on);
        iconMiUbicacion = bitmapFromDrawableRes(android.R.drawable.ic_menu_mylocation);

        mapView.getMapboxMap().loadStyleUri(Style.MAPBOX_STREETS, style -> {
            AnnotationPlugin annotationPlugin = AnnotationPluginImplKt.getAnnotations(mapView);
            pointAnnotationManager = PointAnnotationManagerKt.createPointAnnotationManager(
                    annotationPlugin, new AnnotationConfig()
            );

            // Listener: al tocar un punto -> Toast con el nombre
            pointAnnotationManager.addClickListener(annotation -> {
                String name = annotationNameMap.get(annotation.getId());
                if (name == null) name = "Punto";
                Toast.makeText(this, name, Toast.LENGTH_SHORT).show();
                return true;
            });

            // ✅ 1) Obtener ubicación actual primero
            obtenerUbicacionActual();

            // 2) Cargar locales sin bloquear UI
            cargarLocalesYRepintar();

            // 3) Cargar API
            presenter.loadPuntos();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarLocalesYRepintar();
        // ✅ Reiniciar actualizaciones de ubicación
        obtenerUbicacionActual();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // ✅ Detener actualizaciones cuando no está visible
        detenerActualizacionesUbicacion();
    }

    // ✅ ===== GPS - UBICACIÓN ACTUAL =====

    /**
     * Configurar callback que se ejecuta cuando se obtiene ubicación
     */
    private void configurarLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult.getLastLocation() != null) {
                    android.location.Location location = locationResult.getLastLocation();
                    miUbicacion = Point.fromLngLat(location.getLongitude(), location.getLatitude());

                    if (!ubicacionObtenida) {
                        ubicacionObtenida = true;
                        Toast.makeText(MapsActivity.this, "📍 Ubicación obtenida", Toast.LENGTH_SHORT).show();
                        // ✅ Centrar solo la primera vez
                        centrar(miUbicacion, 14.0);
                    }

                    repintarTodo();

                    // ✅ Detener después de obtener la primera ubicación
                    detenerActualizacionesUbicacion();
                }
            }
        };
    }

    /**
     * Solicitar ubicación actual
     */
    private void obtenerUbicacionActual() {
        // Verificar permisos
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // Solicitar permisos
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        // ✅ MEJORADO: Primero intentar última ubicación conocida
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        // Tenemos ubicación en caché
                        miUbicacion = Point.fromLngLat(location.getLongitude(), location.getLatitude());
                        ubicacionObtenida = true;
                        repintarTodo();
                        centrar(miUbicacion, 14.0);
                        Toast.makeText(this, "📍 Ubicación obtenida (caché)", Toast.LENGTH_SHORT).show();
                    } else {
                        // ✅ No hay caché, solicitar actualización activa
                        solicitarActualizacionUbicacion();
                    }
                })
                .addOnFailureListener(this, e -> {
                    // Error, intentar actualización activa
                    solicitarActualizacionUbicacion();
                });
    }

    /**
     * ✅ NUEVO: Solicitar actualización activa de ubicación
     */
    private void solicitarActualizacionUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Toast.makeText(this, "🔍 Obteniendo ubicación...", Toast.LENGTH_SHORT).show();

        // Configurar solicitud de ubicación
        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, // Máxima precisión
                10000 // Intervalo de 10 segundos
        )
                .setMinUpdateIntervalMillis(5000) // Mínimo 5 segundos entre actualizaciones
                .setMaxUpdates(1) // Solo queremos 1 actualización
                .build();

        // Solicitar actualizaciones
        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
        );
    }

    /**
     * ✅ Detener actualizaciones de ubicación
     */
    private void detenerActualizacionesUbicacion() {
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso concedido, obtener ubicación
                Toast.makeText(this, "✅ Permiso concedido", Toast.LENGTH_SHORT).show();
                obtenerUbicacionActual();
            } else {
                Toast.makeText(this, "❌ Permiso de ubicación denegado", Toast.LENGTH_LONG).show();
            }
        }
    }

    // ===== MVP API =====
    @Override
    public void showPuntos(List<PuntoInteresDto> puntos) {
        puntosApiCache = (puntos == null) ? new ArrayList<>() : puntos;
        repintarTodo();
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // ===== Room Locales =====
    private void cargarLocalesYRepintar() {
        executor.execute(() -> {
            try {
                List<PuntoLocalEntity> locales = db.puntoLocalDao().getAll();
                puntosLocalCache = (locales == null) ? new ArrayList<>() : locales;
            } catch (Exception e) {
                puntosLocalCache = new ArrayList<>();
            }
            runOnUiThread(this::repintarTodo);
        });
    }

    // ===== Pintado =====
    private void repintarTodo() {
        if (pointAnnotationManager == null) return;

        pointAnnotationManager.deleteAll();
        annotationNameMap.clear();

        // 1) Pintar MI UBICACIÓN PRIMERO (para que esté siempre visible)
        pintarMiUbicacion();

        // 2) Pintar otros puntos
        pintarApi(puntosApiCache);
        pintarLocales(puntosLocalCache);

        // ✅ Solo centrar si NO se ha obtenido ubicación aún
        if (!ubicacionObtenida) {
            if (puntosApiCache != null && !puntosApiCache.isEmpty()) {
                PuntoInteresDto p0 = puntosApiCache.get(0);
                centrar(Point.fromLngLat(p0.getLongitud(), p0.getLatitud()), 13.5);
            } else if (puntosLocalCache != null && !puntosLocalCache.isEmpty()) {
                PuntoLocalEntity l0 = puntosLocalCache.get(0);
                centrar(Point.fromLngLat(l0.getLongitud(), l0.getLatitud()), 13.5);
            } else {
                centrar(Point.fromLngLat(-0.8891, 41.6488), 11.5); // Zaragoza
            }
        }
    }

    private void pintarMiUbicacion() {
        if (miUbicacion == null || pointAnnotationManager == null) return;

        PointAnnotationOptions opts = new PointAnnotationOptions()
                .withPoint(miUbicacion)
                .withIconImage(iconMiUbicacion);

        miUbicacionAnnotation = pointAnnotationManager.create(opts);
        annotationNameMap.put(miUbicacionAnnotation.getId(), "📍 Mi ubicación");
    }

    private void pintarApi(List<PuntoInteresDto> puntos) {
        if (puntos == null || puntos.isEmpty()) return;

        for (PuntoInteresDto p : puntos) {
            PointAnnotationOptions opts = new PointAnnotationOptions()
                    .withPoint(Point.fromLngLat(p.getLongitud(), p.getLatitud()))
                    .withIconImage(iconApi);

            PointAnnotation ann = pointAnnotationManager.create(opts);
            annotationNameMap.put(ann.getId(), "🗺️ " + p.getNombre());
        }
    }

    private void pintarLocales(List<PuntoLocalEntity> locales) {
        if (locales == null || locales.isEmpty()) return;

        for (PuntoLocalEntity p : locales) {
            PointAnnotationOptions opts = new PointAnnotationOptions()
                    .withPoint(Point.fromLngLat(p.getLongitud(), p.getLatitud()))
                    .withIconImage(iconLocal);

            PointAnnotation ann = pointAnnotationManager.create(opts);

            String nombre = p.getNombre();
            if (p.isVisitado()) {
                nombre = "✅ " + nombre;
            } else {
                nombre = "⭐ " + nombre;
            }

            annotationNameMap.put(ann.getId(), nombre);
        }
    }

    private void centrar(Point point, double zoom) {
        if (mapView == null) return;
        mapView.getMapboxMap().setCamera(
                new CameraOptions.Builder()
                        .center(point)
                        .zoom(zoom)
                        .build()
        );
    }

    private Bitmap bitmapFromDrawableRes(int resId) {
        Drawable drawable = AppCompatResources.getDrawable(this, resId);
        if (drawable instanceof BitmapDrawable) return ((BitmapDrawable) drawable).getBitmap();

        Bitmap bitmap = Bitmap.createBitmap(
                drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(),
                Bitmap.Config.ARGB_8888
        );
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    // ===== Ciclo de vida =====
    @Override protected void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override protected void onStop() { if (mapView != null) mapView.onStop(); super.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }

    @Override
    protected void onDestroy() {
        detenerActualizacionesUbicacion();
        executor.shutdownNow();
        if (mapView != null) mapView.onDestroy();
        super.onDestroy();
    }
}