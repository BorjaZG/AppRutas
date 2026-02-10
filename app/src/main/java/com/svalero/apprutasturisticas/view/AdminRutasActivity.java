package com.svalero.apprutasturisticas.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.api.ApiService;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.dto.RutaDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminRutasActivity extends BaseMenuActivity
        implements AdminRutasAdapter.Listener {

    private ApiService api;
    private AdminRutasAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_rutas);
        setTitle("Admin Rutas");

        api = RetrofitClient.getApiService();

        RecyclerView rv = findViewById(R.id.rv_admin_rutas);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminRutasAdapter(this);
        rv.setAdapter(adapter);

        Button btnCrear = findViewById(R.id.btn_crear_ruta);
        btnCrear.setOnClickListener(v -> {
            Intent i = new Intent(this, RutaFormActivity.class);
            startActivity(i);
        });

        cargarRutas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarRutas();
    }

    private void cargarRutas() {
        // API NUEVA: getRutas(dificultad, publica, titulo)
        api.getRutas("", null, "").enqueue(new Callback<List<RutaDto>>() {
            @Override
            public void onResponse(Call<List<RutaDto>> call,
                                   Response<List<RutaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setData(response.body());
                } else {
                    toast("GET rutas error " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<RutaDto>> call, Throwable t) {
                toast("GET rutas fallo: " + t.getMessage());
            }
        });
    }

    @Override
    public void onEliminar(RutaDto ruta) {
        if (ruta == null || ruta.getId() == null) {
            toast("Ruta sin ID");
            return;
        }

        // ✅ NUEVO: AlertDialog de confirmación
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminacion)
                .setMessage(getString(R.string.mensaje_eliminar_ruta, ruta.getTitulo()))
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    // Usuario confirmó, ejecutar DELETE
                    ejecutarEliminarRuta(ruta);
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    /**
     * Método extraído que ejecuta la eliminación después de confirmar
     */
    private void ejecutarEliminarRuta(RutaDto ruta) {
        api.deleteRuta(ruta.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call,
                                   Response<Void> response) {
                if (response.isSuccessful()) {
                    toast(getString(R.string.ruta_eliminada));
                    cargarRutas();
                } else {
                    toast("DELETE error " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                toast("DELETE fallo: " + t.getMessage());
            }
        });
    }

    @Override
    public void onEditar(RutaDto ruta) {
        Intent i = new Intent(this, RutaFormActivity.class);
        i.putExtra(RutaFormActivity.EXTRA_RUTA, ruta);
        startActivity(i);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}