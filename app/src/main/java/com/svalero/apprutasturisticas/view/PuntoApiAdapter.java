package com.svalero.apprutasturisticas.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.dto.PuntoInteresDto;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;


public class PuntoApiAdapter extends RecyclerView.Adapter<PuntoApiAdapter.VH> {

    private Map<Long, String> categoriasMap = new HashMap<>();

    public void setCategoriasMap(Map<Long, String> map) {
        categoriasMap = (map != null) ? map : new HashMap<>();
        notifyDataSetChanged();
    }

    public interface Listener {
        void onEdit(PuntoInteresDto p);
        void onDelete(PuntoInteresDto p);
    }

    private final Listener listener;
    private final List<PuntoInteresDto> data = new ArrayList<>();

    public PuntoApiAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<PuntoInteresDto> nuevos) {
        data.clear();
        if (nuevos != null) data.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_punto_api, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        PuntoInteresDto p = data.get(position);

        h.tvNombre.setText(p.getNombre());

        String nombreCat = "Sin categoría";
        Long catId = p.getCategoriaId();
        if (catId != null && categoriasMap.containsKey(catId)) {
            nombreCat = categoriasMap.get(catId);
        }

        String info = String.format(Locale.getDefault(),
                "Lat: %.4f · Lng: %.4f · Score: %.1f · %s · %s",
                p.getLatitud(),
                p.getLongitud(),
                p.getPuntuacionMedia(),
                p.isAbiertoActualmente() ? "Abierto" : "Cerrado",
                p.getCategoriaId()
        );

        h.tvInfo.setText(info);

        h.btnEdit.setOnClickListener(v -> listener.onEdit(p));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(p));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvNombre, tvInfo;
        Button btnEdit, btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_punto_nombre);
            tvInfo = itemView.findViewById(R.id.tv_punto_info);
            btnEdit = itemView.findViewById(R.id.btn_punto_edit);
            btnDelete = itemView.findViewById(R.id.btn_punto_delete);
        }
    }
}