package com.svalero.apprutasturisticas.contract;

import com.svalero.apprutasturisticas.dto.RutaDto;

public interface AddRutaContract {

    interface View {
        void showSuccess(String message);
        void showError(String message);
    }

    interface Presenter {
        void addRuta(RutaDto ruta);
    }
}