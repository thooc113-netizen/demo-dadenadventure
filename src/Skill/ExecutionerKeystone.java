package Skill;

import java.awt.Color;
import GameStates.PlayState;
import entities.DamageText;
import entities.Entity;
import entities.Playertest;

public class ExecutionerKeystone extends KeyStone {

    public ExecutionerKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Crimson Executioner",
            "Hitting an enemy below 40% HP (or landing a Critical Hit below 60% HP) triggers Executioner for 5s: +30% Base Damage, +35% Armor Pen, +45% Crit Severity, and attacks deal +15% bonus execute damage while restoring 5 HP. (Cooldown: 16s)",
            parentIds, drawX, drawY,
            300,  // 5s duration
            960   // 16s cooldown
        );
        this.themeColor = new Color(245, 75, 185);
    }

    @Override
    protected void onActivate() {
        p.gp.playSound(entities.SoundURL.KEYSTONE_EXECUTIONER);
        p.generateSparkPartical(24, p.centerX, p.centerY, p.facingleft, 32, false, new Color(255, 60, 90));
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.basedamage = (int) Math.round(p.stats.basedamage * 1.30);
        p.stats.armorPenPercent = Math.min(0.70, p.stats.armorPenPercent + 0.35);
        p.stats.critSeverity += 0.45;
    }

    @Override
    public void onHitEnemy(Entity target, int damageDealt, boolean isCrit) {
        if (target == null || !target.isAlive() || !target.canReceiveDamage() || target.stats == null || target.stats.basemaxhp <= 0) return;

        double enemyHpRatio = (double) target.stats.hp / target.stats.basemaxhp;
        if (canTrigger() && (enemyHpRatio <= 0.40 || (isCrit && enemyHpRatio <= 0.60))) {
            trigger();
        }

        if (this.active && damageDealt > 0) {
            int executeDmg = Math.max(1, (int) Math.round(damageDealt * 0.15));
            target.takeDamage(executeDmg, p, false, false);
            if (p.gp.smg.currentstate instanceof PlayState ps) {
                ps.dmgtext.add(new DamageText(target.x, target.y - 125, executeDmg, true, false, p.gp));
            }
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + 5);
            target.generateSparkPartical(10, target.centerX, target.centerY, p.facingleft, 22, true, new Color(255, 50, 80));
        }
    }
}