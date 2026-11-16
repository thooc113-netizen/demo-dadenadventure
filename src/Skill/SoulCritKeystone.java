package Skill;

import java.awt.Color;
import entities.Entity;
import entities.Playertest;

public class SoulCritKeystone extends KeyStone {

    public SoulCritKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Soul Overdrive",
            "On Critical Hit, trigger Soul Surge for 4s: +25% Crit Rate, +50% Crit Severity, +20% Armor Pen, and hits restore 3 Soul Energy. (Cooldown: 15s)",
            parentIds, drawX, drawY,
            240, // 4s duration
            900  // 15s cooldown
        );
        this.themeColor = Color.CYAN;
    }

    @Override
    protected void onActivate() {
        p.gp.playSound(entities.SoundURL.KEYSTONE_SOUL_CRIT);
        p.generateSparkPartical(20, p.centerX, p.centerY, p.facingleft, 30, false, Color.CYAN);
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.critRate = Math.min(1.00, p.stats.critRate + 0.25);
        p.stats.critSeverity += 0.50;
        p.stats.armorPenPercent = Math.min(0.70, p.stats.armorPenPercent + 0.20);
    }

    @Override
    public void onHitEnemy(Entity target, int damageDealt, boolean isCrit) {
        if (isCrit && canTrigger()) {
            trigger();
        }
        if (this.active) {
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + 3.0);
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + 4);
        }
    }
}