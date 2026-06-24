package com.karateclub.db.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.karateclub.db.data.AppDatabase;
import com.karateclub.db.data.dao.CompetitionResultDao;
import com.karateclub.db.data.dao.CompetitorDao;
import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.data.relation.CompetitorWithResults;

import java.util.List;

/**
 * Repository слой - единствената точка за достъп до данните.
 * ViewModel-ите говорят само с него, не директно с Room.
 */
public class KarateRepository {

    public interface InsertCallback {
        void onInserted(long id);
    }

    private final CompetitorDao competitorDao;
    private final CompetitionResultDao resultDao;

    public KarateRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        competitorDao = db.competitorDao();
        resultDao = db.competitionResultDao();
    }

    // ---------- Competitor ----------

    public LiveData<List<Competitor>> getAllCompetitors() {
        return competitorDao.getAllLive();
    }

    public LiveData<Competitor> getCompetitor(long id) {
        return competitorDao.getByIdLive(id);
    }

    public LiveData<CompetitorWithResults> getCompetitorWithResults(long id) {
        return competitorDao.getWithResultsLive(id);
    }

    public void insertCompetitor(final Competitor competitor, final InsertCallback callback) {
        AppDatabase.databaseExecutor.execute(() -> {
            long id = competitorDao.insert(competitor);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }

    public void updateCompetitor(final Competitor competitor) {
        AppDatabase.databaseExecutor.execute(() -> competitorDao.update(competitor));
    }

    public void deleteCompetitor(final Competitor competitor) {
        AppDatabase.databaseExecutor.execute(() -> competitorDao.delete(competitor));
    }

    // ---------- CompetitionResult ----------

    public LiveData<List<CompetitionResult>> getResultsForCompetitor(long competitorId) {
        return resultDao.getForCompetitorLive(competitorId);
    }

    public void insertResult(final CompetitionResult result) {
        AppDatabase.databaseExecutor.execute(() -> resultDao.insert(result));
    }

    public void updateResult(final CompetitionResult result) {
        AppDatabase.databaseExecutor.execute(() -> resultDao.update(result));
    }

    public void deleteResult(final CompetitionResult result) {
        AppDatabase.databaseExecutor.execute(() -> resultDao.delete(result));
    }
}
