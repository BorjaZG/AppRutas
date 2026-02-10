package com.svalero.apprutasturisticas.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.dto.PuntoInteresDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PuntosInteresListAdapter extends RecyclerView.Adapter<PuntosInteresListAdapter.VH> {

    private final List<PuntoInteresDto> data = new ArrayList<>();

    public void setData(List<PuntoInteresDto> nuevos) {
        data.clear();
        if (nuevos != null) data.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_punto_interes, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        PuntoInteresDto p = data.get(position);

        h.tvNombre.setText(p.getNombre());

        String info = String.format(Locale.getDefault(),
                "Lat: %.4f · Lng: %.4f · Score: %.1f · %s · %s",
                p.getLatitud(),
                p.getLongitud(),
                p.getPuntuacionMedia(),
                p.isAbiertoActualmente() ? "Abierto" : "Cerrado",
                p.getCategoriaId()
        );

        h.tvInfo.setText(info);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvNombre, tvInfo;
        VH(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_pi_nombre);
            tvInfo = itemView.findViewById(R.id.tv_pi_info);
        }
    }
}
