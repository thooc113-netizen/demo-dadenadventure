package entities;

import java.awt.Color;
import java.util.ArrayList;
import GameStates.PlayState;
import entities.Particle.particletype;
import entities.Soul.State;
import main.gamepanel;

public class SoulAtk {
    public Soul soul;
    public Playertest player;
    public int tickphase = 120;
    public gamepanel gp;

    private final ArrayList<Particle> activeBarrageParticles = new ArrayList<>();

    public SoulAtk(Soul s, Playertest p) {
        this.soul = s;
        this.player = p;
        this.gp = p.gp;
    }

    public void LightBarretUpdate() {
        if (!(gp.smg.currentstate instanceof PlayState ps)) return;

        if (!player.SoulReleased || player.stats.soulEnergy <= 0) {
            resetState();
            return;
        }

        if (tickphase == 120) {
            gp.playSound(SoundURL.LIGHTBARRET_CHARGE);
            gp.triggerCameraShake(8, 4, true, false);
            soul.pulseRadius = soul.maxPulseRadius * 0.6;
        }

        tickphase--;
        if (tickphase <= 0) {
            resetState();
            return;
        }

        Entity target = findClosestEnemy(ps, 500);
        if(target == null){
            soul.state = State.NORMAL;
        }

        double targetX = player.centerX + (player.facingleft ? -25 : 25);
        double targetY = player.centerY - 180;
        double currentSpring = 0.25;

        soul.vx = (soul.vx + (targetX - soul.x) * currentSpring) * soul.damping;
        soul.vy = (soul.vy + (targetY - soul.y) * currentSpring) * soul.damping;
        soul.x += soul.vx;
        soul.y += soul.vy;

        for (int i = soul.trailLength - 1; i > 0; i--) {
            soul.trailX[i] = soul.trailX[i - 1];
            soul.trailY[i] = soul.trailY[i - 1];
        }
        soul.trailX[0] = soul.x;
        soul.trailY[0] = soul.y;

        if (soul.pulseRadius > 0.5) soul.pulseRadius *= soul.pulseDecay;
        else soul.pulseRadius = 0.0;
        soul.lightradius = Math.max(1, soul.getCurrentRawLightRadius() / Map.Map.LIGHT_SCALE);

        if (tickphase <= 100 && tickphase % 100 == 0) {
            gp.triggerCameraShake(6, 5, true, true);
            fireBarrageVolley(ps, target);
        }
    }

    private void fireBarrageVolley(PlayState ps, Entity target) {
        int matrixStartX = player.centerX - 200;
        int matrixStartY = player.centerY - 400;

        LightMatrix matrix = new LightMatrix(matrixStartX, matrixStartY, player.facingleft, "/VFX/LightMatrix/ThisIsMain.csv");

        for (int i = 0; i < 50; i++) {
            for (int j = 0; j <50 ; j++) {
                if (matrix.lightmatrix[i][j].lit == 1) {
                    double initVx = (Math.random() - 0.5) * 24.0;
                    double initVy = (Math.random() - 0.5) * 24.0;

                    Particle p = new Particle(soul.x, soul.y, initVx, initVy, 600, Color.WHITE, gp);
                    p.gravity = false;
                    p.collision = false;
                    p.lit = true;
                    p.exception = true;
                    p.lightradius = 3;
                    p.particlesize = 3;
                    p.drawOval = true;
                    p.type = Particle.particletype.SPARK;

                    p.targetX = matrix.lightmatrix[i][j].x;
                    p.targetY = matrix.lightmatrix[i][j].y;
                    p.enemy = target;

                    p.burstPhaseTicks = 200 - j * 2 + (int) (Math.random() * 6);
                    p.vortexTangentFactor = ((i + j) % 2 == 0 ? 1 : -1) * 0.55;
                    p.trailLength = 8;

                    ps.particlelist.add(p);
                }
            }
        }
    }

    private Entity findClosestEnemy(PlayState ps, double maxRange) {
        Entity closest = null;
        double minDistSq = maxRange * maxRange;

        for (Entity enemy : ps.enemyList) {
            if (!enemy.active || enemy.currentstate == enemy.deadstate || enemy instanceof DropItem) {
                continue;
            }
            double dx = enemy.centerX - soul.x;
            double dy = enemy.centerY - soul.y;
            double distSq = dx * dx + dy * dy;
            if (distSq < minDistSq) {
                minDistSq = distSq;
                closest = enemy;
            }
        }
        return closest;
    }

    private void resetState() {
        soul.state = State.NORMAL;
        tickphase = 120;
        activeBarrageParticles.clear();
    }
}
