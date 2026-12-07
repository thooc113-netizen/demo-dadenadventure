package entities;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import GameStates.PlayState;
import entities.Soul.State;
import main.gamepanel;
import tiles.TileManager;

public class Particle {
    public double x;
    public double y;
    public double vx, vy;
    public int life;
    public int maxLife;
    public Color color;
    public gamepanel gp;
    public boolean lit;
    public int lightradius;
    public boolean gravity = true;
    public boolean collision;
    public int particlesize = 6;
    public Entity enemy;
    public double targetX, targetY;
    private static final BasicStroke[] SPARK_STROKES = new BasicStroke[16];
    static {
        for (int i = 0; i < SPARK_STROKES.length; i++) {
            SPARK_STROKES[i] = new BasicStroke(Math.max(1.0f, i * 0.5f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        }
    }

    public int trailLength = 4;
    public double[] trailX;
    public double[] trailY;

    public Soul targetSoul = null;
    public int burstPhaseTicks = 128 + (int) (Math.random() * 8);
    public int collapsePhaseTicks = 104;
    public double homingStrength = 0.9;
    public double vortexTangentFactor = 0;
    public double soulValue = 0.5;
    public int age = 0;
    public int absorbRadius;
    public boolean fiction;
    public boolean collapse;
    public boolean exception;
    public boolean raindrop;
    public boolean drawOval;
    private static int lightImpactSfxCooldown = 0;
    private static int lightLaunchSfxCooldown = 0;

    public enum particletype {
        BLOCK, SPARK, OVAL
    }

    public particletype type;

    public Particle(double x, double y, double vx, double vy, int life, Color color, gamepanel gp) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.gp = gp;
        this.type = particletype.BLOCK;
        this.trailX = new double[40];
        this.trailY = new double[40];
        for (int i = 0; i < this.trailX.length; i++) {
            trailX[i] = x;
            trailY[i] = y;
        }
    }

    public enum ThermalType {
        NONE,
        FIRE_SPARK,
        DARK_NECRO,
        FIREFLY
    }

    public ThermalType thermalType = ThermalType.NONE;
    private double wavePhase = Math.random() * Math.PI * 2;

    private static final Color[] FIRE_LUT = {
        new Color(60, 65, 75),
        new Color(95, 100, 110),
        new Color(130, 130, 135),
        new Color(165, 125, 110),
        new Color(190, 65, 30),
        new Color(220, 45, 15),
        new Color(245, 95, 10),
        new Color(255, 155, 20),
        new Color(255, 215, 40),
        new Color(255, 245, 120),
        new Color(255, 255, 240)
    };

    private static final Color[] NECRO_LUT = {
        new Color(20, 5, 35),
        new Color(55, 0, 95),
        new Color(105, 20, 170),
        new Color(150, 45, 235),
        new Color(195, 100, 255),
        new Color(245, 220, 255)
    };

    public void update() {
        this.absorbRadius = 30;
        if (targetSoul != null) {
            updateSoulFragmentHoming();
            return;
        }
        if (enemy != null) {
            updateSoulFragmentHoming(enemy);
            return;
        }

        if (collapse) {
            updateSoulCollapse();
            return;
        }
        if (lit && !exception)
        updatelightParticleAbsorb();

        if (gravity) {
            vy += 0.5;
        }
        if (fiction) {
            vx *= 0.89;
            vy *= 0.89;
        }
        if (!raindrop) {
            vx += 0.12 * Math.cos(life * 0.12 + wavePhase) * 0.6;
            vx *= 0.99;
            vy *= 0.99;
        }
        updateThermalColor();

        if (raindrop) {
            updateRainDrop();
        } else {
            updateCollision();
        }

        for (int i = trailLength - 1; i > 0; i--) {
            trailX[i] = trailX[i - 1];
            trailY[i] = trailY[i - 1];
        }
        trailX[0] = this.x;
        trailY[0] = this.y;

        life--;
    }

    public void updatelightParticleAbsorb() {
        if (gp.smg.currentstate instanceof PlayState) {
            Soul soul = ((PlayState) gp.smg.currentstate).player.soul;
            this.absorbRadius = soul.absorbRadius;
            double disx = this.x - soul.x;
            double disy = this.y - soul.y;

            if (Math.hypot(disx, disy) < absorbRadius) {
                this.targetSoul = soul;
                this.life = 10000;
                this.particlesize = 2;
            }
        }
    }

    private void updateSoulCollapse() {
        age++;
        if (age <= collapsePhaseTicks) {
            vx *= 0.94;
            vy *= 0.94;
            updateCollision();
        } else {
            vy += 0.5;
            updateCollision();
        }
        for (int i = trailLength - 1; i > 0; i--) {
            trailX[i] = trailX[i - 1];
            trailY[i] = trailY[i - 1];
        }
        trailX[0] = this.x;
        trailY[0] = this.y;

        life--;
    }

    private void updateSoulFragmentHoming() {
        age++;

        if (age <= burstPhaseTicks) {
            x += vx;
            y += vy;
            vx *= 0.88;
            vy *= 0.88;
        } else {
            double dx = targetSoul.x - this.x;
            double dy = targetSoul.y - this.y;
            double dist = Math.hypot(dx, dy);

            if (dist <= 16.0 || age > 240) {
                targetSoul.onAbsorbFragment(this.soulValue);
                this.life = 0;
                return;
            }

            double nx = dx / dist;
            double ny = dy / dist;
            double tx = -ny;
            double ty = nx;

            double swirl = vortexTangentFactor * Math.min(1.0, dist / 130.0);
            double accel = homingStrength * (1.0 + (age - burstPhaseTicks) * 0.04);

            vx = (vx + nx * accel + tx * swirl * 2.2) * 0.88;
            vy = (vy + ny * accel + ty * swirl * 2.2) * 0.88;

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
        life--;
    }

    private void updateSoulFragmentHoming(Entity e) {
        age++;

        if (age <= burstPhaseTicks) {
            double dx = this.targetX - this.x;
            double dy = this.targetY - this.y;
            double springStrength = 0.06;
            double damping = 0.6;

            vx = (vx + dx * springStrength) * damping;
            vy = (vy + dy * springStrength) * damping;
        } else {
            if (age == burstPhaseTicks + 1) {
                if (lightLaunchSfxCooldown <= 0) {
                    gp.playSound(SoundURL.LIGHT_SHOOT);
                    lightLaunchSfxCooldown = 3;
                } else {
                    lightLaunchSfxCooldown--;
                }
            }
            double randomTargetX = e.collisionbox.x + (Math.random() * e.collisionbox.width);
            double randomTargetY = e.collisionbox.y + (Math.random() * e.collisionbox.height);

            double dx = randomTargetX - this.x;
            double dy = randomTargetY - this.y;
            double dist = Math.hypot(dx, dy);

            double nx = dx / dist;
            double ny = dy / dist;
            double tx = -ny;
            double ty = nx;

            double swirl = vortexTangentFactor * Math.min(1.0, dist / 130.0);
            double accel = homingStrength * (1.0 + (age - burstPhaseTicks) * 0.04);

            vx = (vx + nx * accel + tx * swirl * 2.5) * 0.88;
            vy = (vy + ny * accel + ty * swirl * 2.5) * 0.88;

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

    public void updateRainDrop() {
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(vx), Math.abs(vy)) / 4.0));
        double stepVx = vx / steps;
        double stepVy = vy / steps;
        int ts = getTileSize();

        for (int s = 0; s < steps; s++) {
            double nextX = x + stepVx;
            if (isSolidTile(nextX, y)) {
                x = (stepVx > 0) ? ((int) (nextX / ts)) * ts - 1 : ((int) (nextX / ts) + 1) * ts;
                spawnRainSplash(true, vx);
                life = 0;
                return;
            }
            x = nextX;

            double nextY = y + stepVy;
            if (isSolidTile(x, nextY)) {
                y = (stepVy > 0) ? ((int) (nextY / ts)) * ts - 1 : ((int) (nextY / ts) + 1) * ts;
                spawnRainSplash(false, vx);
                life = 0;
                return;
            }
            y = nextY;
        }
    }

    public void spawnRainSplash(boolean hitWall, double currentVx) {
        this.life = 0;
        if (!hitWall && gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps && ps.currentmap != null) {
            ps.currentmap.spawnRainSplashVFX((int) this.x, (int) this.y);
        }
    }

    public void updateCollision() {
        if (!collision) {
            x += vx;
            y += vy;
            return;
        }

        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(vx), Math.abs(vy)) / 6.0));
        double stepVx = vx / steps;
        double stepVy = vy / steps;
        int ts = getTileSize();

        for (int s = 0; s < steps; s++) {
            double nextX = x + stepVx;
            if (isSolidTile(nextX, y)) {
                x = (stepVx > 0) ? ((int) (nextX / ts)) * ts - 1 : ((int) (nextX / ts) + 1) * ts;
                vx = -vx * 0.6;
                stepVx = vx / steps;
            } else {
                x = nextX;
            }

            double nextY = y + stepVy;
            if (isSolidTile(x, nextY)) {
                if (stepVy > 0) {
                    y = ((int) (nextY / ts)) * ts - 1;
                    vy = -vy * 0.45;
                    vx *= 0.75;
                    if (Math.abs(vy) < 1.2) {
                        vy = 0;
                    }
                } else {
                    y = ((int) (nextY / ts) + 1) * ts;
                    vy = -vy * 0.5;
                }
                stepVx = vx / steps;
                stepVy = vy / steps;
            } else {
                y = nextY;
            }
        }
    }

    private int getTileSize() {
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps && ps.tmg != null) {
            return ps.tmg.tilesize;
        }
        return 64;
    }

    public void updateThermalColor() {
        double ratio = Math.max(0.0, Math.min(1.0, (double) life / maxLife));

        if (thermalType == ThermalType.FIRE_SPARK) {
            int idx = (int) (ratio * (FIRE_LUT.length - 1));
            this.color = FIRE_LUT[idx];
            this.lit = (idx > 2);
        } else if (thermalType == ThermalType.DARK_NECRO) {
            int idx = (int) (ratio * (NECRO_LUT.length - 1));
            this.color = NECRO_LUT[idx];
            this.lit = (idx > 0);
        }
    }

    private boolean isSolidTile(double checkX, double checkY) {
        if (checkX < 0 || checkY < 0 || gp == null || gp.smg == null) {
            return false;
        }
        if (!(gp.smg.currentstate instanceof PlayState ps)) {
            return false;
        }

        TileManager tm = ps.tmg;
        if (tm == null || tm.mapLayers == null || tm.tile == null) {
            return false;
        }

        int ts = tm.tilesize;
        int col = (int) (checkX / ts);
        int row = (int) (checkY / ts);

        if (row < 0 || row >= tm.maxWorldRow || col < 0 || col >= tm.maxWorldCol) {
            return false;
        }

        int tileId = tm.mapLayers[2][row][col];
        return tileId >= 0 && tileId < tm.tile.length && tm.tile[tileId] != null && tm.tile[tileId].collision;
    }

    public void draw(Graphics g) {
        if (life <= 0)
        return;
        double ratio = Math.max(0.0, Math.min(1.0, (double) life / maxLife));
        g.setColor(color);
        int size;
        if (this.thermalType == ThermalType.FIRE_SPARK) {
            size = this.particlesize;
        } else if (this.targetSoul != null) {
            size = this.particlesize;
        } else {
            size = Math.max(1, (int) (particlesize * ratio));
        }

        if (this.type == particletype.BLOCK)
        g.fillRect((int) x - gp.cameraX, (int) y - gp.cameraY, size, size);
        else if (this.type == particletype.OVAL) {
            g.fillOval((int) x - gp.cameraX, (int) y - gp.cameraY, size, size);
        } else if (this.type == particletype.SPARK) {
            Graphics2D g2d = (Graphics2D) g;
            java.awt.Composite oldComp = g2d.getComposite();
            java.awt.Stroke oldStroke = g2d.getStroke();
            g2d.setColor(color);

            for (int i = trailLength - 2; i >= 0; i--) {
                float trailRatio = 1.0f - ((float) i / trailLength);
                int strokeIdx = Math.min(SPARK_STROKES.length - 1, Math.max(1, (int) (size * 1.2f * trailRatio)));

                g2d.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, trailRatio));
                g2d.setStroke(SPARK_STROKES[strokeIdx]);

                int x1 = (int) Math.round(trailX[i]) - gp.cameraX;
                int y1 = (int) Math.round(trailY[i]) - gp.cameraY;
                int x2 = (int) Math.round(trailX[i + 1]) - gp.cameraX;
                int y2 = (int) Math.round(trailY[i + 1]) - gp.cameraY;

                g2d.drawLine(x1, y1, x2, y2);
            }
            g2d.setComposite(oldComp);
            g2d.setStroke(oldStroke);

            if ((targetSoul != null || collapse || drawOval) && age <= burstPhaseTicks) {
                int sx = (int) x - gp.cameraX;
                int sy = (int) y - gp.cameraY;
                g2d.setColor(Color.WHITE);
                g2d.fillOval(sx - 2, sy - 2, 4, 4);
            }
        }
    }

    public void onHitEnemy(Entity e) {
        this.life = 0;

        if (gp.smg.currentstate instanceof PlayState ps) {
            if (lightImpactSfxCooldown <= 0) {
                gp.playSound(SoundURL.LIGHTBARRET_IMPACT);
                lightImpactSfxCooldown = 5;
            } else {
                lightImpactSfxCooldown--;
            }
            Playertest player = ps.player;
            int dmg = Math.max(1, (int) (DamageCal.dmgCalFunc(player, e) * 0.05));
            ps.dmgtext.add(new DamageText((int) this.x, (int) this.y - 40, dmg,
            DamageCal.lastHitCrit, DamageCal.lastHitBlocked, gp));
            e.takeDamage(dmg, player, false, false);
            e.knockbackVelocity = (this.vx >= 0) ? 3 : -3;
            gp.triggerCameraShake(4, 3, true, true);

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
}
