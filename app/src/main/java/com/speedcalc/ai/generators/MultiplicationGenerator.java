package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.Random;

public class MultiplicationGenerator implements QuestionGenerator {

    private final Random random = new Random();

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        if (to <= from) to = from + 1;
        // Narrow the range for Hard to keep mental math feasible: cap at 2-digit * 2-digit.
        int localTo = Constants.DIFF_HARD.equals(difficulty) ? Math.min(to, 99) : Math.min(to, 30);
        int localFrom = Math.max(from, 2);
        if (localTo <= localFrom) localTo = localFrom + 1;

        int a = random.nextInt(localTo - localFrom + 1) + localFrom;
        int b = random.nextInt(localTo - localFrom + 1) + localFrom;
        int answer = a * b;

        String qText = a + " \u00D7 " + b + " = ?";

        String[] options = null;
        if (Constants.TYPE_MULTIPLE_CHOICE.equals(questionType)) {
            options = OptionsBuilder.buildIntOptions(answer);
        }

        return new MathQuestion(
                qText,
                String.valueOf(answer),
                Constants.MODULE_MULTIPLICATION,
                difficulty,
                questionType,
                options
        );
    }
}
