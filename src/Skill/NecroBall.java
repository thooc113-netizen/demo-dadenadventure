package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class NecroBall extends ActiveSkill {
    public NecroBall(Playertest p) {
        super(p);
        this.id = 2;
        this.name = "Necro Ball";
        this.category = SkillCategory.ARCANE_SKILL;
        this.description = "Fire a condensed necrotic orb dealing heavy burst damage.";
        this.themeColor = new Color(95, 235, 195);

        this.baseDmgMulti = 1.40f;
        this.dmgGrowthPerRank = 0.075f;
        this.basePierce = 1;
        this.pierceStepRanks = 4;
        this.maxBonusPierce = 2;

        this.staminaCost = 22;
        this.soulCost = 15;
        this.baseCooldown = 240;
        this.unlockCost = 1;
        this.baseUpgradeCost = 2;

        BufferedImage[] frames = new GetImageClass().loadNecroBlaster();
        if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.necroblaster : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
