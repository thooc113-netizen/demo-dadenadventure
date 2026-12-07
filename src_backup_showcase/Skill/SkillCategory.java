package Skill;

import java.awt.Color;

public enum SkillCategory {
    SOUL_SKILL("Soul Skill", new Color(100, 235, 255)),
    ARCANE_SKILL("Arcane Arts", new Color(175, 130, 255)),
    ULTIMATE_SKILL("Ultimate Arts", new Color(255, 185, 80));

    public final String displayName;
    public final Color accentColor;

    SkillCategory(String displayName, Color accentColor) {
        this.displayName = displayName;
        this.accentColor = accentColor;
    }
}
