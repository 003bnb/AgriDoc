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
    private final MutableLiveData<List<EntityHistorique>> allHistorique = new MutableLiveData<>();

    public HistoriqueViewModel(@NonNull Application application) {
        super(application);
        repository = new HistoriqueRepository(application);
        loadHistorique();
    }

    public void loadHistorique() {
        repository.getAllDiagnostics(allHistorique::postValue);
    }

    public LiveData<List<EntityHistorique>> getAllHistorique() {
        return allHistorique;
    }

    public void insert(EntityHistorique entity, HistoriqueRepository.RepositoryCallback<Long> callback) {
        repository.insert(entity, callback);
    }
}
