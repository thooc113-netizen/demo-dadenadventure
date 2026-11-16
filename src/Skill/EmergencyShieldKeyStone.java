package Skill;

import java.awt.Color;

import GameStates.PlayState;
import entities.Entity;
import entities.Playertest;
import entities.VFXDraw;

public class EmergencyShieldKeyStone extends KeyStone {

    public EmergencyShieldKeyStone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
            p, id,
            "Emergency Aegis",
            "Below 20% HP, trigger Barrier for 3s reduces damage by 90% restores 35% Shield. (Cooldown: 30s)",
            parentIds, drawX, drawY,
            180,  // 3s duration (3 * 60 FPS)
            180  // 30s cooldown (30 * 60 FPS)
        );
        this.themeColor = new Color(60, 160, 255);
    }

    @Override
    protected boolean checkTriggerCondition() {
        if (p.stats.basemaxhp <= 0 || p.stats.hp <= 0) return false;
        double hpRatio = (double) p.stats.hp / p.stats.basemaxhp;
        return hpRatio <= 0.20;
    }

    @Override
    protected void onActivate() {
        int bonusShield = (int) Math.round(p.stats.maxenergyshield * 0.35);
        p.stats.energyshield = Math.min(p.stats.maxenergyshield, p.stats.energyshield + bonusShield);
        p.gp.playSound(entities.SoundURL.KEYSTONE_EMERG_SHIELD);
        VFXDraw trigger = new VFXDraw( +130-108+22 , -80-19 , p.centerX , p.centerY , imageloader.loadShieldTrigger() , p  , p.gp );
        trigger.followentity = true;
        trigger.vfxscale = 1.5;
         ((PlayState)p.gp.smg.currentstate).forevfx.add(trigger);
        p.generateSparkPartical(25, p.centerX, p.centerY, p.facingleft, 35, false, Color.CYAN);
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.defmod *= 0.10;
        p.stats.controlResist = Math.min(0.75, p.stats.controlResist + 0.50);
    }

    @Override
    public void damageTriggerChecker(Entity attacker, int incomingDmg) {
        if (canTrigger() && p.stats.basemaxhp > 0) {
            int predictedHp = p.stats.hp + p.stats.energyshield - incomingDmg;
            if ((double) predictedHp / p.stats.basemaxhp <= 0.20 || (double) p.stats.hp / p.stats.basemaxhp <= 0.20) {
                trigger();
            }
        }
    }
}