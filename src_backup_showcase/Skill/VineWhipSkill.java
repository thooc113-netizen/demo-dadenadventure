package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class VineWhipSkill extends ActiveSkill {
    public VineWhipSkill(Playertest p) {
        super(p);
        this.id = 10;
        this.name = "Vine Whip";
        this.category = SkillCategory.ARCANE_SKILL;
        this.description = "Lash out with a growing thorny vine that inflicts Poison + Stun and grants Nature aura for Sanctuary.";
        this.themeColor = new Color(110, 235, 90);

        this.baseDmgMulti = 1.30f;
        this.dmgGrowthPerRank = 0.08f;
        this.basePierce = 99;
        this.pierceStepRanks = 1;
        this.maxBonusPierce = 0;

        this.staminaCost = 14;
        this.soulCost = 10;
        this.baseCooldown = 160;
        this.unlockCost = 1;
        this.baseUpgradeCost = 1;

        BufferedImage[] frames = new GetImageClass().loadVineWhip();
        if (frames != null && frames.length > 10) {
            this.icon = frames[10];
        } else if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.vinecast : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
