package com.svalero.apprutasturisticas.contract;

import com.svalero.apprutasturisticas.dto.RutaDto;

import java.util.List;

public interface RutaListContract {

    interface View {
        void showRutas(List<RutaDto> rutas);
        void showMessage(String message);
    }

    interface Presenter {
        void loadRutas();
    }
}