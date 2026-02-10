package com.svalero.apprutasturisticas.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.dto.PuntoInteresDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PuntosApiListActivity extends BaseMenuActivity implements PuntoApiAdapter.Listener {

    private PuntoApiAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_puntos_api_list);
        setTitle("Puntos de interés (API)");

        RecyclerView rv = findViewById(R.id.rv_puntos_api);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PuntoApiAdapter(this);
        rv.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btn_add_punto_api);
        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, PuntoApiFormActivity.class));
        });

        cargar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        // usamos el getPuntos con nulls para traer todo
        RetrofitClient.getApiService().getPuntos(null, null, null, "", null).enqueue(new Callback<List<PuntoInteresDto>>() {
            @Override
            public void onResponse(Call<List<PuntoInteresDto>> call, Response<List<PuntoInteresDto>> response) {
                if (response.isSuccessful()) {
                    adapter.setData(response.body());
                } else {
                    Toast.makeText(PuntosApiListActivity.this, "Error cargando puntos: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<PuntoInteresDto>> call, Throwable t) {
                Toast.makeText(PuntosApiListActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEdit(PuntoInteresDto p) {
        Intent i = new Intent(this, PuntoApiFormActivity.class);
        i.putExtra("punto", p); // Serializable
        startActivity(i);
    }

    @Override
    public void onDelete(PuntoInteresDto p) {
        RetrofitClient.getApiService().deletePunto(p.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(PuntosApiListActivity.this, "Eliminado", Toast.LENGTH_SHORT).show();
                    cargar();
                } else {
                    Toast.makeText(PuntosApiListActivity.this, "No se pudo borrar: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(PuntosApiListActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
