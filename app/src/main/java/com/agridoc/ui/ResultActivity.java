package com.agridoc.ui;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.agridoc.R;
import com.agridoc.data.local.EntityHistorique;
import com.agridoc.data.repository.HistoriqueRepository;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        ImageView ivResultImage = findViewById(R.id.ivResultImage);
        TextView tvResultPlante = findViewById(R.id.tvResultPlante);
        TextView tvResultMaladie = findViewById(R.id.tvResultMaladie);
        TextView tvResultConfiance = findViewById(R.id.tvResultConfiance);
        TextView tvResultTraitement = findViewById(R.id.tvResultTraitement);
        MaterialButton btnRetry = findViewById(R.id.btnRetry);
        MaterialButton btnBackDashboard = findViewById(R.id.btnBackDashboard);

        String imagePath = getIntent().getStringExtra("image_path");
        if (imagePath != null) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                ivResultImage.setImageBitmap(BitmapFactory.decodeFile(imgFile.getAbsolutePath()));
            }
        }

        // Résultat du diagnostic
        String plante = "Manioc (Manihot esculenta)";
        String maladie = "Mosaïque du manioc (Cassava Mosaic Virus)";
        float confiance = 0.95f;
        String traitement = "Utiliser des boutures saines certifiées résistantes et détruire immédiatement les plants infectés.";

        tvResultPlante.setText(plante);
        tvResultMaladie.setText(maladie);
        tvResultConfiance.setText(String.format(Locale.getDefault(), "Confiance : %.0f%%", confiance * 100));
        tvResultTraitement.setText(traitement);

        // Sauvegarde dans la base de données Room (Historique)
        HistoriqueRepository repository = new HistoriqueRepository(getApplication());
        EntityHistorique historique = new EntityHistorique(
                plante,
                maladie,
                confiance,
                imagePath,
                System.currentTimeMillis()
        );
        repository.insert(historique, id -> {
            // Inséré avec succès
        });

        btnRetry.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, CameraActivity.class);
            startActivity(intent);
            finish();
        });

        btnBackDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
