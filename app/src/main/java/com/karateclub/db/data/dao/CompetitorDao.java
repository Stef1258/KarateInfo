package com.karateclub.db.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.data.relation.CompetitorWithResults;

import java.util.List;

@Dao
public interface CompetitorDao {

    @Insert
    long insert(Competitor competitor);

    @Update
    void update(Competitor competitor);

    @Delete
    void delete(Competitor competitor);

    @Query("SELECT * FROM competitors ORDER BY fullName COLLATE NOCASE ASC")
    LiveData<List<Competitor>> getAllLive();

    @Query("SELECT * FROM competitors WHERE id = :id")
    LiveData<Competitor> getByIdLive(long id);

    @Query("SELECT * FROM competitors WHERE id = :id")
    Competitor getByIdSync(long id);

    @Transaction
    @Query("SELECT * FROM competitors WHERE id = :id")
    LiveData<CompetitorWithResults> getWithResultsLive(long id);
}
