package com.svalero.apprutasturisticas.view;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.content.res.AppCompatResources;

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

    private MapView mapView;
    private PointAnnotationManager pointAnnotationManager;
    private MapsPresenter presenter;

    // Room
    private AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Cache
    private List<PuntoInteresDto> puntosApiCache = new ArrayList<>();
    private List<PuntoLocalEntity> puntosLocalCache = new ArrayList<>();

    // Iconos (creados 1 vez)
    private Bitmap iconApi;
    private Bitmap iconLocal;

    // Para mostrar nombre al tocar (id annotation -> nombre)
    private final Map<Long, String> annotationNameMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        setTitle(getString(R.string.menu_mapa));

        db = AppDatabase.getInstance(this);

        mapView = findViewById(R.id.mapView);
        presenter = new MapsPresenter(this);

        iconApi = bitmapFromDrawableRes(android.R.drawable.ic_menu_myplaces);
        iconLocal = bitmapFromDrawableRes(android.R.drawable.star_big_on);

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

            // 1) Cargar locales sin bloquear UI
            cargarLocalesYRepintar();

            // 2) Cargar API
            presenter.loadPuntos();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Al volver del formulario de puntos locales, refresca
        cargarLocalesYRepintar();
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

        pintarApi(puntosApiCache);
        pintarLocales(puntosLocalCache);

        // Centrado con prioridad: API -> Local -> Zaragoza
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

    private void pintarApi(List<PuntoInteresDto> puntos) {
        if (puntos == null || puntos.isEmpty()) return;

        for (PuntoInteresDto p : puntos) {
            PointAnnotationOptions opts = new PointAnnotationOptions()
                    .withPoint(Point.fromLngLat(p.getLongitud(), p.getLatitud()))
                    .withIconImage(iconApi); // NO texto

            PointAnnotation ann = pointAnnotationManager.create(opts);
            annotationNameMap.put(ann.getId(), "Punto de interés: " + p.getNombre());
        }
    }

    private void pintarLocales(List<PuntoLocalEntity> locales) {
        if (locales == null || locales.isEmpty()) return;

        for (PuntoLocalEntity p : locales) {
            PointAnnotationOptions opts = new PointAnnotationOptions()
                    .withPoint(Point.fromLngLat(p.getLongitud(), p.getLatitud()))
                    .withIconImage(iconLocal); // NO texto

            PointAnnotation ann = pointAnnotationManager.create(opts);

            String nombre = p.getNombre();
            if (p.isVisitado()) nombre = "Visitado: " + nombre;

            annotationNameMap.put(ann.getId(), " " + nombre);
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
        executor.shutdownNow();
        if (mapView != null) mapView.onDestroy();
        super.onDestroy();
    }
}