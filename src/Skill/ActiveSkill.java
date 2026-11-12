package Skill;

import java.awt.Color;
import java.awt.image.BufferedImage;
import entities.Playertest;

public abstract class ActiveSkill {
    public int id;
    public String name;
    public String description = "";
    public int rank = 1;
    public int maxRank = 10;

    public int baseCooldown;
    public int cooldownTimer = 0;
    public int staminaCost;
    public int soulCost;
    public boolean isUnlocked = false;

    // Thuộc tính bổ sung cho nâng cấp & hiển thị UI
    public int unlockCost = 1;
    public int baseUpgradeCost = 2;
    public float baseDmgMulti = 1.0f;
    public BufferedImage icon;
    public Color themeColor = new Color(180, 180, 255);
    public Playertest p;
    
    public ActiveSkill(Playertest p){
        this.p = p;
    }

    public abstract void activate(Playertest p);

    public void update() {
        if (cooldownTimer > 0) cooldownTimer--;
    }

    public boolean conditionChecker(Playertest p) {
        return isUnlocked
                && cooldownTimer <= 0
                && p.stats.stamina >= getCurrentStaminaCost()
                && p.stats.soulEnergy >= soulCost;
    }

    public int getRequiredSkillPoints() {
        if (!isUnlocked) return unlockCost;
        if (rank >= maxRank) return 0;
        return baseUpgradeCost + (int) Math.floor(1.5 * Math.pow(rank, 1.65));
    }

    public float getCurrentDmgMulti() {
        return baseDmgMulti * (1.0f + (rank - 1) * 0.12f);
    }

    public int getCurrentStaminaCost() {
        return Math.max(5, staminaCost - ((rank - 1) / 3));
    }

    public int getEffectiveCooldown(Playertest p) {
        double rankReduction = Math.min(0.30, (rank - 1) * 0.03);
        double totalReduction = Math.min(0.65, rankReduction + (p != null ? p.stats.skillRecovery : 0.0));
        return Math.max(15, (int) Math.round(baseCooldown * (1.0 - totalReduction)));
    }

    // Đồng bộ chỉ số kỹ năng vào State tương ứng của nhân vật khi mở khóa/nâng cấp
    public void syncSkillToState(Playertest p) {}
}