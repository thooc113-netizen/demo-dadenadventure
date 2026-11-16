package Skill;

import java.awt.Color;
import GameStates.PlayState;
import entities.DamageText;
import entities.Entity;
import entities.Playertest;

public class ThornsBastionKeystone extends KeyStone {

    public ThornsBastionKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Ironclad Retribution",
            "When taking damage, activate Ironclad Retribution for 4s: +40% Defense, +30% Block Rate,  +25% Block Severity, restores 15% Energy Shield, and reflects 150% Defense + 25% incoming damage back to attackers. (Cooldown: 15s)",
            parentIds, drawX, drawY,
            240,  // 4s duration
            900   // 15s cooldown
        );
        this.themeColor = new Color(245, 75, 185);
    }

    @Override
    protected void onActivate() {
        int shieldHeal = Math.max(5, (int) Math.round(p.stats.maxenergyshield * 0.15));
        p.stats.energyshield = Math.min(p.stats.maxenergyshield, p.stats.energyshield + shieldHeal);
        p.gp.playSound(entities.SoundURL.KEYSTONE_THORNS);
        p.generateSparkPartical(24, p.centerX, p.centerY, p.facingleft, 30, false, new Color(255, 200, 90));
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.defense = (int) Math.round(p.stats.defense * 1.40);
        p.stats.blockRate = Math.min(0.75, p.stats.blockRate + 0.30);
        p.stats.blockSeverity = Math.min(0.85, p.stats.blockSeverity + 0.25);
    }

    @Override
    public void damageTriggerChecker(Entity attacker, int incomingDmg) {
        if (canTrigger()) {
            trigger();
        }
        if (this.active && attacker != null && attacker != p && attacker.canReceiveDamage()) {
            int reflectDmg = Math.max(1, (int) Math.round(p.stats.defense * 1.5 + incomingDmg * 0.25));
            attacker.takeDamage(reflectDmg, p, true, false);
            if (p.gp.smg.currentstate instanceof PlayState ps) {
                ps.dmgtext.add(new DamageText(attacker.x, attacker.y - 110, reflectDmg, false, true, p.gp));
            }
        }
    }
}