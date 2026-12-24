package com.agridoc.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.agridoc.R;
import com.agridoc.data.local.EntityHistorique;
import com.agridoc.data.repository.HistoriqueRepository;
import com.agridoc.model.ClassificationModel;
import com.agridoc.model.Plante;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        ImageView ivResultImage = findViewById(R.id.ivResultImage);
        TextView tvResultMaladie = findViewById(R.id.tvResultMaladie);
        TextView tvResultConfiance = findViewById(R.id.tvResultConfiance);
        TextView tvResultTraitement = findViewById(R.id.tvResultTraitement);
        MaterialButton btnRetry = findViewById(R.id.btnRetry);
        MaterialButton btnBackDashboard = findViewById(R.id.btnBackDashboard);

        String imagePath = getIntent().getStringExtra("image_path");
        Bitmap bitmap = null;
        if (imagePath != null) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                ivResultImage.setImageBitmap(bitmap);
            }
        }

        boolean isHistoriqueMode = getIntent().getBooleanExtra("historique_mode", false);
        String plante, maladie, traitement;
        float confiance;

        if (isHistoriqueMode) {
            plante = getIntent().getStringExtra("plante_name");
            maladie = getIntent().getStringExtra("maladie_name");
            confiance = getIntent().getFloatExtra("score_confiance", 0.95f);
            if (maladie != null && maladie.contains("Mildiou")) {
                traitement = "• Appliquer un traitement préventif/curatif à base de cuivre.\n• Éliminer et détruire les feuilles atteintes pour stopper la propagation.\n• Éviter l'arrosage par aspersion directe du feuillage.";
            } else if (maladie != null && maladie.contains("Mosaïque")) {
                traitement = "• Utiliser exclusivement des boutures saines certifiées résistantes.\n• Arracher et détruire immédiatement les plants présentant des symptômes de mosaïque.";
            } else {
                traitement = "• Le feuillage est sain et ne présente aucune trace de pathologie.\n• Poursuivre le suivi régulier, l'apport en eau et l'entretien préventif.";
            }

            // En mode consultation d'historique, pas besoin de ré-enregistrer : on masque le bouton d'enregistrement
            if (btnRetry != null) {
                btnRetry.setVisibility(View.GONE);
            }
            if (btnBackDashboard != null) {
                btnBackDashboard.setText("Retour à l'historique");
                btnBackDashboard.setOnClickListener(v -> finish());
            }

        } else {
            // Analyse réelle et dynamique de l'image via le modèle de classification
            ClassificationModel classificationModel = new ClassificationModel();
            Plante diagnosedPlante = classificationModel.classifyImage(bitmap);

            plante = diagnosedPlante.getNom();
            maladie = diagnosedPlante.getMaladie();
            confiance = diagnosedPlante.getScoreConfiance();
            traitement = diagnosedPlante.getTraitementConseille();

            // Sauvegarde dans la base de données Room (Historique) uniquement pour les nouveaux scans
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

            btnRetry.setText("Réessayer");
            btnRetry.setOnClickListener(v -> {
                Intent intent = new Intent(ResultActivity.this, CameraActivity.class);
                startActivity(intent);
                finish();
            });

            btnBackDashboard.setText("Retour au tableau de bord");
            btnBackDashboard.setOnClickListener(v -> {
                Intent intent = new Intent(ResultActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        tvResultMaladie.setText(maladie);
        tvResultConfiance.setText(String.format(Locale.getDefault(), "%.0f%% de confiance", confiance * 100));
        tvResultTraitement.setText(traitement);
    }
}
