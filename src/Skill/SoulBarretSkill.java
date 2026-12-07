package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.GetImageClass;
import entities.Playertest;
import entities.Soul;
import states.State;

public class SoulBarretSkill extends ActiveSkill {
    public SoulBarretSkill(Playertest p) {
        super(p);
        this.id = 6;
        this.name = "Soul Barret";
        this.category = SkillCategory.SOUL_SKILL;
        this.description = "Command your released Soul to enter Light Barret stance and fire homing volleys.";
        this.themeColor = new Color(130, 245, 255);

        this.baseDmgMulti = 1.25f;
        this.dmgGrowthPerRank = 0.08f;
        this.basePierce = 1;
        this.pierceStepRanks = 3;
        this.maxBonusPierce = 2;

        this.staminaCost = 12;
        this.soulCost = 10;
        this.baseCooldown = 210;
        this.unlockCost = 1;
        this.baseUpgradeCost = 2;

        BufferedImage[] frames = new GetImageClass().loadChronoClock();
        if (frames != null && frames.length > 0) {
            this.icon = frames[frames.length / 2];
        }
        syncSkillToState(p);
    }

    @Override
    protected State getTargetState(Playertest p) {
        return null;
    }

    @Override
    public boolean conditionChecker(Playertest p) {
        if (!super.conditionChecker(p)) return false;
        if (p.soul == null || !p.SoulReleased) return false;
        return p.soul.getSoulState() != Soul.State.LIGHTBARRET;
    }

    @Override
    public void activate(Playertest p) {
        if (!conditionChecker(p)) return;
        syncSkillToState(p);
        p.stats.stamina = Math.max(0, p.stats.stamina - this.syncedStaminaCost);
        p.stats.soulEnergy = Math.max(0, p.stats.soulEnergy - this.syncedSoulCost);
        p.soul.activateLightBarret();
        this.cooldownTimer = this.syncedCooldownTicks;
    }
}
