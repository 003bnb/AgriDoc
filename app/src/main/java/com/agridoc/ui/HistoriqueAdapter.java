package com.agridoc.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.agridoc.R;
import com.agridoc.data.local.EntityHistorique;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoriqueAdapter extends RecyclerView.Adapter<HistoriqueAdapter.Ligne> {

    private final List<EntityHistorique> diagnostics = new ArrayList<>();

    public void setDiagnostics(List<EntityHistorique> liste) {
        diagnostics.clear();
        diagnostics.addAll(liste);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Ligne onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historique, parent, false);
        return new Ligne(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull Ligne ligne, int position) {
        EntityHistorique d = diagnostics.get(position);
        ligne.titre.setText(d.getNomPlante() + " : " + d.getNomMaladie());

        String date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                .format(new Date(d.getDateTimestamp()));
        // le score est supposé compris entre 0 et 1
        ligne.details.setText(String.format(Locale.getDefault(), "%.0f %% - %s",
                d.getScoreConfiance() * 100, date));
    }

    @Override
    public int getItemCount() {
        return diagnostics.size();
    }

    static class Ligne extends RecyclerView.ViewHolder {
        final TextView titre;
        final TextView details;

        Ligne(@NonNull View vue) {
            super(vue);
            titre = vue.findViewById(R.id.textTitre);
            details = vue.findViewById(R.id.textDetails);
        }
    }
}