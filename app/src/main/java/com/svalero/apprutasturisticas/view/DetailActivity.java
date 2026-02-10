package com.svalero.apprutasturisticas.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


import com.mapbox.geojson.Point;
import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.MapView;
import com.mapbox.maps.Style;
import com.mapbox.maps.plugin.annotation.AnnotationConfig;
import com.mapbox.maps.plugin.annotation.AnnotationPlugin;
import com.mapbox.maps.plugin.annotation.AnnotationPluginImplKt;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions;
import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.api.ApiService;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.dto.RutaDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends BaseMenuActivity {

    private MapView mapView;
    private PointAnnotationManager pointAnnotationManager;

    private TextView tvTitulo, tvInfo;
    private Button btnFav;

    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        long rutaId = getIntent().getLongExtra("ruta_id", -1);
        if (rutaId == -1) {
            Toast.makeText(this, "No se recibió ruta_id", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitulo = findViewById(R.id.tv_detail_titulo);
        tvInfo = findViewById(R.id.tv_detail_info);
        btnFav = findViewById(R.id.btn_favorite);

        api = RetrofitClient.getClient().create(ApiService.class);

        // MAPA (debe existir mapViewDetail en el XML)
        mapView = findViewById(R.id.mapViewDetail);
        mapView.getMapboxMap().loadStyleUri(Style.MAPBOX_STREETS, style -> {
            AnnotationPlugin annotationPlugin = AnnotationPluginImplKt.getAnnotations(mapView);
            pointAnnotationManager = PointAnnotationManagerKt.createPointAnnotationManager(annotationPlugin, new AnnotationConfig());

            Point zaragoza = Point.fromLngLat(-0.8891, 41.6488);
            pointAnnotationManager.create(new PointAnnotationOptions().withPoint(zaragoza).withTextField("Zaragoza"));
            mapView.getMapboxMap().setCamera(new CameraOptions.Builder().center(zaragoza).zoom(11.5).build());
        });

        // Cargar ruta real por API
        api.getRuta(rutaId).enqueue(new Callback<RutaDto>() {
            @Override
            public void onResponse(Call<RutaDto> call, Response<RutaDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RutaDto ruta = response.body();
                    tvTitulo.setText(ruta.getTitulo());

                    String info = "Dificultad: " + ruta.getDificultad()
                            + " | " + ruta.getDistanciaKm() + " km"
                            + " | " + ruta.getDuracionMinutos() + " min";
                    tvInfo.setText(info);
                } else {
                    Toast.makeText(DetailActivity.this, "Error ruta: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RutaDto> call, Throwable t) {
                Toast.makeText(DetailActivity.this, "Fallo red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnFav.setOnClickListener(v -> Toast.makeText(this, "Favoritos offline (Room) luego", Toast.LENGTH_SHORT).show());
    }

    @Override protected void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override protected void onStop() { if (mapView != null) mapView.onStop(); super.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }
    @Override protected void onDestroy() { if (mapView != null) mapView.onDestroy(); super.onDestroy(); }
}
