package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.Random;

/**
 * Generates questions of the form:
 *   P% of N + ? = Q% of M
 * where the ? is the missing integer. The result may be negative.
 */
public class SimplificationGenerator implements QuestionGenerator {

    private final Random random = new Random();

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        // Pick clean percentages that divide evenly into common multiples of 10.
        int[] percents = { 10, 20, 25, 30, 40, 50, 60, 70, 75, 80 };

        int leftPercent = percents[random.nextInt(percents.length)];
        int rightPercent = percents[random.nextInt(percents.length)];
        int leftNumber = (random.nextInt(20) + 5) * 10;   // 50..250
        int rightNumber = (random.nextInt(20) + 5) * 10;  // 50..250

        int leftValue = (leftPercent * leftNumber) / 100;
        int rightValue = (rightPercent * rightNumber) / 100;
        int answer = rightValue - leftValue;

        String qText = leftPercent + "% of " + leftNumber + " + ? = "
                + rightPercent + "% of " + rightNumber;

        String[] options = null;
        if (Constants.TYPE_MULTIPLE_CHOICE.equals(questionType)) {
            options = OptionsBuilder.buildIntOptions(answer);
        }

        return new MathQuestion(
                qText,
                String.valueOf(answer),
                Constants.MODULE_SIMPLIFICATION,
                difficulty,
                questionType,
                options
        );
    }
}
