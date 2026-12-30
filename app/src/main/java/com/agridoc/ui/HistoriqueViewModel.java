package com.agridoc.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.agridoc.data.local.EntityHistorique;
import com.agridoc.data.repository.HistoriqueRepository;

import java.util.List;

public class HistoriqueViewModel extends AndroidViewModel {

    private final HistoriqueRepository repository;
    private final MutableLiveData<List<EntityHistorique>> diagnostics = new MutableLiveData<>();

    public HistoriqueViewModel(@NonNull Application application) {
        super(application);
        repository = new HistoriqueRepository(application);
        charger();
    }

    public LiveData<List<EntityHistorique>> getDiagnostics() {
        return diagnostics;
    }

    public void charger() {
        // le callback arrive hors du thread principal : postValue obligatoire
        repository.getAllDiagnostics(diagnostics::postValue);
    }

    public void ajouter(EntityHistorique historique) {
        repository.insert(historique, id -> charger());
    }
}