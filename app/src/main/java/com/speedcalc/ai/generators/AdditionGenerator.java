package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.Random;

public class AdditionGenerator implements QuestionGenerator {

    private final Random random = new Random();

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        if (numbersInQuestion < 2) numbersInQuestion = 2;
        if (to <= from) to = from + 1;

        int sum = 0;
        StringBuilder q = new StringBuilder();
        for (int i = 0; i < numbersInQuestion; i++) {
            int n = random.nextInt(to - from + 1) + from;
            sum += n;
            q.append(n);
            if (i < numbersInQuestion - 1) q.append(" + ");
        }
        q.append(" = ?");

        String[] options = null;
        if (Constants.TYPE_MULTIPLE_CHOICE.equals(questionType)) {
            options = OptionsBuilder.buildIntOptions(sum);
        }

        return new MathQuestion(
                q.toString(),
                String.valueOf(sum),
                Constants.MODULE_ADDITION,
                difficulty,
                questionType,
                options
        );
    }
}
