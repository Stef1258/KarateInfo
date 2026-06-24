package com.karateclub.db.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Състезател от клуба. Една от двете таблици в базата (one-to-many към CompetitionResult).
 */
@Entity(tableName = "competitors")
public class Competitor {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String fullName = "";

    /** Дебютна година (първа година на състезаване). */
    public int debutYear;

    /** Пояс / степен (напр. "Кафяв", "Черен 1 дан"). По избор. */
    public String belt;

    /** Абсолютен път до снимката във вътрешната памет на приложението. Може да е null. */
    public String photoPath;

    public Competitor() {
    }

    public Competitor(@NonNull String fullName, int debutYear, String belt, String photoPath) {
        this.fullName = fullName;
        this.debutYear = debutYear;
        this.belt = belt;
        this.photoPath = photoPath;
    }
}
