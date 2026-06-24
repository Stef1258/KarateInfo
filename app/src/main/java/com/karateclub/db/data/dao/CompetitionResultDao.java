package com.karateclub.db.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.karateclub.db.data.entity.CompetitionResult;

import java.util.List;

@Dao
public interface CompetitionResultDao {

    @Insert
    long insert(CompetitionResult result);

    @Update
    void update(CompetitionResult result);

    @Delete
    void delete(CompetitionResult result);

    @Query("SELECT * FROM results WHERE competitorId = :competitorId ORDER BY year DESC, id DESC")
    LiveData<List<CompetitionResult>> getForCompetitorLive(long competitorId);

    @Query("SELECT * FROM results WHERE id = :id")
    CompetitionResult getByIdSync(long id);

    @Query("SELECT COUNT(*) FROM results WHERE competitorId = :competitorId")
    int countForCompetitor(long competitorId);
}
