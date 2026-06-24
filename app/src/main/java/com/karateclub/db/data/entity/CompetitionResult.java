package com.karateclub.db.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Едно участие на състезател в турнир (резултат). Свързано с Competitor чрез competitorId.
 * При триене на състезател се трият и неговите резултати (CASCADE).
 */
@Entity(
        tableName = "results",
        foreignKeys = @ForeignKey(
                entity = Competitor.class,
                parentColumns = "id",
                childColumns = "competitorId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("competitorId")}
)
public class CompetitionResult {

    // Стойности за дисциплина
    public static final String DISC_KATA = "Ката";
    public static final String DISC_KUMITE = "Кумите";

    // Стойности за вид турнир
    public static final String TYPE_REPUBLICAN = "Републикански";
    public static final String TYPE_EUROPEAN = "Европейски";
    public static final String TYPE_INTERNATIONAL = "Международен";

    // Стойности за медал
    public static final String MEDAL_GOLD = "Злато";
    public static final String MEDAL_SILVER = "Сребро";
    public static final String MEDAL_BRONZE = "Бронз";
    public static final String MEDAL_NONE = "Без медал";

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Към кой състезател се отнася. */
    public long competitorId;

    @NonNull
    public String tournamentName = "";

    /** Вид турнир: Републикански / Европейски / Международен. */
    @NonNull
    public String tournamentType = TYPE_REPUBLICAN;

    /** Дисциплина: Ката или Кумите. */
    @NonNull
    public String discipline = DISC_KUMITE;

    /** Възрастова категория (до 10/12/14/16/18, U21, Мъже/Жени). */
    public String ageCategory;

    /** Килограмова категория - свободен текст (различна за всеки турнир). */
    public String weightCategory;

    /** Година на турнира (за графиките по години). */
    public int year;

    /** Класиране - място (1, 2, 3, ...). */
    public int placement;

    /** Тип медал: Злато / Сребро / Бронз / Без медал. */
    @NonNull
    public String medal = MEDAL_NONE;

    public CompetitionResult() {
    }
}
