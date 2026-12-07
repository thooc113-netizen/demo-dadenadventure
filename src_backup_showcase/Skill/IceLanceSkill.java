package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class IceLanceSkill extends ActiveSkill {
    public IceLanceSkill(Playertest p) {
        super(p);
        this.id = 8;
        this.name = "Ice Lance";
        this.category = SkillCategory.ARCANE_SKILL;
        this.description = "Hurl a piercing frost lance that freezes enemies and sets up Shatter or Thermal Shock.";
        this.themeColor = new Color(130, 235, 255);

        this.baseDmgMulti = 1.15f;
        this.dmgGrowthPerRank = 0.065f;
        this.basePierce = 2;
        this.pierceStepRanks = 3;
        this.maxBonusPierce = 3;

        this.staminaCost = 16;
        this.soulCost = 12;
        this.baseCooldown = 180;
        this.unlockCost = 1;
        this.baseUpgradeCost = 1;

        BufferedImage[] frames = new GetImageClass().loadIceLance();
        if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.icecast : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
