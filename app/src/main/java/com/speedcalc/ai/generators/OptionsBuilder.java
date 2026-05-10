package com.speedcalc.ai.generators;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

/** Shared helper for generating 4 shuffled MCQ options with plausible distractors. */
final class OptionsBuilder {

    private OptionsBuilder() {}

    private static final Random R = new Random();

    static String[] buildIntOptions(int correct) {
        LinkedHashSet<Integer> set = new LinkedHashSet<>();
        set.add(correct);
        int safety = 0;
        int[] deltas = { 1, -1, 2, -2, 3, -3, 5, -5, 7, -7, 10 };
        while (set.size() < 4 && safety++ < 40) {
            int d = deltas[R.nextInt(deltas.length)];
            int candidate = correct + d * (R.nextInt(3) + 1);
            if (candidate != correct) set.add(candidate);
        }
        // Ensure at least 4
        while (set.size() < 4) set.add(correct + set.size() * 11);

        java.util.ArrayList<Integer> list = new java.util.ArrayList<>(set);
        Collections.shuffle(list);
        String[] out = new String[4];
        for (int i = 0; i < 4; i++) out[i] = String.valueOf(list.get(i));
        return out;
    }

    static String[] shuffleStringOptions(List<String> options) {
        Collections.shuffle(options);
        return options.toArray(new String[0]);
    }
}
