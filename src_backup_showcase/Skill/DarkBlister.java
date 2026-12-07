package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class DarkBlister extends ActiveSkill {
    public DarkBlister(Playertest p) {
        super(p);
        this.id = 1;
        this.name = "Dark Blister";
        this.category = SkillCategory.ARCANE_SKILL;
        this.description = "Unleash an accelerating dark wave that pierces through multiple enemies.";
        this.themeColor = new Color(175, 95, 255);

        this.baseDmgMulti = 1.15f;
        this.dmgGrowthPerRank = 0.065f;
        this.basePierce = 2;
        this.pierceStepRanks = 3;
        this.maxBonusPierce = 3;

        this.staminaCost = 18;
        this.soulCost = 12;
        this.baseCooldown = 180;
        this.unlockCost = 1;
        this.baseUpgradeCost = 1;

        BufferedImage[] frames = new GetImageClass().loadDarkBlisterProjectile();
        if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.darkblist : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
