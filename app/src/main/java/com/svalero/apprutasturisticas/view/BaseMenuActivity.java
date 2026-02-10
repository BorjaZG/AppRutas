package com.svalero.apprutasturisticas.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.LayoutRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.svalero.apprutasturisticas.R;

public abstract class BaseMenuActivity extends AppCompatActivity {

    @Override
    public void setContentView(@LayoutRes int layoutResID) {
        super.setContentView(layoutResID);
        applyInsets();
    }

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        applyInsets();
    }

    private void applyInsets() {
        View root = findViewById(android.R.id.content);
        if (root == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_rutas) {
            startActivity(new Intent(this, MainActivity.class));
            return true;
        } else if (id == R.id.menu_mapa) {
            startActivity(new Intent(this, MapsActivity.class));
            return true;
        } else if (id == R.id.menu_puntos_local) {
            startActivity(new Intent(this, PuntosLocalListActivity.class));
            return true;
        } else if (id == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.menu_admin_rutas) {
            startActivity(new Intent(this, AdminRutasActivity.class));
            return true;
        } else if (id == R.id.menu_puntos_api) {
            startActivity(new Intent(this, PuntosApiListActivity.class));
            return true;
        } else if (id == R.id.menu_puntos_interes) {
        startActivity(new Intent(this, PuntosInteresListActivity.class));
        return true;
        }



        return super.onOptionsItemSelected(item);
    }
}