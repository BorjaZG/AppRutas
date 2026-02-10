package com.svalero.apprutasturisticas.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.api.ApiService;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.dto.RutaDto;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RutaFormActivity extends BaseMenuActivity {

    public static final String EXTRA_RUTA = "extra_ruta";

    // 👇 Cambia esto cuando tengas login/selección de usuario real
    private static final long DEFAULT_USUARIO_ID = 1L;

    private ApiService api;

    private TextView tvTitle;
    private EditText etTitulo, etDificultad, etDistancia, etDuracion, etFecha;
    private CheckBox cbPublica;
    private Button btnGuardar;

    private RutaDto rutaEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ruta_form);
        setTitle("Ruta");

        api = RetrofitClient.getApiService();

        tvTitle = findViewById(R.id.tv_form_title);
        etTitulo = findViewById(R.id.et_titulo);
        etDificultad = findViewById(R.id.et_dificultad);
        etDistancia = findViewById(R.id.et_distancia);
        etDuracion = findViewById(R.id.et_duracion);
        etFecha = findViewById(R.id.et_fecha);
        cbPublica = findViewById(R.id.cb_publica);
        btnGuardar = findViewById(R.id.btn_guardar);

        rutaEdit = (RutaDto) getIntent().getSerializableExtra(EXTRA_RUTA);

        if (rutaEdit != null) {
            tvTitle.setText("Editar ruta (PUT)");
            rellenarCampos(rutaEdit);
        } else {
            tvTitle.setText("Crear ruta (POST)");
        }

        btnGuardar.setOnClickListener(v -> guardar());
    }

    private void rellenarCampos(RutaDto r) {
        etTitulo.setText(safe(r.getTitulo()));
        etDificultad.setText(safe(r.getDificultad()));

        if (r.getDistanciaKm() != null) etDistancia.setText(String.valueOf(r.getDistanciaKm()));
        if (r.getDuracionMinutos() != null) etDuracion.setText(String.valueOf(r.getDuracionMinutos()));

        etFecha.setText(safe(r.getFechaRealizacion()));
        cbPublica.setChecked(Boolean.TRUE.equals(r.getPublica()));
    }

    private void guardar() {
        String titulo = etTitulo.getText().toString().trim();
        String dificultad = etDificultad.getText().toString().trim();
        String distanciaStr = etDistancia.getText().toString().trim();
        String duracionStr = etDuracion.getText().toString().trim();
        String fecha = etFecha.getText().toString().trim();
        boolean publicaChecked = cbPublica.isChecked();

        if (titulo.isEmpty() || distanciaStr.isEmpty() || duracionStr.isEmpty() || fecha.isEmpty()) {
            toast("Rellena todos los campos obligatorios");
            return;
        }

        float distancia;
        int duracion;

        try {
            distancia = Float.parseFloat(distanciaStr.replace(',', '.'));
            duracion = Integer.parseInt(duracionStr);
        } catch (Exception e) {
            toast("Distancia/Duración inválidas");
            return;
        }

        RutaDto body = new RutaDto();
        body.setId(null); // POST: null, PUT: lo manda la URL
        body.setTitulo(titulo);
        body.setDificultad(dificultad);
        body.setDistanciaKm(distancia);
        body.setDuracionMinutos(duracion);
        body.setFechaRealizacion(fecha);
        body.setPublica(publicaChecked);

        // ✅ API NUEVA requiere usuarioId
        Long usuarioId = null;
        if (rutaEdit != null && rutaEdit.getUsuarioId() != null) {
            usuarioId = rutaEdit.getUsuarioId();
        } else {
            usuarioId = DEFAULT_USUARIO_ID;
        }
        body.setUsuarioId(usuarioId);

        // ✅ API NUEVA: puntosIds (puede ser vacía)
        List<Long> puntosIds = new ArrayList<>();
        if (rutaEdit != null && rutaEdit.getPuntosIds() != null) {
            puntosIds = rutaEdit.getPuntosIds();
        }
        body.setPuntosIds(puntosIds);

        if (rutaEdit == null) {
            // POST (API NUEVA: addRuta)
            api.addRuta(body).enqueue(new Callback<RutaDto>() {
                @Override
                public void onResponse(Call<RutaDto> call, Response<RutaDto> response) {
                    if (response.isSuccessful()) {
                        toast("POST OK");
                        finish();
                    } else {
                        toast("POST error " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<RutaDto> call, Throwable t) {
                    toast("POST fallo: " + t.getMessage());
                }
            });
        } else {
            // PUT
            Long id = rutaEdit.getId();
            if (id == null) {
                toast("Error: la ruta no tiene ID");
                return;
            }

            api.updateRuta(id, body).enqueue(new Callback<RutaDto>() {
                @Override
                public void onResponse(Call<RutaDto> call, Response<RutaDto> response) {
                    if (response.isSuccessful()) {
                        toast("Ruta actualizada");
                        finish();
                    } else {
                        toast("PUT error " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<RutaDto> call, Throwable t) {
                    toast("PUT fallo: " + t.getMessage());
                }
            });
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}