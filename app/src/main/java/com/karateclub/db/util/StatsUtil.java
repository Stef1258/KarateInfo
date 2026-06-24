package com.karateclub.db.util;

import com.karateclub.db.data.entity.CompetitionResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Изчислява обобщените данни за графиките от списъка с резултати на състезателя.
 * Тук НЕ се пази нищо - всичко се смята динамично от записите в базата.
 */
public final class StatsUtil {

    private StatsUtil() {
    }

    /** Най-добро класиране (най-малко място) за всяка година. Сортирано по година. */
    public static TreeMap<Integer, Integer> bestPlacementPerYear(List<CompetitionResult> results) {
        TreeMap<Integer, Integer> map = new TreeMap<>();
        for (CompetitionResult r : results) {
            if (r.placement <= 0) {
                continue;
            }
            Integer current = map.get(r.year);
            if (current == null || r.placement < current) {
                map.put(r.year, r.placement);
            }
        }
        return map;
    }

    /** Брой участия за всяка година. Сортирано по година. */
    public static TreeMap<Integer, Integer> participationsPerYear(List<CompetitionResult> results) {
        TreeMap<Integer, Integer> map = new TreeMap<>();
        for (CompetitionResult r : results) {
            Integer current = map.get(r.year);
            map.put(r.year, current == null ? 1 : current + 1);
        }
        return map;
    }

    /** Брой медали [Злато, Сребро, Бронз] по дисциплина (Ката / Кумите). */
    public static int[] medalsForDiscipline(List<CompetitionResult> results, String discipline) {
        int gold = 0, silver = 0, bronze = 0;
        for (CompetitionResult r : results) {
            if (!discipline.equals(r.discipline)) {
                continue;
            }
            switch (r.medal) {
                case CompetitionResult.MEDAL_GOLD:
                    gold++;
                    break;
                case CompetitionResult.MEDAL_SILVER:
                    silver++;
                    break;
                case CompetitionResult.MEDAL_BRONZE:
                    bronze++;
                    break;
                default:
                    break;
            }
        }
        return new int[]{gold, silver, bronze};
    }

    /** Разпределение на участията по вид турнир (Републикански / Европейски / Международен). */
    public static Map<String, Integer> typeDistribution(List<CompetitionResult> results) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (CompetitionResult r : results) {
            Integer current = map.get(r.tournamentType);
            map.put(r.tournamentType, current == null ? 1 : current + 1);
        }
        return map;
    }

    // ---- Обобщени числа за заглавния панел ----

    public static int totalParticipations(List<CompetitionResult> results) {
        return results.size();
    }

    public static int countMedal(List<CompetitionResult> results, String medal) {
        int n = 0;
        for (CompetitionResult r : results) {
            if (medal.equals(r.medal)) {
                n++;
            }
        }
        return n;
    }

    public static int totalMedals(List<CompetitionResult> results) {
        int n = 0;
        for (CompetitionResult r : results) {
            if (!CompetitionResult.MEDAL_NONE.equals(r.medal)) {
                n++;
            }
        }
        return n;
    }

    /** Помощно: ключовете (годините) като подреден списък. */
    public static List<Integer> sortedYears(TreeMap<Integer, Integer> map) {
        return new ArrayList<>(map.keySet());
    }
}
