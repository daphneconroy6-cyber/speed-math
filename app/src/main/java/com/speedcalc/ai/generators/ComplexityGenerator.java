package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.Random;

/**
 * Mixed-operator expression with BODMAS, e.g. "12 + 8 × 3 - 4 = ?".
 * Uses two or three operators depending on difficulty.
 */
public class ComplexityGenerator implements QuestionGenerator {

    private final Random random = new Random();

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        if (to <= from) to = from + 1;
        int ops = Constants.DIFF_HARD.equals(difficulty) ? 3 : 2;

        int[] nums = new int[ops + 1];
        char[] opChars = new char[ops];
        for (int i = 0; i <= ops; i++) nums[i] = random.nextInt(to - from + 1) + from;

        char[] pool = { '+', '-', '\u00D7' };
        for (int i = 0; i < ops; i++) opChars[i] = pool[random.nextInt(pool.length)];

        // Evaluate with BODMAS: first pass for '×', then left-to-right for +/-
        // Build operand/operator arrays for evaluation
        long[] operands = new long[ops + 1];
        for (int i = 0; i <= ops; i++) operands[i] = nums[i];
        char[] ch = opChars.clone();

        // First pass: resolve multiplications
        int w = 0;
        long[] reducedOps = new long[ops + 1];
        char[] reducedCh = new char[ops];
        reducedOps[0] = operands[0];
        for (int i = 0; i < ops; i++) {
            if (ch[i] == '\u00D7') {
                reducedOps[w] *= operands[i + 1];
            } else {
                reducedCh[w] = ch[i];
                w++;
                reducedOps[w] = operands[i + 1];
            }
        }

        // Second pass: left-to-right + / -
        long result = reducedOps[0];
        for (int i = 0; i < w; i++) {
            if (reducedCh[i] == '+') result += reducedOps[i + 1];
            else result -= reducedOps[i + 1];
        }

        StringBuilder q = new StringBuilder().append(nums[0]);
        for (int i = 0; i < ops; i++) {
            q.append(' ').append(opChars[i]).append(' ').append(nums[i + 1]);
        }
        q.append(" = ?");

        String[] options = null;
        if (Constants.TYPE_MULTIPLE_CHOICE.equals(questionType)) {
            options = OptionsBuilder.buildIntOptions((int) result);
        }

        return new MathQuestion(
                q.toString(),
                String.valueOf(result),
                Constants.MODULE_COMPLEXITY,
                difficulty,
                questionType,
                options
        );
    }
}
