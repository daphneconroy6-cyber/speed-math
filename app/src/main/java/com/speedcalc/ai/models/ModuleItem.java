package com.speedcalc.ai.models;

import java.io.Serializable;

/**
 * Represents a single practice module shown in the module grid.
 */
public class ModuleItem implements Serializable {

    private final String moduleId;
    private final String moduleName;
    private final String categoryName;
    private final int iconRes;
    private final String questionType;
    private final String defaultDifficulty;

    public ModuleItem(String moduleId, String moduleName, String categoryName,
                      int iconRes, String questionType, String defaultDifficulty) {
        this.moduleId = moduleId;
        this.moduleName = moduleName;
        this.categoryName = categoryName;
        this.iconRes = iconRes;
        this.questionType = questionType;
        this.defaultDifficulty = defaultDifficulty;
    }

    public String getModuleId() { return moduleId; }
    public String getModuleName() { return moduleName; }
    public String getCategoryName() { return categoryName; }
    public int getIconRes() { return iconRes; }
    public String getQuestionType() { return questionType; }
    public String getDefaultDifficulty() { return defaultDifficulty; }
}
