package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates an easy quadratic with integer roots:
 *   x² + bx + c = 0  →  asks for smaller root.
 * Distractors are the other root and small shifts.
 */
public class QuadraticGenerator implements QuestionGenerator {

    private final Random random = new Random();

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        // Roots in [-9..9], non-zero to keep the equation non-trivial.
        int r1 = nonZero(-9, 9);
        int r2 = nonZero(-9, 9);

        // (x - r1)(x - r2) = x² - (r1+r2)x + r1*r2
        int b = -(r1 + r2);
        int c = r1 * r2;

        String qText = "x\u00B2 "
                + signed(b) + "x "
                + signed(c) + " = 0   (smaller root = ?)";

        int smaller = Math.min(r1, r2);

        String[] options = null;
        if (Constants.TYPE_MULTIPLE_CHOICE.equals(questionType)) {
            List<String> opts = new ArrayList<>();
            opts.add(String.valueOf(smaller));
            opts.add(String.valueOf(Math.max(r1, r2)));
            int d1 = smaller + 1, d2 = smaller - 1;
            opts.add(String.valueOf(d1));
            opts.add(String.valueOf(d2));
            // Dedup while preserving first occurrence
            List<String> dedup = new ArrayList<>();
            for (String s : opts) if (!dedup.contains(s)) dedup.add(s);
            while (dedup.size() < 4) dedup.add(String.valueOf(smaller + dedup.size() * 3));
            while (dedup.size() > 4) dedup.remove(dedup.size() - 1);
            options = OptionsBuilder.shuffleStringOptions(dedup);
        }

        return new MathQuestion(
                qText,
                String.valueOf(smaller),
                Constants.MODULE_QUADRATIC,
                difficulty,
                questionType,
                options
        );
    }

    private int nonZero(int lo, int hi) {
        int v;
        do { v = random.nextInt(hi - lo + 1) + lo; } while (v == 0);
        return v;
    }

    /** Formats an integer coefficient with explicit sign, e.g. "+3" / "-5" / "+0" → "+ 0". */
    private String signed(int n) {
        return (n >= 0 ? "+ " : "- ") + Math.abs(n);
    }
}
