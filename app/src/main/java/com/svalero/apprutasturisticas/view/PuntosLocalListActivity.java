package com.svalero.apprutasturisticas.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.db.AppDatabase;
import com.svalero.apprutasturisticas.domain.PuntoLocalEntity;

import java.util.List;

public class PuntosLocalListActivity extends BaseMenuActivity implements PuntosLocalAdapter.Listener {

    private AppDatabase db;
    private PuntosLocalAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_puntos_local_list);
        setTitle(getString(R.string.menu_puntos_local));

        db = AppDatabase.getInstance(this);

        RecyclerView rv = findViewById(R.id.rv_puntos_local);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PuntosLocalAdapter(this);
        rv.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btn_add_local);
        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, PuntoFormActivity.class));
        });

        refrescar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refrescar();
    }

    private void refrescar() {
        List<PuntoLocalEntity> puntos = db.puntoLocalDao().getAll();
        adapter.setData(puntos);
    }

    @Override
    public void onEdit(PuntoLocalEntity punto) {
        Intent i = new Intent(this, PuntoFormActivity.class);
        i.putExtra("punto_id", punto.getId());
        startActivity(i);
    }

    @Override
    public void onDelete(PuntoLocalEntity punto) {
        // ✅ NUEVO: AlertDialog de confirmación antes de eliminar
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminacion)
                .setMessage(getString(R.string.mensaje_eliminar_punto, punto.getNombre()))
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    // Usuario confirmó, ejecutar eliminación
                    ejecutarEliminarPunto(punto);
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    /**
     * Método extraído que ejecuta la eliminación después de confirmar
     */
    private void ejecutarEliminarPunto(PuntoLocalEntity punto) {
        db.puntoLocalDao().delete(punto);
        Toast.makeText(this, R.string.punto_eliminado, Toast.LENGTH_SHORT).show();
        refrescar();
    }

    @Override
    public void onToggleVisitado(PuntoLocalEntity punto, boolean visitado) {
        punto.setVisitado(visitado);
        db.puntoLocalDao().update(punto);
    }
}