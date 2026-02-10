package com.svalero.apprutasturisticas.presenter;

import com.svalero.apprutasturisticas.api.ApiService;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.contract.MapsContract;
import com.svalero.apprutasturisticas.dto.PuntoInteresDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapsPresenter implements MapsContract.Presenter {

    private final MapsContract.View view;
    private final ApiService api;

    public MapsPresenter(MapsContract.View view) {
        this.view = view;
        this.api = RetrofitClient.getApiService();
    }

    @Override
    public void loadPuntos() {
        // API NUEVA: /puntos?categoriaId&abiertoActualmente&abierto&nombre&puntuacionMedia
        // sin filtros:
        api.getPuntos(null, null, null, "", null).enqueue(new Callback<List<PuntoInteresDto>>() {
            @Override
            public void onResponse(Call<List<PuntoInteresDto>> call, Response<List<PuntoInteresDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    view.showPuntos(response.body());
                } else {
                    view.showMessage("Error cargando puntos: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<PuntoInteresDto>> call, Throwable t) {
                view.showMessage("Fallo de red: " + t.getMessage());
            }
        });
    }

    // (Opcional) filtros para el mapa
    public void loadPuntosFiltered(Long categoriaId, Boolean abiertoActualmente, String nombre, Float puntuacionMedia) {
        api.getPuntos(categoriaId, abiertoActualmente, null, nombre, puntuacionMedia)
                .enqueue(new Callback<List<PuntoInteresDto>>() {
                    @Override
                    public void onResponse(Call<List<PuntoInteresDto>> call, Response<List<PuntoInteresDto>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            view.showPuntos(response.body());
                        } else {
                            view.showMessage("Error cargando puntos: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<PuntoInteresDto>> call, Throwable t) {
                        view.showMessage("Fallo de red: " + t.getMessage());
                    }
                });
    }
}
