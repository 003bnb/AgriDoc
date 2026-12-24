package com.agridoc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.agridoc.R;

public class HistoriqueActivity extends AppCompatActivity {

    private HistoriqueViewModel viewModel;
    private HistoriqueAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        RecyclerView rvHistorique = findViewById(R.id.rvHistorique);
        tvEmpty = findViewById(R.id.tvEmpty);
        ImageView btnClearHistory = findViewById(R.id.btnClearHistory);

        rvHistorique.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoriqueAdapter();
        rvHistorique.setAdapter(adapter);

        // Clic sur un élément de l'historique pour voir les détails
        adapter.setOnItemClickListener(item -> {
            Intent intent = new Intent(HistoriqueActivity.this, ResultActivity.class);
            intent.putExtra("image_path", item.getImagePath());
            intent.putExtra("historique_mode", true);
            intent.putExtra("plante_name", item.getNomPlante());
            intent.putExtra("maladie_name", item.getNomMaladie());
            intent.putExtra("score_confiance", item.getScoreConfiance());
            startActivity(intent);
        });

        viewModel = new ViewModelProvider(this).get(HistoriqueViewModel.class);
        viewModel.getAllHistorique().observe(this, list -> {
            if (list == null || list.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                rvHistorique.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                rvHistorique.setVisibility(View.VISIBLE);
                adapter.setHistoriqueList(list);
            }
        });

        if (btnClearHistory != null) {
            btnClearHistory.setOnClickListener(v -> viewModel.loadHistorique());
        }

        // Bottom Navigation
        View tabHome = findViewById(R.id.tabHome);
        View tabCamera = findViewById(R.id.tabCamera);
        View tabAbout = findViewById(R.id.tabAbout);

        if (tabHome != null) {
            tabHome.setOnClickListener(v -> {
                startActivity(new Intent(HistoriqueActivity.this, DashboardActivity.class));
                finish();
            });
        }
        if (tabCamera != null) {
            tabCamera.setOnClickListener(v -> {
                startActivity(new Intent(HistoriqueActivity.this, CameraActivity.class));
                finish();
            });
        }
        if (tabAbout != null) {
            tabAbout.setOnClickListener(v -> {
                startActivity(new Intent(HistoriqueActivity.this, AboutActivity.class));
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadHistorique();
        }
    }
}
