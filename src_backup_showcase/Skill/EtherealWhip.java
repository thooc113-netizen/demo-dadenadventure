package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import states.State;

public class EtherealWhip extends ActiveSkill {
    public EtherealWhip(Playertest p) {
        super(p);
        this.id = 3;
        this.name = "Ethereal Whip";
        this.category = SkillCategory.ULTIMATE_SKILL;
        this.description = "Summon a golden lightning whip at the cursor that strikes down and erupts.";
        this.themeColor = new Color(255, 215, 75);

        this.baseDmgMulti = 1.65f;
        this.dmgGrowthPerRank = 0.085f;
        this.basePierce = 4;
        this.pierceStepRanks = 3;
        this.maxBonusPierce = 4;

        this.staminaCost = 20;
        this.soulCost = 30;
        this.baseCooldown = 270;
        this.unlockCost = 1;
        this.baseUpgradeCost = 2;

        BufferedImage[] frames = new GetImageClass().loadEtherealWhipLaunch();
        if (frames != null && frames.length > 2) {
            this.icon = frames[2];
        } else if (frames != null && frames.length > 0) {
            this.icon = frames[0];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return (p != null) ? p.etherealwhip : null;
    }

    @Override
    public void activate(Playertest p) {
        triggerStateAndConsumeResources(p);
    }
}
