package com.speedcalc.ai.generators;

import com.speedcalc.ai.models.MathQuestion;

/**
 * Contract for a module-specific question factory. One instance per module.
 */
public interface QuestionGenerator {

    /**
     * Produce a new question for the current session.
     *
     * @param from              lower bound for operand range (inclusive)
     * @param to                upper bound for operand range (inclusive)
     * @param numbersInQuestion how many operands to combine (where applicable)
     * @param difficulty        Easy / Medium / Hard (may adjust ranges internally)
     * @param questionType      DIRECT_INPUT or MULTIPLE_CHOICE
     */
    MathQuestion generateQuestion(int from,
                                  int to,
                                  int numbersInQuestion,
                                  String difficulty,
                                  String questionType);
}
