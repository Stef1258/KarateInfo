package com.karateclub.db.ui.edit;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.repository.KarateRepository;

public class EditCompetitorViewModel extends AndroidViewModel {

    private final KarateRepository repository;

    public EditCompetitorViewModel(@NonNull Application application) {
        super(application);
        repository = new KarateRepository(application);
    }

    public LiveData<Competitor> getCompetitor(long id) {
        return repository.getCompetitor(id);
    }

    public void insert(Competitor competitor, KarateRepository.InsertCallback callback) {
        repository.insertCompetitor(competitor, callback);
    }

    public void update(Competitor competitor) {
        repository.updateCompetitor(competitor);
    }
}
