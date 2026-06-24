package com.karateclub.db.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.karateclub.db.data.dao.CompetitionResultDao;
import com.karateclub.db.data.dao.CompetitorDao;
import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.data.entity.Competitor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Competitor.class, CompetitionResult.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CompetitorDao competitorDao();

    public abstract CompetitionResultDao competitionResultDao();

    private static volatile AppDatabase INSTANCE;

    /** Споделен пул нишки за всички операции по базата (записите не се правят на UI нишката). */
    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(4);

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "karate_club.db")
                            .addCallback(SEED_CALLBACK)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /** Зарежда няколко примерни записа при първото създаване на базата (за демонстрация). */
    private static final RoomDatabase.Callback SEED_CALLBACK = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseExecutor.execute(() -> {
                CompetitorDao cDao = INSTANCE.competitorDao();
                CompetitionResultDao rDao = INSTANCE.competitionResultDao();

                long id1 = cDao.insert(new Competitor("Иван Петров", 2019, "Черен 1 дан", null));
                long id2 = cDao.insert(new Competitor("Мария Георгиева", 2021, "Кафяв", null));

                rDao.insert(makeResult(id1, "Държавно първенство", CompetitionResult.TYPE_REPUBLICAN,
                        CompetitionResult.DISC_KUMITE, "U21", "-67 кг", 2022, 1, CompetitionResult.MEDAL_GOLD));
                rDao.insert(makeResult(id1, "Balkan Open", CompetitionResult.TYPE_INTERNATIONAL,
                        CompetitionResult.DISC_KUMITE, "Мъже", "-75 кг", 2023, 3, CompetitionResult.MEDAL_BRONZE));
                rDao.insert(makeResult(id1, "European Championship", CompetitionResult.TYPE_EUROPEAN,
                        CompetitionResult.DISC_KATA, "Мъже", "—", 2024, 2, CompetitionResult.MEDAL_SILVER));

                rDao.insert(makeResult(id2, "Купа София", CompetitionResult.TYPE_REPUBLICAN,
                        CompetitionResult.DISC_KATA, "до 18", "—", 2022, 1, CompetitionResult.MEDAL_GOLD));
                rDao.insert(makeResult(id2, "Държавно първенство", CompetitionResult.TYPE_REPUBLICAN,
                        CompetitionResult.DISC_KUMITE, "до 18", "-53 кг", 2023, 1, CompetitionResult.MEDAL_GOLD));
            });
        }
    };

    private static CompetitionResult makeResult(long competitorId, String name, String type,
                                                String discipline, String age, String weight,
                                                int year, int placement, String medal) {
        CompetitionResult r = new CompetitionResult();
        r.competitorId = competitorId;
        r.tournamentName = name;
        r.tournamentType = type;
        r.discipline = discipline;
        r.ageCategory = age;
        r.weightCategory = weight;
        r.year = year;
        r.placement = placement;
        r.medal = medal;
        return r;
    }
}
