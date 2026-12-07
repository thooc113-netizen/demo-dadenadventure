package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.Playertest;
import states.State;

public abstract class ActiveSkill {
    public int id;
    public String name;
    public SkillCategory category = SkillCategory.ARCANE_SKILL;
    public String description = "";
    public int rank = 1;
    public int maxRank = 10;

    public int baseCooldown = 180;
    public int cooldownTimer = 0;
    public int staminaCost = 15;
    public int soulCost = 15;
    public boolean learned = false;
    public boolean isUnlocked = false;

    public int unlockCost = 1;
    public int baseUpgradeCost = 2;
    public float baseDmgMulti = 1.0f;
    public float dmgGrowthPerRank = 0.065f;

    public int basePierce = 1;
    public int pierceStepRanks = 3;
    public int maxBonusPierce = 3;

    public float syncedDmgMulti = 1.0f;
    public int syncedDmgPercent = 100;
    public int syncedPierce = 1;
    public int syncedStaminaCost = 15;
    public int syncedSoulCost = 15;
    public int syncedCooldownTicks = 180;

    public BufferedImage icon;
    public Color themeColor = new Color(180, 180, 255);
    public Playertest p;

    public ActiveSkill(Playertest p) {
        this.p = p;
    }

    public abstract void activate(Playertest p);

    protected abstract State getTargetState(Playertest p);

    public void update() {
        if (cooldownTimer > 0) cooldownTimer--;
    }

    public boolean conditionChecker(Playertest p) {
        if (p == null || !isUnlocked || cooldownTimer > 0) return false;
        if (this.id != 5 && (p.smng == null || !p.smng.isSoulReleaseUnlocked())) return false;
        State target = getTargetState(p);
        if (target != null && p.currentstate == target) return false;
        return p.stats.stamina >= syncedStaminaCost
        && p.stats.soulEnergy >= syncedSoulCost;
    }

    public int getRequiredSkillPoints() {
        if (!isUnlocked) return unlockCost;
        if (rank >= maxRank) return 0;
        return baseUpgradeCost + (int) Math.floor(1.2 * Math.pow(rank, 1.45));
    }

    public float getCurrentDmgMulti() {
        int bonusRanks = Math.max(0, rank - 1);
        return baseDmgMulti * (1.0f + bonusRanks * dmgGrowthPerRank);
    }

    public int getCurrentPierce() {
        if (pierceStepRanks <= 0) return basePierce;
        int bonusPierce = Math.min(maxBonusPierce, Math.max(0, rank - 1) / pierceStepRanks);
        return basePierce + bonusPierce;
    }

    public int getCurrentStaminaCost() {
        int reduction = Math.max(0, rank - 1) / 3;
        int minFloor = Math.max(5, (int) Math.ceil(staminaCost * 0.75));
        return Math.max(minFloor, staminaCost - reduction);
    }

    public int getCurrentSoulCost() {
        int reduction = (rank >= 9) ? 4 : (rank >= 5 ? 2 : 0);
        return Math.max(5, soulCost - reduction);
    }

    public int getEffectiveCooldown(Playertest p) {
        double rankReduction = Math.min(0.18, Math.max(0, rank - 1) * 0.02);
        double gearReduction = (p != null && p.stats != null) ? p.stats.skillRecovery : 0.0;
        double totalReduction = Math.min(0.55, rankReduction + gearReduction);
        return Math.max(30, (int) Math.round(baseCooldown * (1.0 - totalReduction)));
    }

    public void syncSkillToState(Playertest p) {
        this.syncedDmgMulti = getCurrentDmgMulti();
        this.syncedDmgPercent = Math.round(this.syncedDmgMulti * 100f);
        this.syncedPierce = getCurrentPierce();
        this.syncedStaminaCost = getCurrentStaminaCost();
        this.syncedSoulCost = getCurrentSoulCost();
        this.syncedCooldownTicks = getEffectiveCooldown(p);

        if (p == null) return;
        State targetState = getTargetState(p);
        if (targetState != null) {
            targetState.staminaConsume = this.syncedStaminaCost;
            targetState.dmgmulti = 1.0f;
        }
    }

    protected void triggerStateAndConsumeResources(Playertest p) {
        if (!conditionChecker(p)) return;
        State target = getTargetState(p);
        if (target == null) return;

        syncSkillToState(p);
        p.stats.soulEnergy = Math.max(0, p.stats.soulEnergy - this.syncedSoulCost);
        p.changeState(target);
        this.cooldownTimer = this.syncedCooldownTicks;
    }
}
