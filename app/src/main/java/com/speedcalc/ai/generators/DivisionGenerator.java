package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.Random;

public class DivisionGenerator implements QuestionGenerator {

    private final Random random = new Random();

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        if (to <= from) to = from + 1;
        int divisorFrom = Math.max(from, 2);
        int divisorTo = Math.max(divisorFrom + 1, Math.min(to, 20));

        int divisor = random.nextInt(divisorTo - divisorFrom + 1) + divisorFrom;
        int quotient = random.nextInt(Math.max(2, to - from)) + 2;
        int dividend = divisor * quotient;

        String qText = dividend + " \u00F7 " + divisor + " = ?";

        String[] options = null;
        if (Constants.TYPE_MULTIPLE_CHOICE.equals(questionType)) {
            options = OptionsBuilder.buildIntOptions(quotient);
        }

        return new MathQuestion(
                qText,
                String.valueOf(quotient),
                Constants.MODULE_DIVISION,
                difficulty,
                questionType,
                options
        );
    }
}
