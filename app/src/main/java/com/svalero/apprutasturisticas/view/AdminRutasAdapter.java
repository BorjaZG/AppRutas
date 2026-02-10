package com.svalero.apprutasturisticas.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.dto.RutaDto;

import java.util.ArrayList;
import java.util.List;

public class AdminRutasAdapter extends RecyclerView.Adapter<AdminRutasAdapter.VH> {

    public interface Listener {
        void onEditar(RutaDto ruta);
        void onEliminar(RutaDto ruta);
    }

    private final Listener listener;
    private final List<RutaDto> data = new ArrayList<>();

    public AdminRutasAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<RutaDto> rutas) {
        data.clear();
        if (rutas != null) data.addAll(rutas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_ruta, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        RutaDto r = data.get(position);

        h.tvTitulo.setText(r.getTitulo());

        String info = "ID: " + r.getId()
                + " | " + r.getDificultad()
                + " | " + r.getDistanciaKm() + " km"
                + " | " + r.getDuracionMinutos() + " min";
        h.tvInfo.setText(info);

        h.btnEditar.setOnClickListener(v -> listener.onEditar(r));
        h.btnEliminar.setOnClickListener(v -> listener.onEliminar(r));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvInfo;
        Button btnEditar, btnEliminar;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tv_titulo);
            tvInfo = itemView.findViewById(R.id.tv_info);
            btnEditar = itemView.findViewById(R.id.btn_editar);
            btnEliminar = itemView.findViewById(R.id.btn_eliminar);
        }
    }
}