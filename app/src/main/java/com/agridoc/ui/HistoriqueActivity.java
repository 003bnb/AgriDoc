package com.agridoc.ui;

import android.os.Bundle;
import android.view.View;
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

        rvHistorique.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoriqueAdapter();
        rvHistorique.setAdapter(adapter);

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
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadHistorique();
        }
    }
}
