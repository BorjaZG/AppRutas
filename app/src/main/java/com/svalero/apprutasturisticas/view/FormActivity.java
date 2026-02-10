package com.svalero.apprutasturisticas.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.contract.AddRutaContract;
import com.svalero.apprutasturisticas.dto.RutaDto;
import com.svalero.apprutasturisticas.presenter.AddRutaPresenter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class FormActivity extends AppCompatActivity implements AddRutaContract.View {

    private EditText etTitulo, etDificultad, etDistancia, etDuracion;
    private Button btnAdd;
    private AddRutaPresenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.route_form_title));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        presenter = new AddRutaPresenter(this);

        etTitulo = findViewById(R.id.et_titulo);
        etDificultad = findViewById(R.id.et_dificultad);
        etDistancia = findViewById(R.id.et_distancia);
        etDuracion = findViewById(R.id.et_duracion);
        btnAdd = findViewById(R.id.btn_add);

        btnAdd.setOnClickListener(view -> {
            String titulo = etTitulo.getText().toString().trim();
            String dificultad = etDificultad.getText().toString().trim();
            String distanciaStr = etDistancia.getText().toString().trim();
            String duracionStr = etDuracion.getText().toString().trim();

            if (titulo.isEmpty() || distanciaStr.isEmpty() || duracionStr.isEmpty()) {
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            float distancia;
            int duracion;
            try {
                distancia = Float.parseFloat(distanciaStr);
                duracion = Integer.parseInt(duracionStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, getString(R.string.invalid_number_format), Toast.LENGTH_SHORT).show();
                return;
            }

            // Formato que espera tu API: yyyy-MM-dd
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String fechaHoy = sdf.format(new Date());

            // ✅ Crear DTO para la API nueva
            RutaDto nuevaRuta = new RutaDto();
            nuevaRuta.setTitulo(titulo);
            nuevaRuta.setDificultad(dificultad);
            nuevaRuta.setDistanciaKm(distancia);
            nuevaRuta.setDuracionMinutos(duracion);
            nuevaRuta.setPublica(true);
            nuevaRuta.setFechaRealizacion(fechaHoy);

            // 🔥 Obligatorios en tu API
            // TODO: cuando tengas login real, usa el id del usuario logueado
            nuevaRuta.setUsuarioId(1L);

            // Si no seleccionas puntos en este formulario, envía lista vacía
            nuevaRuta.setPuntosIds(new ArrayList<>());

            presenter.addRuta(nuevaRuta);
        });
    }

    @Override
    public void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}