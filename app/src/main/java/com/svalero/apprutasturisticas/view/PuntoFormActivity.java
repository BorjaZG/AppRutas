package com.svalero.apprutasturisticas.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.db.AppDatabase;
import com.svalero.apprutasturisticas.domain.PuntoLocalEntity;

public class PuntoFormActivity extends BaseMenuActivity {

    private AppDatabase db;
    private PuntoLocalEntity puntoEditando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_punto_form);
        setTitle("Punto local");

        db = AppDatabase.getInstance(this);

        EditText etNombre = findViewById(R.id.et_nombre);
        EditText etLat = findViewById(R.id.et_latitud);
        EditText etLng = findViewById(R.id.et_longitud);
        CheckBox cbVisitado = findViewById(R.id.cb_visitado_form);
        Button btnGuardar = findViewById(R.id.btn_guardar);

        long id = getIntent().getLongExtra("punto_id", -1);
        if (id != -1) {
            puntoEditando = db.puntoLocalDao().findById(id);
            if (puntoEditando != null) {
                etNombre.setText(puntoEditando.getNombre());
                etLat.setText(String.valueOf(puntoEditando.getLatitud()));
                etLng.setText(String.valueOf(puntoEditando.getLongitud()));
                cbVisitado.setChecked(puntoEditando.isVisitado());
            }
        }

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String latStr = etLat.getText().toString().trim();
            String lngStr = etLng.getText().toString().trim();

            if (nombre.isEmpty() || latStr.isEmpty() || lngStr.isEmpty()) {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            double lat, lng;
            try {
                lat = Double.parseDouble(latStr);
                lng = Double.parseDouble(lngStr);
            } catch (Exception e) {
                Toast.makeText(this, "Lat/Long inválidas", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean visitado = cbVisitado.isChecked();

            if (puntoEditando == null) {
                PuntoLocalEntity nuevo = new PuntoLocalEntity(nombre, lat, lng, visitado);
                db.puntoLocalDao().insert(nuevo);
                Toast.makeText(this, "Creado", Toast.LENGTH_SHORT).show();
            } else {
                puntoEditando.setNombre(nombre);
                puntoEditando.setLatitud(lat);
                puntoEditando.setLongitud(lng);
                puntoEditando.setVisitado(visitado);
                db.puntoLocalDao().update(puntoEditando);
                Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }
}