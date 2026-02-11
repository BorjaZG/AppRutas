package com.svalero.apprutasturisticas.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.domain.PuntoLocalEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PuntosLocalAdapter extends RecyclerView.Adapter<PuntosLocalAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(PuntoLocalEntity punto);
        void onDelete(PuntoLocalEntity punto);
        void onToggleVisitado(PuntoLocalEntity punto, boolean visitado);
    }

    private final Listener listener;
    private final List<PuntoLocalEntity> data = new ArrayList<>();

    public PuntosLocalAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<PuntoLocalEntity> nuevos) {
        data.clear();
        if (nuevos != null) {
            data.addAll(nuevos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_punto_local, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        PuntoLocalEntity punto = data.get(position);

        h.tvNombre.setText(punto.getNombre());

        String coords = String.format(Locale.getDefault(),
                "Lat: %.4f · Lng: %.4f",
                punto.getLatitud(),
                punto.getLongitud());
        h.tvCoords.setText(coords);

        h.cbVisitado.setChecked(punto.isVisitado());
        h.cbVisitado.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onToggleVisitado(punto, isChecked);
            }
        });

        // ✅ CORREGIDO: MaterialButton en lugar de ImageView
        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(punto);
            }
        });

        // Click en la card para editar
        h.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(punto);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvCoords;
        CheckBox cbVisitado;
        MaterialButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvCoords = itemView.findViewById(R.id.tv_coords);
            cbVisitado = itemView.findViewById(R.id.cb_visitado);
            btnDelete = itemView.findViewById(R.id.iv_delete);
        }
    }
}