package com.svalero.apprutasturisticas.presenter;

import com.svalero.apprutasturisticas.api.ApiService;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.contract.AddRutaContract;
import com.svalero.apprutasturisticas.dto.RutaDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddRutaPresenter implements AddRutaContract.Presenter {

    private final AddRutaContract.View view;
    private final ApiService api;

    public AddRutaPresenter(AddRutaContract.View view) {
        this.view = view;
        this.api = RetrofitClient.getApiService();
    }

    @Override
    public void addRuta(RutaDto ruta) {
        // ✅ ruta debe incluir: titulo, fechaRealizacion, usuarioId, puntosIds, etc.
        api.addRuta(ruta).enqueue(new Callback<RutaDto>() {
            @Override
            public void onResponse(Call<RutaDto> call, Response<RutaDto> response) {
                if (response.isSuccessful()) {
                    view.showSuccess("Ruta guardada correctamente");
                } else {
                    view.showError("Error al guardar: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<RutaDto> call, Throwable t) {
                view.showError("Fallo de conexión: " + t.getMessage());
            }
        });
    }
}