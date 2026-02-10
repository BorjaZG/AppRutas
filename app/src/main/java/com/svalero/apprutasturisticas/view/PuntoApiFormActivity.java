package com.svalero.apprutasturisticas.view;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.api.RetrofitClient;
import com.svalero.apprutasturisticas.dto.CategoriaDto;
import com.svalero.apprutasturisticas.dto.PuntoInteresDto;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PuntoApiFormActivity extends AppCompatActivity {

    private PuntoInteresDto editing;

    private EditText etNombre, etLat, etLng, etScore;
    private CheckBox cbAbierto;
    private Button btnGuardar, btnEliminar;
    private Spinner spCategoria;

    private final List<CategoriaDto> categorias = new ArrayList<>();
    private ArrayAdapter<CategoriaDto> categoriaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_punto_api_form);

        setTitle("Punto (API)");

        etNombre = findViewById(R.id.et_punto_nombre);
        etLat = findViewById(R.id.et_punto_lat);
        etLng = findViewById(R.id.et_punto_lng);
        etScore = findViewById(R.id.et_punto_puntuacion);
        cbAbierto = findViewById(R.id.cb_punto_abierto);
        btnGuardar = findViewById(R.id.btn_punto_guardar);
        btnEliminar = findViewById(R.id.btn_punto_eliminar);

        spCategoria = findViewById(R.id.sp_categoria);

        // Adapter del Spinner (usará CategoriaDto.toString() => solo nombre)
        categoriaAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categorias
        );
        categoriaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(categoriaAdapter);

        // Modo editar (si viene "punto")
        if (getIntent() != null && getIntent().hasExtra("punto")) {
            editing = (PuntoInteresDto) getIntent().getSerializableExtra("punto");
            if (editing != null) {
                setTitle("Editar punto (API)");
                etNombre.setText(editing.getNombre());
                etLat.setText(String.valueOf(editing.getLatitud()));
                etLng.setText(String.valueOf(editing.getLongitud()));
                etScore.setText(String.valueOf(editing.getPuntuacionMedia()));
                cbAbierto.setChecked(editing.isAbiertoActualmente());

                // ✅ Mostrar botón eliminar solo en modo edición
                btnEliminar.setVisibility(android.view.View.VISIBLE);
            }
        } else {
            // ✅ Ocultar botón eliminar en modo creación
            btnEliminar.setVisibility(android.view.View.GONE);
        }

        // Cargar categorías y, cuando estén, seleccionar la correcta si editamos
        cargarCategorias();

        btnGuardar.setOnClickListener(v -> guardar());

        // ✅ NUEVO: Listener para botón eliminar con confirmación
        btnEliminar.setOnClickListener(v -> mostrarDialogoEliminar());
    }

    /**
     * ✅ NUEVO: Mostrar diálogo de confirmación antes de eliminar
     */
    private void mostrarDialogoEliminar() {
        if (editing == null) {  // ✅ Solo verificar editing
            Toast.makeText(this, "No hay punto para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        String nombrePunto = editing.getNombre() != null ? editing.getNombre() : "este punto";

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminacion)
                .setMessage(getString(R.string.mensaje_eliminar_punto, nombrePunto))
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    ejecutarEliminarPunto();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    /**
     * ✅ NUEVO: Ejecutar la eliminación después de confirmar
     */
    private void ejecutarEliminarPunto() {
        RetrofitClient.getApiService()
                .deletePunto(editing.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(PuntoApiFormActivity.this,
                                    R.string.punto_eliminado, Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(PuntoApiFormActivity.this,
                                    "Error eliminando: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(PuntoApiFormActivity.this,
                                "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void cargarCategorias() {
        // Si no quieres filtros, pásalos null / "" según tu API
        RetrofitClient.getApiService()
                .getCategorias(null, "", null)
                .enqueue(new Callback<List<CategoriaDto>>() {
                    @Override
                    public void onResponse(Call<List<CategoriaDto>> call, Response<List<CategoriaDto>> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(PuntoApiFormActivity.this, "Error cargando categorías", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        categorias.clear();
                        categorias.addAll(response.body());
                        categoriaAdapter.notifyDataSetChanged();

                        // Si estamos editando: seleccionar en spinner la categoriaId del punto
                        if (editing != null && editing.getCategoriaId() != null) {
                            long catId = editing.getCategoriaId();
                            int index = 0;
                            for (int i = 0; i < categorias.size(); i++) {
                                if (categorias.get(i).getId() == catId) {
                                    index = i;
                                    break;
                                }
                            }
                            spCategoria.setSelection(index);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<CategoriaDto>> call, Throwable t) {
                        Toast.makeText(PuntoApiFormActivity.this, "Fallo de red categorías: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void guardar() {
        String nombre = etNombre.getText().toString().trim();
        String latStr = etLat.getText().toString().trim();
        String lngStr = etLng.getText().toString().trim();
        String scoreStr = etScore.getText().toString().trim();
        boolean abierto = cbAbierto.isChecked();

        if (nombre.isEmpty() || latStr.isEmpty() || lngStr.isEmpty() || scoreStr.isEmpty()) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (categorias.isEmpty()) {
            Toast.makeText(this, "Carga categorías antes de guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        double lat, lng;
        float score;
        try {
            lat = Double.parseDouble(latStr);
            lng = Double.parseDouble(lngStr);
            score = Float.parseFloat(scoreStr);
        } catch (Exception e) {
            Toast.makeText(this, "Números inválidos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (score < 0 || score > 5) {
            Toast.makeText(this, "Puntuación debe ser 0-5", Toast.LENGTH_SHORT).show();
            return;
        }

        CategoriaDto catSel = (CategoriaDto) spCategoria.getSelectedItem();
        if (catSel == null) {
            Toast.makeText(this, "Selecciona una categoría", Toast.LENGTH_SHORT).show();
            return;
        }

        PuntoInteresDto dto = (editing == null) ? new PuntoInteresDto() : editing;
        dto.setNombre(nombre);
        dto.setLatitud(lat);
        dto.setLongitud(lng);
        dto.setPuntuacionMedia(score);
        dto.setCategoriaId(catSel.getId());
        dto.setAbiertoActualmente(abierto);

        if (editing == null) {
            crear(dto);
        } else {
            // ✅ NUEVO: Mostrar diálogo de confirmación antes de actualizar
            mostrarDialogoActualizar(dto);
        }
    }

    /**
     * ✅ NUEVO: Diálogo de confirmación antes de actualizar
     */
    private void mostrarDialogoActualizar(PuntoInteresDto dto) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_actualizacion)
                .setMessage(getString(R.string.mensaje_actualizar_punto, dto.getNombre()))
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton(R.string.actualizar, (dialog, which) -> {
                    // Usuario confirmó, ejecutar UPDATE
                    actualizar(dto);
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void crear(PuntoInteresDto dto) {
        RetrofitClient.getApiService().addPunto(dto).enqueue(new Callback<PuntoInteresDto>() {
            @Override
            public void onResponse(Call<PuntoInteresDto> call, Response<PuntoInteresDto> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(PuntoApiFormActivity.this, "Creado", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(PuntoApiFormActivity.this, "Error creando: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PuntoInteresDto> call, Throwable t) {
                Toast.makeText(PuntoApiFormActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizar(PuntoInteresDto dto) {
        RetrofitClient.getApiService().updatePunto(dto.getId(), dto).enqueue(new Callback<PuntoInteresDto>() {
            @Override
            public void onResponse(Call<PuntoInteresDto> call, Response<PuntoInteresDto> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(PuntoApiFormActivity.this, R.string.punto_actualizado, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(PuntoApiFormActivity.this, "Error actualizando: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PuntoInteresDto> call, Throwable t) {
                Toast.makeText(PuntoApiFormActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
