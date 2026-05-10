package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.Random;

public class SubtractionGenerator implements QuestionGenerator {

    private final Random random = new Random();

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        if (numbersInQuestion < 2) numbersInQuestion = 2;
        if (to <= from) to = from + 1;

        // Start with the largest operand to keep intermediate results non-trivial.
        int first = random.nextInt(to - from + 1) + from;
        int result = first;
        StringBuilder q = new StringBuilder().append(first);

        for (int i = 1; i < numbersInQuestion; i++) {
            int n = random.nextInt(to - from + 1) + from;
            result -= n;
            q.append(" - ").append(n);
        }
        q.append(" = ?");

        String[] options = null;
        if (Constants.TYPE_MULTIPLE_CHOICE.equals(questionType)) {
            options = OptionsBuilder.buildIntOptions(result);
        }

        return new MathQuestion(
                q.toString(),
                String.valueOf(result),
                Constants.MODULE_SUBTRACTION,
                difficulty,
                questionType,
                options
        );
    }
}
