package com.speedcalc.ai.models;

import java.io.Serializable;

/**
 * Configuration chosen on the Practice Setup bottom sheet before a session.
 * Passed via Intent extras to {@link com.speedcalc.ai.activities.PracticeActivity}.
 */
public class PracticeConfig implements Serializable {

    public static final String EXTRA_KEY = "practice_config";

    public String moduleId;
    public String moduleName;
    public int fromRange;
    public int toRange;
    public int numbersInQuestion;
    public String difficulty;      // Easy / Medium / Hard
    public String questionMode;    // NUMBER_RANGE / RANDOM
    public String questionType;    // DIRECT_INPUT / MULTIPLE_CHOICE
    public int totalQuestions;

    public PracticeConfig() {}
}
