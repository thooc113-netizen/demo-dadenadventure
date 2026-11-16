package entities;


import java.awt.Color;

import GameStates.PlayState;
import main.gamepanel;

public class BloodParticle extends Particle {
    public int regenammount;
    private static final Color[] BLOOD_LUT = {
        new Color(25, 0, 5),     // Máu khô đen thẫm (cuối đời)
        new Color(80, 5, 15),    // Đỏ rượu tối
        new Color(150, 10, 25),  // Đỏ máu đặc
        new Color(220, 25, 40),  // Đỏ tươi
        new Color(255, 110, 120) // Lõi huyết quang rực sáng (mới sinh)
};

    public BloodParticle(double x, double y, double vx, double vy, int life, Color color, gamepanel gp , int regenammount) {
        super(x, y, vx, vy, life, color, gp);
        this.color = Color.RED;
        this.regenammount = regenammount;
    }

    @Override
    public void update() {
      updateSoulFragmentHoming(this.enemy);
    }

    public void updateSoulFragmentHoming(Entity e) {
        if (e == null || !e.isAlive()) { life = 0; return; }
        age++;

        if (age <= burstPhaseTicks) {
            x += vx;
            y += vy;
            vx *= 0.92;
            vy *= 0.92;
        } else {
            if (age == burstPhaseTicks + 1)
                gp.playSound(28);
            double randomTargetX = e.collisionbox.x + (Math.random() * e.collisionbox.width);

            double randomTargetY = e.collisionbox.y + (Math.random() * e.collisionbox.height);

            double dx = randomTargetX - this.x;
            double dy = randomTargetY - this.y;
            double dist = Math.hypot(dx, dy);

            double nx = dx / dist;
            double ny = dy / dist;

            double swirl = vortexTangentFactor * Math.min(1.0, dist / 130.0);
            double accel = homingStrength * (1.0 + (age - burstPhaseTicks) * 0.04);

            vx = (vx + nx * accel) * 0.88;
            vy = (vy + ny * accel) * 0.88;

            x += vx;
            y += vy;
        }
        for (int i = trailLength - 1; i > 0; i--) {
            trailX[i] = trailX[i - 1];
            trailY[i] = trailY[i - 1];
        }
        trailX[0] = this.x;
        trailY[0] = this.y;
        updateCollision();
        if (age > burstPhaseTicks && e.collisionbox != null && e.collisionbox.contains(this.x, this.y)) {
            onHitEnemy(e);
            return;
        }
        life--;
    }
    @Override
    public void onHitEnemy(Entity e) {
        this.life = 0;

        if (e != null && e.isAlive() && gp.smg.currentstate instanceof PlayState ps) {
            e.stats.hp = Math.min(e.stats.basemaxhp , e.stats.hp + regenammount);
            for (int i = 0; i < 1; i++) {
                double angle = Math.random() * Math.PI * 2;
                double speed = 2.0 + Math.random() * 4.0;
                Particle burst = new Particle(this.x, this.y,
                        Math.cos(angle) * speed, Math.sin(angle) * speed,
                        12 + (int) (Math.random() * 10), this.color, gp);
                burst.gravity = false;
                burst.type = particletype.SPARK;
                burst.particlesize = 3;
                ps.particlelist.add(burst);
            }
        }
    }
    public void updateThermalColor() {
        double ratio = Math.max(0.0, Math.min(1.0, (double) life / maxLife));

            int idx = (int) (ratio * (BLOOD_LUT.length - 1));
            this.color = BLOOD_LUT[idx];
            this.lit = (idx > 2);
        
    }

}