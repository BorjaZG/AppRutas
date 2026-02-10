package com.svalero.apprutasturisticas.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.domain.PuntoLocalEntity;

import java.util.ArrayList;
import java.util.List;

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
        if (nuevos != null) data.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_punto_local, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        PuntoLocalEntity p = data.get(position);

        h.tvNombre.setText(p.getNombre());
        h.tvCoords.setText(p.getLatitud() + ", " + p.getLongitud());

        h.cbVisitado.setOnCheckedChangeListener(null);
        h.cbVisitado.setChecked(p.isVisitado());

        h.itemView.setOnClickListener(v -> listener.onEdit(p));
        h.ivDelete.setOnClickListener(v -> listener.onDelete(p));

        h.cbVisitado.setOnCheckedChangeListener((buttonView, isChecked) -> {
            listener.onToggleVisitado(p, isChecked);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCoords;
        CheckBox cbVisitado;
        ImageView ivDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvCoords = itemView.findViewById(R.id.tv_coords);
            cbVisitado = itemView.findViewById(R.id.cb_visitado);
            ivDelete = itemView.findViewById(R.id.iv_delete);
        }
    }
}