package com.svalero.apprutasturisticas.contract;

import com.svalero.apprutasturisticas.dto.PuntoInteresDto;

import java.util.List;

public interface MapsContract {

    interface View {
        void showPuntos(List<PuntoInteresDto> puntos);
        void showMessage(String message);
    }

    interface Presenter {
        void loadPuntos();
    }
}