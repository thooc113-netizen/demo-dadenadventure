package Skill;

import java.awt.Color;
import entities.Entity;
import entities.Playertest;

public class TempestRhythmKeystone extends KeyStone {
    private int comboHits = 0;
    private int comboDecayTicks = 0;

    public TempestRhythmKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Tempest Rhythm",
            "Every 4 consecutive hits on enemies triggers Tempest Rhythm for 4s: Instantly restores 25 Stamina, grants +45% Attack Haste, +30% Mobility, +15% Crit Rate, and each hit restores 3 Stamina. (Cooldown: 12s)",
            parentIds, drawX, drawY,
            240,  // 4s duration
            720   // 12s cooldown
        );
        this.themeColor = new Color(245, 75, 185);
    }

    @Override
    public void updateKeyStone() {
        super.updateKeyStone();
        if (comboDecayTicks > 0) {
            comboDecayTicks--;
            if (comboDecayTicks == 0) {
                comboHits = 0;
            }
        }
    }

    @Override
    protected void onActivate() {
        comboHits = 0;
        p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + 25);
        p.gp.playSound(entities.SoundURL.KEYSTONE_TEMPEST);
        p.generateSparkPartical(22, p.centerX, p.centerY, p.facingleft, 28, false, new Color(255, 235, 110));
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.haste = Math.min(2.50, p.stats.haste + 0.45);
        p.stats.mobility = Math.min(2.00, p.stats.mobility + 0.30);
        p.stats.critRate = Math.min(1.00, p.stats.critRate + 0.15);
    }

    @Override
    public void onHitEnemy(Entity target, int damageDealt, boolean isCrit) {
        comboDecayTicks = 180; // 3 seconds window to keep combo alive
        if (canTrigger()) {
            comboHits++;
            if (comboHits >= 4) {
                trigger();
            }
        }
        if (this.active) {
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + 3);
            if (target != null) {
                target.generateSparkPartical(6, target.centerX, target.centerY, p.facingleft, 16, false, new Color(255, 235, 110));
            }
        }
    }
}