package com.karateclub.db.data.relation;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.data.entity.Competitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Състезател заедно с всичките му резултати - one-to-many връзката,
 * която Room попълва автоматично.
 */
public class CompetitorWithResults {

    @Embedded
    public Competitor competitor;

    @Relation(
            parentColumn = "id",
            entityColumn = "competitorId"
    )
    public List<CompetitionResult> results = new ArrayList<>();
}
