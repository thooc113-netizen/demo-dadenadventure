package Skill;

import java.awt.Color;

import GameStates.PlayState;
import entities.BloodParticle;
import entities.Entity;
import entities.Particle.particletype;
import entities.Playertest;
import entities.VFXDraw;

public class BloodFrenzyKeystone extends KeyStone {
    public BloodFrenzyKeystone(Playertest p, int id, int[] parentIds, int drawX, int drawY) {
        super(
        p, id,
        "Blood Frenzy",
        "Below 40% HP,for 5s: +25% Base Damage, +35% Haste, leech 8% HP. (Cooldown: 25s)",
        parentIds, drawX, drawY,
        300,
        200
        );
        this.themeColor = new Color(255, 50, 60);
    }

    @Override
    protected boolean checkTriggerCondition() {
        if (p.stats.basemaxhp <= 0 || p.stats.hp <= 0) return false;
        return ((double) p.stats.hp / p.stats.basemaxhp) <= 0.40;
    }

    @Override
    protected void onActivate() {
        p.gp.playSound(entities.SoundURL.KEYSTONE_BLOOD_FRENZY);
        VFXDraw trigger = new VFXDraw(0, 0, p.centerX, p.centerY, imageloader.loadBloodFrenzy(), p, p.gp);
        trigger.followentity = true;
        trigger.vfxscale = 0.5;
        ((PlayState)p.gp.smg.currentstate).vfxlist.add(trigger);
        p.generateSparkPartical(25, p.centerX, p.centerY, p.facingleft, 35, false, Color.RED);
    }

    @Override
    protected void applyActiveBoost() {
        p.stats.basedamage = (int) Math.round(p.stats.basedamage * 1.25);
        p.stats.haste = Math.min(entities.EntityStats.MAX_HASTE, p.stats.haste + 0.35);
    }

    @Override
    public void onHitEnemy(Entity target, int damageDealt, boolean isCrit) {
        if (this.active && damageDealt > 0) {
            int heal = Math.max(1, (int) Math.round(damageDealt * 0.08));
            int ammount = 3+(int)(Math.random());
            for(int i = 0  ;  i < ammount ;  i++){
                double angle = (Math.PI * 2 * i / ammount) + (Math.random() - 0.5) * 0.4;
                double burstSpeed = 1 + Math.random() * 13.5;
                double vx = Math.cos(angle) * burstSpeed;
                double vy = Math.sin(angle) * burstSpeed;
                BloodParticle p = new BloodParticle(target.centerX , target.centerY , vx , vy , 300 , Color.RED , target.gp , heal );
                p.gravity = false;
                p.collision = true;
                p.lit = true;
                p.lightradius = 4 + (int) (Math.random() * 4);
                p.particlesize = 6;
                p.trailLength = 10;
                p.type = particletype.SPARK;
                p.enemy = ((PlayState)target.gp.smg.currentstate).player;
                p.burstPhaseTicks = 40 + (int) (Math.random() * 8);
                p.homingStrength = 0.85 + Math.random() * 0.35;
                p.vortexTangentFactor = (i % 2 == 0 ? 1 : -1) * (0.05 + Math.random() * 0.15);

                ((PlayState)target.gp.smg.currentstate).particlelist.add(p);
            }
        }
    }
}
