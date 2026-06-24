package com.karateclub.db.ui.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.repository.KarateRepository;

import java.util.List;

public class CompetitorListViewModel extends AndroidViewModel {

    private final KarateRepository repository;
    private final LiveData<List<Competitor>> competitors;

    public CompetitorListViewModel(@NonNull Application application) {
        super(application);
        repository = new KarateRepository(application);
        competitors = repository.getAllCompetitors();
    }

    public LiveData<List<Competitor>> getCompetitors() {
        return competitors;
    }

    public void delete(Competitor competitor) {
        repository.deleteCompetitor(competitor);
    }
}
