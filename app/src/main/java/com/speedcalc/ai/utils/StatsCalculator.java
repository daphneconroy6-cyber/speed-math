package com.speedcalc.ai.utils;

import com.speedcalc.ai.database.Attempt;
import com.speedcalc.ai.database.AttemptQuestion;
import com.speedcalc.ai.models.UserStats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregates {@link Attempt}s and {@link AttemptQuestion}s into dashboard-ready stats.
 */
public final class StatsCalculator {

    private StatsCalculator() {}

    public static UserStats fromAttempts(List<Attempt> attempts) {
        UserStats s = new UserStats();
        if (attempts == null || attempts.isEmpty()) return s;

        long totalTime = 0L;
        for (Attempt a : attempts) {
            s.totalQuestions += a.totalQuestions;
            s.totalCorrect += a.correctCount;
            s.totalWrong += a.wrongCount;
            s.totalSkipped += a.skippedCount;
            s.totalDurationMillis += a.durationMillis;
            totalTime += a.durationMillis;
        }
        s.totalAttempts = attempts.size();
        s.accuracy = ScoreCalculator.accuracy(s.totalCorrect, s.totalQuestions);
        s.averageTimeSeconds = s.totalQuestions > 0
                ? ((double) totalTime / 1000.0) / s.totalQuestions
                : 0.0;
        return s;
    }

    /**
     * Populates {@link UserStats#strongTopic} and {@link UserStats#weakTopic} from
     * per-question history. Pass in stats from {@link #fromAttempts(List)} first.
     */
    public static void enrichWithTopics(UserStats stats, List<AttemptQuestion> allQuestions) {
        if (allQuestions == null || allQuestions.isEmpty()) return;

        Map<String, int[]> byModule = new HashMap<>(); // module -> [correct, total]
        for (AttemptQuestion q : allQuestions) {
            String m = q.moduleName == null ? "Unknown" : q.moduleName;
            int[] cur = byModule.get(m);
            if (cur == null) { cur = new int[2]; byModule.put(m, cur); }
            if (Constants.STATUS_CORRECT.equals(q.status)) cur[0]++;
            cur[1]++;
        }

        double bestAcc = -1, worstAcc = 101;
        for (Map.Entry<String, int[]> e : byModule.entrySet()) {
            int[] v = e.getValue();
            if (v[1] < 3) continue; // need at least 3 questions for a signal
            double acc = (double) v[0] / v[1] * 100.0;
            if (acc > bestAcc) { bestAcc = acc; stats.strongTopic = e.getKey(); }
            if (acc < worstAcc) { worstAcc = acc; stats.weakTopic = e.getKey(); }
        }
    }
}
