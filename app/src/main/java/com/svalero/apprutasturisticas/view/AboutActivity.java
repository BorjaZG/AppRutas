package com.svalero.apprutasturisticas.view;

import android.os.Bundle;
import com.svalero.apprutasturisticas.R;

public class AboutActivity extends BaseMenuActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle(getString(R.string.menu_about));
    }
}