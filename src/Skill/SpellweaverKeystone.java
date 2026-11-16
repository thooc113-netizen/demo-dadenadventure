package Skill;

import java.awt.Color;
import entities.Entity;
import entities.Playertest;

public class SpellweaverKeystone extends KeyStone {

    public SpellweaverKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Arcane Spellweaver",
            "Casting an Active Skill or hitting enemies above 70% Soul Energy triggers Spellweaver for 4.5s: Instantly refunds 20 Stamina & 12 Soul Energy, grants +35% Skill Recovery, +25% Haste, +20% Base Damage, and hits restore 2.5 Soul Energy. (Cooldown: 14s)",
            parentIds, drawX, drawY,
            270,  // 4.5s duration
            840   // 14s cooldown
        );
        this.themeColor = new Color(245, 75, 185);
    }

    @Override
    protected boolean checkTriggerCondition() {
        if (p == null || p.currentstate == null) return false;
        return p.currentstate == p.necroblaster
            || p.currentstate == p.lightblaster
            || p.currentstate == p.darkblist
            || p.currentstate == p.soulrelease;
    }

    @Override
    protected void onActivate() {
        p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + 20);
        p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + 12.0);
        p.gp.playSound(entities.SoundURL.KEYSTONE_SPELLWEAVER);
        p.generateSparkPartical(22, p.centerX, p.centerY, p.facingleft, 30, false, new Color(195, 110, 255));
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.skillRecovery = Math.min(0.60, p.stats.skillRecovery + 0.35);
        p.stats.haste = Math.min(2.50, p.stats.haste + 0.25);
        p.stats.basedamage = (int) Math.round(p.stats.basedamage * 1.20);
    }

    @Override
    public void onHitEnemy(Entity target, int damageDealt, boolean isCrit) {
        if (canTrigger() && p.stats.maxsoulEnergy > 0) {
            if (p.stats.soulEnergy / p.stats.maxsoulEnergy >= 0.70) {
                trigger();
            }
        }
        if (this.active) {
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + 2.5);
            if (target != null) {
                target.generateSparkPartical(6, target.centerX, target.centerY, p.facingleft, 18, false, new Color(195, 110, 255));
            }
        }
    }
}