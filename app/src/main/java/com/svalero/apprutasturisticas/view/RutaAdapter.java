package com.svalero.apprutasturisticas.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.dto.RutaDto;

import java.util.ArrayList;
import java.util.List;

public class RutaAdapter extends RecyclerView.Adapter<RutaAdapter.RutaVH> {

    public interface OnRutaClickListener {
        void onRutaClick(RutaDto ruta);
    }

    private final List<RutaDto> data = new ArrayList<>();
    private final OnRutaClickListener listener;

    public RutaAdapter(OnRutaClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<RutaDto> rutas) {
        data.clear();
        if (rutas != null) data.addAll(rutas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RutaVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ruta, parent, false);
        return new RutaVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RutaVH holder, int position) {
        RutaDto r = data.get(position);

        holder.tvTitulo.setText(r.getTitulo());

        String info = r.getDificultad() + " · " + r.getDistanciaKm() + " km · " + r.getDuracionMinutos() + " min";
        holder.tvInfo.setText(info);

        holder.tvFecha.setText("Fecha: " + r.getFechaRealizacion());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRutaClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class RutaVH extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvInfo, tvFecha;

        RutaVH(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvInfo = itemView.findViewById(R.id.tvInfo);
            tvFecha = itemView.findViewById(R.id.tvFecha);
        }
    }
}
