package com.karateclub.db.ui.results;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.repository.KarateRepository;

import java.util.List;

public class ResultsViewModel extends AndroidViewModel {

    private final KarateRepository repository;

    public ResultsViewModel(@NonNull Application application) {
        super(application);
        repository = new KarateRepository(application);
    }

    public LiveData<List<CompetitionResult>> getResults(long competitorId) {
        return repository.getResultsForCompetitor(competitorId);
    }

    public void insert(CompetitionResult result) {
        repository.insertResult(result);
    }

    public void update(CompetitionResult result) {
        repository.updateResult(result);
    }

    public void delete(CompetitionResult result) {
        repository.deleteResult(result);
    }
}
