package com.svalero.apprutasturisticas.view;

import android.os.Bundle;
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

public class PuntosInteresListActivity extends BaseMenuActivity {

    private RecyclerView rv;
    private PuntosInteresListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_puntos_interes_list);
        setTitle("Puntos de interés");

        rv = findViewById(R.id.rv_puntos_interes);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PuntosInteresListAdapter();
        rv.setAdapter(adapter);

        cargar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        RetrofitClient.getApiService()
                .getPuntos(null, null, null, "", null)
                .enqueue(new Callback<List<PuntoInteresDto>>() {
                    @Override
                    public void onResponse(Call<List<PuntoInteresDto>> call, Response<List<PuntoInteresDto>> response) {
                        if (response.isSuccessful()) {
                            adapter.setData(response.body());
                        } else {
                            Toast.makeText(PuntosInteresListActivity.this,
                                    "Error cargando puntos: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<PuntoInteresDto>> call, Throwable t) {
                        Toast.makeText(PuntosInteresListActivity.this,
                                "Fallo de red: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
