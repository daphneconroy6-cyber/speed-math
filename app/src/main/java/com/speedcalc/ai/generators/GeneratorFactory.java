package com.speedcalc.ai.generators;

import com.speedcalc.ai.utils.Constants;

/**
 * Returns the correct generator for a given module name.
 */
public final class GeneratorFactory {

    private GeneratorFactory() {}

    public static QuestionGenerator forModule(String moduleName) {
        if (moduleName == null) return new AdditionGenerator();
        switch (moduleName) {
            case Constants.MODULE_SUBTRACTION: return new SubtractionGenerator();
            case Constants.MODULE_MULTIPLICATION: return new MultiplicationGenerator();
            case Constants.MODULE_DIVISION: return new DivisionGenerator();
            case Constants.MODULE_SIMPLIFICATION: return new SimplificationGenerator();
            case Constants.MODULE_QUADRATIC: return new QuadraticGenerator();
            case Constants.MODULE_COMPLEXITY: return new ComplexityGenerator();
            case Constants.MODULE_WORKOUT: return new WorkoutGenerator();
            case Constants.MODULE_ADDITION:
            default:
                return new AdditionGenerator();
        }
    }
}
