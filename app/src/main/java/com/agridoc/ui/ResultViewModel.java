package com.agridoc.ui;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.agridoc.R;
import com.agridoc.data.local.EntityHistorique;
import com.agridoc.data.repository.HistoriqueRepository;
import com.agridoc.model.ClassificationModel;
import com.agridoc.model.Plante;

import java.io.File;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ViewModel de l'écran résultat (Adoum, issue #05).
 *
 * L'activité ne contient ni logique d'inférence ni requête Room
 * (cahier des charges, §7). Ce ViewModel coordonne :
 *  - le chargement de la photo et l'appel à {@link ClassificationModel}
 *    sur un thread de fond,
 *  - l'enregistrement du diagnostic réussi dans
 *    {@link HistoriqueRepository} (hors thread UI),
 *  - l'exposition d'un état d'interface : chargement, succès, incertain
 *    ou erreur.
 */
public class ResultViewModel extends AndroidViewModel {

    public enum Etat {
        /** Analyse en cours. */
        CHARGEMENT,
        /** Diagnostic abouti. */
        SUCCES,
        /** Image analysée mais classe non reconnue avec certitude. */
        INCERTAIN,
        /** Image illisible, capture échouée ou erreur d'analyse. */
        ERREUR
    }

    /** État affichable par l'écran résultat. */
    public static final class ResultatUi {
        public final Etat etat;
        public final String nomPlante;
        public final String nomMaladie;
        public final float scoreConfiance;
        public final String conseil;
        public final String messageErreur;

        public ResultatUi(Etat etat, String nomPlante, String nomMaladie,
                          float scoreConfiance, String conseil, String messageErreur) {
            this.etat = etat;
            this.nomPlante = nomPlante;
            this.nomMaladie = nomMaladie;
            this.scoreConfiance = scoreConfiance;
            this.conseil = conseil;
            this.messageErreur = messageErreur;
        }

        public static ResultatUi chargement() {
            return new ResultatUi(Etat.CHARGEMENT, null, null, -1f, null, null);
        }

        public static ResultatUi succes(String nomPlante, String nomMaladie,
                                        float scoreConfiance, String conseil) {
            return new ResultatUi(Etat.SUCCES, nomPlante, nomMaladie,
                    scoreConfiance, conseil, null);
        }

        public static ResultatUi incertain(String nomPlante, String nomMaladie,
                                           float scoreConfiance, String conseil) {
            return new ResultatUi(Etat.INCERTAIN, nomPlante, nomMaladie,
                    scoreConfiance, conseil, null);
        }

        public static ResultatUi erreur(String messageErreur) {
            return new ResultatUi(Etat.ERREUR, null, null, -1f, null, messageErreur);
        }
    }

    private final MutableLiveData<ResultatUi> resultat = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final HistoriqueRepository repository;
    private final ClassificationModel classificationModel;

    public ResultViewModel(@NonNull Application application) {
        super(application);
        repository = new HistoriqueRepository(application);
        classificationModel = new ClassificationModel();
    }

    public LiveData<ResultatUi> getResultat() {
        return resultat;
    }

    /**
     * Analyse l'image située à {@code imagePath} hors du thread UI.
     * Le résultat est publié dans {@link #getResultat()}.
     */
    public void analyser(String imagePath) {
        resultat.setValue(ResultatUi.chargement());
        executor.execute(() -> resultat.postValue(analyserImage(imagePath)));
    }

    private ResultatUi analyserImage(String imagePath) {
        Application application = getApplication();

        if (imagePath == null || imagePath.trim().isEmpty()) {
            return ResultatUi.erreur(application.getString(R.string.result_erreur_image));
        }

        File fichier = new File(imagePath);
        if (!fichier.exists() || !fichier.canRead()) {
            return ResultatUi.erreur(application.getString(R.string.result_erreur_image));
        }

        Bitmap bitmap = BitmapFactory.decodeFile(fichier.getAbsolutePath());
        if (bitmap == null) {
            return ResultatUi.erreur(application.getString(R.string.result_erreur_image));
        }

        Plante plante;
        try {
            plante = classificationModel.classifyImage(bitmap);
        } catch (RuntimeException e) {
            return ResultatUi.erreur(application.getString(R.string.result_erreur_analyse));
        }

        if (plante == null) {
            return ResultatUi.erreur(application.getString(R.string.result_erreur_analyse));
        }

        String nomPlante = plante.getNom();
        String maladie = plante.getMaladie();
        float score = plante.getScoreConfiance();
        String conseil = plante.getTraitementConseille();

        if (estNonReconnu(nomPlante, maladie)) {
            if (conseil == null || conseil.trim().isEmpty()) {
                conseil = application.getString(R.string.result_conseil_non_reconnu);
            }
            return ResultatUi.incertain(nomPlante, maladie, score, conseil);
        }

        if (conseil == null || conseil.trim().isEmpty()) {
            conseil = application.getString(R.string.traitement_non_disponible);
        }

        // Seul un diagnostic abouti est enregistré dans l'historique (cahier des charges, F-08).
        EntityHistorique historique = new EntityHistorique(
                nomPlante,
                maladie,
                score,
                imagePath,
                System.currentTimeMillis()
        );
        repository.insert(historique, null);

        return ResultatUi.succes(nomPlante, maladie, score, conseil);
    }

    private boolean estNonReconnu(String nomPlante, String maladie) {
        String nom = nomPlante == null ? "" : nomPlante.trim().toLowerCase(Locale.ROOT);
        String classe = maladie == null ? "" : maladie.trim().toLowerCase(Locale.ROOT);
        return nom.equals("non reconnu")
                || nom.equals("inconnu")
                || classe.equals("non reconnu")
                || classe.equals("image non disponible");
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}
