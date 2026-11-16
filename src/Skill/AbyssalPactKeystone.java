package Skill;

import java.awt.Color;
import entities.Entity;
import entities.Playertest;

public class AbyssalPactKeystone extends KeyStone {

    public AbyssalPactKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Abyssal Soul Pact",
            "When Energy Shield breaks or taking damage below 50% HP, enter Abyssal Pact for 5s: Instantly restores 25% Energy Shield & 20 Soul Energy, grants +25% Base Damage, +35% Crit Severity, +40% Control Resist, and leeches 10% damage dealt as both HP and Shield. (Cooldown: 20s)",
            parentIds, drawX, drawY,
            300,  // 5s duration
            1200  // 20s cooldown
        );
        this.themeColor = new Color(245, 75, 185);
    }

    @Override
    protected void onActivate() {
        int shieldRestore = Math.max(10, (int) Math.round(p.stats.maxenergyshield * 0.25));
        p.stats.energyshield = Math.min(p.stats.maxenergyshield, p.stats.energyshield + shieldRestore);
        p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + 20.0);
        p.gp.playSound(entities.SoundURL.KEYSTONE_ABYSSAL_PACT);
        p.generateSparkPartical(26, p.centerX, p.centerY, p.facingleft, 35, false, new Color(170, 50, 255));
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.basedamage = (int) Math.round(p.stats.basedamage * 1.25);
        p.stats.critSeverity += 0.35;
        p.stats.controlResist = Math.min(0.75, p.stats.controlResist + 0.40);
    }

    @Override
    public void damageTriggerChecker(Entity attacker, int incomingDmg) {
        if (canTrigger() && p.stats.basemaxhp > 0) {
            boolean shieldBroken = (p.stats.energyshield <= incomingDmg);
            boolean lowHp = ((double) (p.stats.hp - Math.max(0, incomingDmg - p.stats.energyshield)) / p.stats.basemaxhp) <= 0.50;
            if (shieldBroken || lowHp) {
                trigger();
            }
        }
    }

    @Override
    public void onHitEnemy(Entity target, int damageDealt, boolean isCrit) {
        if (this.active && damageDealt > 0) {
            int leech = Math.max(1, (int) Math.round(damageDealt * 0.10));
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + leech);
            p.stats.energyshield = Math.min(p.stats.maxenergyshield, p.stats.energyshield + leech);
            if (target != null) {
                target.generateSparkPartical(7, target.centerX, target.centerY, p.facingleft, 20, false, new Color(170, 50, 255));
            }
        }
    }
}