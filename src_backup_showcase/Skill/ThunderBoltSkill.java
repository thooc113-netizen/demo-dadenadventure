package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class ThunderBoltSkill extends ActiveSkill {
    public ThunderBoltSkill(Playertest p) {
        super(p);
        this.id = 7;
        this.name = "Thunder Bolt";
        this.category = SkillCategory.ARCANE_SKILL;
        this.description = "Launch a piercing lightning bolt that stuns enemies and triggers Overload.";
        this.themeColor = new Color(110, 215, 255);

        this.baseDmgMulti = 1.25f;
        this.dmgGrowthPerRank = 0.07f;
        this.basePierce = 2;
        this.pierceStepRanks = 3;
        this.maxBonusPierce = 3;

        this.staminaCost = 16;
        this.soulCost = 12;
        this.baseCooldown = 180;
        this.unlockCost = 1;
        this.baseUpgradeCost = 1;

        BufferedImage[] frames = new GetImageClass().loadThunderBolt();
        if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.thundercast : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
