package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.utils.Constants;

import java.util.Random;

/**
 * Picks a random generator (Addition / Subtraction / Multiplication / Division /
 * Simplification) for each question to simulate a mixed workout.
 */
public class WorkoutGenerator implements QuestionGenerator {

    private final Random random = new Random();

    private final QuestionGenerator[] pool = new QuestionGenerator[] {
            new AdditionGenerator(),
            new SubtractionGenerator(),
            new MultiplicationGenerator(),
            new DivisionGenerator(),
            new SimplificationGenerator()
    };

    @Override
    public MathQuestion generateQuestion(int from, int to, int numbersInQuestion,
                                         String difficulty, String questionType) {
        QuestionGenerator g = pool[random.nextInt(pool.length)];
        MathQuestion q = g.generateQuestion(from, to, numbersInQuestion, difficulty, questionType);
        // Keep original module label so the Review screen can tell which sub-module it was.
        if (q.getModuleName() == null) q.setModuleName(Constants.MODULE_WORKOUT);
        return q;
    }
}
