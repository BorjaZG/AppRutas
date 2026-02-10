package com.svalero.apprutasturisticas.presenter;

import com.svalero.apprutasturisticas.api.ApiService;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.contract.RutaListContract;
import com.svalero.apprutasturisticas.dto.RutaDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RutaListPresenter implements RutaListContract.Presenter {

    private final RutaListContract.View view;
    private final ApiService api;

    public RutaListPresenter(RutaListContract.View view) {
        this.view = view;
        this.api = RetrofitClient.getApiService();
    }

    @Override
    public void loadRutas() {
        // API NUEVA: /rutas?dificultad&publica&titulo
        // si no filtras, pasamos "" y null como en el controller (defaultValue = "")
        api.getRutas("", null, "").enqueue(new Callback<List<RutaDto>>() {
            @Override
            public void onResponse(Call<List<RutaDto>> call, Response<List<RutaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    view.showRutas(response.body());
                } else {
                    view.showMessage("Error cargando rutas: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<RutaDto>> call, Throwable t) {
                view.showMessage("Fallo de red: " + t.getMessage());
            }
        });
    }

    // (Opcional) si tu UI tiene filtros, añade un método extra:
    public void loadRutasFiltered(String dificultad, Boolean publica, String titulo) {
        api.getRutas(dificultad, publica, titulo).enqueue(new Callback<List<RutaDto>>() {
            @Override
            public void onResponse(Call<List<RutaDto>> call, Response<List<RutaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    view.showRutas(response.body());
                } else {
                    view.showMessage("Error cargando rutas: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<RutaDto>> call, Throwable t) {
                view.showMessage("Fallo de red: " + t.getMessage());
            }
        });
    }
}