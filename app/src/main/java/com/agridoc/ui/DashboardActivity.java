package com.agridoc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.agridoc.R;
import com.google.android.material.button.MaterialButton;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        MaterialButton btnScan = findViewById(R.id.btnScan);
        View btnHistorique = findViewById(R.id.btnHistorique);
        View cardFiches = findViewById(R.id.cardFiches);
        View cardAbout = findViewById(R.id.cardAbout);
        View cardSettings = findViewById(R.id.cardSettings);
        ImageView btnNotification = findViewById(R.id.btnNotification);

        // Bottom Navigation Tabs
        View tabHome = findViewById(R.id.tabHome);
        View tabCamera = findViewById(R.id.tabCamera);
        View tabHistorique = findViewById(R.id.tabHistorique);
        View tabAbout = findViewById(R.id.tabAbout);

        View.OnClickListener scanListener = v -> {
            Intent intent = new Intent(DashboardActivity.this, CameraActivity.class);
            startActivity(intent);
        };

        btnScan.setOnClickListener(scanListener);
        if (tabCamera != null) {
            tabCamera.setOnClickListener(scanListener);
        }

        View.OnClickListener historiqueListener = v -> {
            Intent intent = new Intent(DashboardActivity.this, HistoriqueActivity.class);
            startActivity(intent);
        };

        btnHistorique.setOnClickListener(historiqueListener);
        if (tabHistorique != null) {
            tabHistorique.setOnClickListener(historiqueListener);
        }

        View.OnClickListener aboutListener = v -> {
            Intent intent = new Intent(DashboardActivity.this, AboutActivity.class);
            startActivity(intent);
        };

        if (cardAbout != null) cardAbout.setOnClickListener(aboutListener);
        if (btnNotification != null) btnNotification.setOnClickListener(aboutListener);
        if (tabAbout != null) tabAbout.setOnClickListener(aboutListener);

        if (cardFiches != null) {
            cardFiches.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, FichesMaladiesActivity.class);
                startActivity(intent);
            });
        }

        if (cardSettings != null) {
            cardSettings.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        }
    }
}
