package com.agridoc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.agridoc.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        MaterialButton btnScan = findViewById(R.id.btnScan);
        View btnHistorique = findViewById(R.id.btnHistorique);
        View cardFiches = findViewById(R.id.cardFiches);
        ImageView btnInfo = findViewById(R.id.btnInfo);
        FloatingActionButton navCenterScan = findViewById(R.id.navCenterScan);
        View navSettings = findViewById(R.id.navSettings);

        View.OnClickListener scanListener = v -> {
            Intent intent = new Intent(DashboardActivity.this, CameraActivity.class);
            startActivity(intent);
        };

        btnScan.setOnClickListener(scanListener);
        if (navCenterScan != null) {
            navCenterScan.setOnClickListener(scanListener);
        }

        btnHistorique.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, HistoriqueActivity.class);
            startActivity(intent);
        });

        View.OnClickListener aboutListener = v -> {
            Intent intent = new Intent(DashboardActivity.this, AboutActivity.class);
            startActivity(intent);
        };

        if (btnInfo != null) {
            btnInfo.setOnClickListener(aboutListener);
        }
        if (navSettings != null) {
            navSettings.setOnClickListener(aboutListener);
        }
        if (cardFiches != null) {
            cardFiches.setOnClickListener(aboutListener);
        }
    }
}
