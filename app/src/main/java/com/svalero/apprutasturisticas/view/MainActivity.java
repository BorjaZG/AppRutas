package com.svalero.apprutasturisticas.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.apprutasturisticas.R;
import com.svalero.apprutasturisticas.contract.RutaListContract;
import com.svalero.apprutasturisticas.dto.RutaDto;
import com.svalero.apprutasturisticas.presenter.RutaListPresenter;

import java.util.List;

public class MainActivity extends BaseMenuActivity implements RutaListContract.View {

    private RutaAdapter adapter;
    private RutaListPresenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView rv = findViewById(R.id.rv_rutas);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RutaAdapter(ruta -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("ruta_id", ruta.getId());
            startActivity(i);
        });


        rv.setAdapter(adapter);

        presenter = new RutaListPresenter(this);
        presenter.loadRutas();
    }

    @Override
    public void showRutas(List<RutaDto> rutas) {
        adapter.setData(rutas);
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}