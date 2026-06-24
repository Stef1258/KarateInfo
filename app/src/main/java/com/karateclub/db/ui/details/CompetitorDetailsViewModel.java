package com.karateclub.db.ui.details;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.data.relation.CompetitorWithResults;
import com.karateclub.db.repository.KarateRepository;

public class CompetitorDetailsViewModel extends AndroidViewModel {

    private final KarateRepository repository;

    public CompetitorDetailsViewModel(@NonNull Application application) {
        super(application);
        repository = new KarateRepository(application);
    }

    public LiveData<CompetitorWithResults> getCompetitorWithResults(long id) {
        return repository.getCompetitorWithResults(id);
    }

    public void delete(Competitor competitor) {
        repository.deleteCompetitor(competitor);
    }
}
