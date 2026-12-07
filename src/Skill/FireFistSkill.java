package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class FireFistSkill extends ActiveSkill {
    public FireFistSkill(Playertest p) {
        super(p);
        this.id = 9;
        this.name = "Fire Fist";
        this.category = SkillCategory.ARCANE_SKILL;
        this.description = "Launch a blazing fire fist that inflicts Burn, explodes in an AoE, and triggers Thermal Shock, Venom Detonate, or Overload.";
        this.themeColor = new Color(255, 130, 40);

        this.baseDmgMulti = 1.20f;
        this.dmgGrowthPerRank = 0.07f;
        this.basePierce = 2;
        this.pierceStepRanks = 3;
        this.maxBonusPierce = 3;

        this.staminaCost = 16;
        this.soulCost = 12;
        this.baseCooldown = 180;
        this.unlockCost = 1;
        this.baseUpgradeCost = 1;

        BufferedImage[] frames = new GetImageClass().loadFireFistLoop();
        if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.firecast : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
