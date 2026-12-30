package com.agridoc.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.agridoc.R;
import com.agridoc.contract.NavigationContract;

/**
 * Tableau de bord AgriDoc (Adoum, issues #03 et #04).
 *
 * Propose l'accès au scan ({@link CameraActivity}) et à l'historique
 * ({@link HistoriqueActivity}) conformément au cahier des charges, F-01.
 * La navigation passe uniquement par {@link NavigationContract}.
 */
public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        findViewById(R.id.btnScan).setOnClickListener(v ->
                startActivity(NavigationContract.dashboardToCamera(this)));

        findViewById(R.id.btnHistorique).setOnClickListener(v ->
                startActivity(NavigationContract.dashboardToHistorique(this)));
    }
}
