package Skill;

import java.awt.Color;
import entities.Entity;
import entities.Playertest;

public class PhantomStepKeystone extends KeyStone {

    public PhantomStepKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Phantom Step",
            "When taking damage below 60% HP, activate for 3s: Instantly restore 30 Stamina, +40% Mobility, and +35% Block Rate. (Cooldown: 18s)",
            parentIds, drawX, drawY,
            180,  // 3s duration
            1080  // 18s cooldown
        );
        this.themeColor = new Color(180, 100, 255);
    }

    @Override
    protected void onActivate() {
        p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + 30);
        p.gp.playSound(entities.SoundURL.KEYSTONE_PHANTOM_STEP);
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.mobility = Math.min(2.00, p.stats.mobility + 0.40);
        p.stats.blockRate = Math.min(0.75, p.stats.blockRate + 0.35);
    }

    @Override
    public void damageTriggerChecker(Entity attacker, int incomingDmg) {
        if (canTrigger() && p.stats.basemaxhp > 0) {
            if ((double) (p.stats.hp - incomingDmg) / p.stats.basemaxhp <= 0.60) {
                trigger();
            }
        }
    }
}