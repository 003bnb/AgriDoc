package com.agridoc.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.agridoc.R;
import com.agridoc.contract.CameraOutput;
import com.agridoc.contract.NavigationContract;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.io.File;
import java.util.Locale;

/**
 * Écran résultat d'AgriDoc (Adoum, issue #05).
 *
 * Affiche la plante, la classe/maladie, le score de confiance et le
 * conseil associé (cahier des charges, F-06). Gère les états
 * compréhensibles : chargement, succès, résultat incertain et erreur,
 * avec une action pour réessayer (F-07). Aucune classe n'est inventée
 * en cas d'erreur. La classification et l'enregistrement sont délégués
 * au {@link ResultViewModel}.
 */
public class ResultActivity extends AppCompatActivity {

    /** Extras du contrat caméra → résultat (issue #08, Moumoun). */
    public static final String EXTRA_IMAGE_PATH = "image_path";

    /** Extras du contrat historique → résultat (consultation). */
    public static final String EXTRA_HISTORIQUE_MODE = "historique_mode";
    public static final String EXTRA_PLANTE = "plante_name";
    public static final String EXTRA_MALADIE = "maladie_name";
    public static final String EXTRA_SCORE = "score_confiance";

    private MaterialCardView cardImageContainer;
    private ImageView ivResultImage;
    private View bannerStatus;
    private TextView tvStatusText;
    private TextView tvResultPlante;
    private TextView tvResultMaladie;
    private TextView tvResultConfiance;
    private TextView tvResultTraitement;
    private LinearProgressIndicator progressLoading;
    private LinearProgressIndicator progressConfiance;
    private MaterialButton btnRetry;
    private MaterialButton btnBackDashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        bindViews();
        setupButtons();

        ResultViewModel viewModel = new ViewModelProvider(this).get(ResultViewModel.class);
        viewModel.getResultat().observe(this, this::afficher);

        traiterIntent(getIntent(), viewModel, savedInstanceState == null);
    }

    private void bindViews() {
        cardImageContainer = findViewById(R.id.cardImageContainer);
        ivResultImage = findViewById(R.id.ivResultImage);
        bannerStatus = findViewById(R.id.bannerStatus);
        tvStatusText = findViewById(R.id.tvStatusText);
        tvResultPlante = findViewById(R.id.tvResultPlante);
        tvResultMaladie = findViewById(R.id.tvResultMaladie);
        tvResultConfiance = findViewById(R.id.tvResultConfiance);
        tvResultTraitement = findViewById(R.id.tvResultTraitement);
        progressLoading = findViewById(R.id.progressLoading);
        progressLoading.setIndeterminate(true);
        progressConfiance = findViewById(R.id.progressConfiance);
        btnRetry = findViewById(R.id.btnRetry);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);
    }

    private void setupButtons() {
        btnRetry.setOnClickListener(v -> {
            startActivity(NavigationContract.dashboardToCamera(this));
            finish();
        });

        btnBackDashboard.setOnClickListener(v -> {
            Intent intent = NavigationContract.resultToDashboard(this);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void traiterIntent(Intent intent, ResultViewModel viewModel, boolean premiereCreation) {
        String imagePath = cheminImage(intent);
        boolean modeHistorique = intent.getBooleanExtra(EXTRA_HISTORIQUE_MODE, false);

        if (imagePath != null) {
            afficherImage(imagePath);
        } else {
            cardImageContainer.setVisibility(View.GONE);
        }

        if (modeHistorique) {
            if (premiereCreation) {
                afficherHistorique(intent);
            }
            return;
        }

        if (!premiereCreation) {
            // À la recréation, le ViewModel conserve le dernier résultat.
            return;
        }

        CameraOutput cameraOutput = intent.getParcelableExtra(NavigationContract.EXTRA_CAMERA_OUTPUT);
        if (intent.hasExtra(NavigationContract.EXTRA_CAMERA_OUTPUT)
                && (cameraOutput == null || !cameraOutput.isSuccess())) {
            afficher(ResultViewModel.ResultatUi.erreur(getString(R.string.result_erreur_capture)));
            return;
        }

        if (imagePath == null || imagePath.trim().isEmpty()) {
            afficher(ResultViewModel.ResultatUi.erreur(getString(R.string.result_erreur_image)));
            return;
        }

        viewModel.analyser(imagePath);
    }

    private String cheminImage(Intent intent) {
        CameraOutput output = intent.getParcelableExtra(NavigationContract.EXTRA_CAMERA_OUTPUT);
        if (output != null && output.imagePath != null) {
            return output.imagePath;
        }
        return intent.getStringExtra(EXTRA_IMAGE_PATH);
    }

    private void afficherImage(String imagePath) {
        File fichier = new File(imagePath);
        if (!fichier.exists() || !fichier.canRead()) {
            cardImageContainer.setVisibility(View.GONE);
            return;
        }
        Bitmap bitmap = BitmapFactory.decodeFile(fichier.getAbsolutePath());
        if (bitmap == null) {
            cardImageContainer.setVisibility(View.GONE);
            return;
        }
        ivResultImage.setImageBitmap(bitmap);
        cardImageContainer.setVisibility(View.VISIBLE);
    }

    private void afficherHistorique(Intent intent) {
        String plante = intent.getStringExtra(EXTRA_PLANTE);
        String maladie = intent.getStringExtra(EXTRA_MALADIE);
        float score = intent.getFloatExtra(EXTRA_SCORE, -1f);

        if (maladie == null || maladie.trim().isEmpty()) {
            afficher(ResultViewModel.ResultatUi.erreur(getString(R.string.result_erreur_analyse)));
            return;
        }

        if (maladie.toLowerCase(Locale.ROOT).contains("non reconnu")) {
            afficher(ResultViewModel.ResultatUi.incertain(
                    plante,
                    maladie,
                    score,
                    getString(R.string.result_conseil_non_reconnu)
            ));
            return;
        }

        afficher(ResultViewModel.ResultatUi.succes(
                plante,
                maladie,
                score,
                conseilPourClasse(maladie)
        ));
    }

    private void afficher(ResultViewModel.ResultatUi ui) {
        if (ui == null) {
            return;
        }

        switch (ui.etat) {
            case CHARGEMENT:
                afficherBanniere(R.string.result_chargement,
                        R.color.green_light, R.color.green_primary_dark);
                progressLoading.setVisibility(View.VISIBLE);
                progressConfiance.setVisibility(View.GONE);
                tvResultPlante.setText(R.string.result_valeur_absente);
                tvResultMaladie.setText(R.string.result_valeur_absente);
                tvResultConfiance.setText(R.string.result_valeur_absente);
                tvResultTraitement.setText(R.string.result_valeur_absente);
                break;

            case SUCCES:
                afficherBanniere(R.string.result_banner_succes,
                        R.color.green_light, R.color.green_primary_dark);
                progressLoading.setVisibility(View.GONE);
                tvResultPlante.setText(texteOuAbsent(ui.nomPlante));
                tvResultMaladie.setText(texteOuAbsent(ui.nomMaladie));
                afficherScore(ui.scoreConfiance);
                tvResultTraitement.setText(ui.conseil != null
                        ? ui.conseil
                        : getString(R.string.traitement_non_disponible));
                break;

            case INCERTAIN:
                afficherBanniere(R.string.result_banner_incertain,
                        R.color.warning_light, R.color.warning_dark);
                progressLoading.setVisibility(View.GONE);
                tvResultPlante.setText(texteOuAbsent(ui.nomPlante));
                tvResultMaladie.setText(texteOuAbsent(ui.nomMaladie));
                afficherScore(ui.scoreConfiance);
                tvResultTraitement.setText(ui.conseil != null
                        ? ui.conseil
                        : getString(R.string.result_conseil_non_reconnu));
                break;

            case ERREUR:
                afficherBanniere(R.string.result_banner_erreur,
                        R.color.error_light, R.color.error_dark);
                progressLoading.setVisibility(View.GONE);
                progressConfiance.setVisibility(View.GONE);
                tvResultPlante.setText(R.string.result_valeur_absente);
                tvResultMaladie.setText(ui.messageErreur != null
                        ? ui.messageErreur
                        : getString(R.string.result_erreur_analyse));
                tvResultConfiance.setText(R.string.result_valeur_absente);
                tvResultTraitement.setText(R.string.result_conseil_reessayer);
                break;
        }
    }

    private void afficherBanniere(int texteRes, int fondRes, int couleurTexteRes) {
        tvStatusText.setText(texteRes);
        bannerStatus.setBackgroundColor(ContextCompat.getColor(this, fondRes));
        tvStatusText.setTextColor(ContextCompat.getColor(this, couleurTexteRes));
    }

    private void afficherScore(float score) {
        if (score < 0f) {
            tvResultConfiance.setText(R.string.result_valeur_absente);
            progressConfiance.setVisibility(View.GONE);
            return;
        }
        float borne = Math.max(0f, Math.min(1f, score));
        int pourcentage = Math.round(borne * 100f);
        tvResultConfiance.setText(getString(R.string.result_confiance_format, pourcentage));
        progressConfiance.setVisibility(View.VISIBLE);
        progressConfiance.setProgressCompat(pourcentage, false);
    }

    private String texteOuAbsent(String texte) {
        if (texte == null || texte.trim().isEmpty()) {
            return getString(R.string.result_valeur_absente);
        }
        return texte;
    }

    private String conseilPourClasse(String maladie) {
        String m = maladie.toLowerCase(Locale.ROOT);
        if (m.contains("mosaïque") || m.contains("mosaique")) {
            return getString(R.string.traitement_mosaique);
        }
        if (m.contains("mildiou")) {
            return getString(R.string.traitement_mildiou);
        }
        if (m.contains("helminthosporiose")) {
            return getString(R.string.traitement_helminthosporiose);
        }
        if (m.contains("saine")) {
            return getString(R.string.traitement_plante_saine);
        }
        return getString(R.string.traitement_non_disponible);
    }
}
