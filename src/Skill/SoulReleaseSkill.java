package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class SoulReleaseSkill extends ActiveSkill {
    public SoulReleaseSkill(Playertest p) {
        super(p);
        this.id = 5;
        this.name = "Soul Release";
        this.category = SkillCategory.SOUL_SKILL;
        this.description = "Awaken the dormant Soul within, unlocking heightened resonance and Soul arts.";
        this.themeColor = new Color(100, 235, 255);

        this.baseDmgMulti = 1.00f;
        this.dmgGrowthPerRank = 0.05f;
        this.basePierce = 1;
        this.pierceStepRanks = 5;
        this.maxBonusPierce = 1;

        this.staminaCost = 10;
        this.soulCost = 0;
        this.baseCooldown = 240;
        this.unlockCost = 1;
        this.baseUpgradeCost = 1;

        BufferedImage[] frames = new GetImageClass().loadChronusCycle();
        if (frames != null && frames.length > 0) {
            this.icon = frames[frames.length / 2];
        }
        syncSkillToState(p);
    }

    @Override
    public int getCurrentSoulCost() {
        return 0;
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.soulrelease : null;
    }

    @Override
    public boolean conditionChecker(Playertest p) {
        if (!super.conditionChecker(p)) return false;
        return !p.SoulReleased;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
