package Skill;

import entities.GetImageClass;
import entities.Playertest;
import java.awt.Color;
import java.awt.image.BufferedImage;
import states.State;

public class EnumaElish extends ActiveSkill {
    public EnumaElish(Playertest p) {
        super(p);
        this.id = 4;
        this.name = "Enuma Elish";
        this.category = SkillCategory.ULTIMATE_SKILL;
        this.description = "Manifest Ea to unseal, fire a screen-spanning crimson rupture beam, and dissolve.";
        this.themeColor = new Color(255, 70, 70);

        this.baseDmgMulti = 2.20f;
        this.dmgGrowthPerRank = 0.12f;
        this.basePierce = 99;
        this.pierceStepRanks = 10;
        this.maxBonusPierce = 0;

        this.staminaCost = 25;
        this.soulCost = 100;
        this.baseCooldown = 360;
        this.unlockCost = 1;
        this.baseUpgradeCost = 2;

        BufferedImage[] frames = new GetImageClass().loadEnumaElishBeam();
        if (frames != null && frames.length > 12) {
            this.icon = frames[12];
        } else if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.enumaElish : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
