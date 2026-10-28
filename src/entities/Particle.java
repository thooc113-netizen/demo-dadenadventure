package entities;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

import GameStates.PlayState;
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

    public int trailLength = 4; 
    private double[] trailX;
    private double[] trailY;

    // soul features
    public Soul targetSoul = null;
    public int burstPhaseTicks = 64;
    public double homingStrength = 0.9;
    public double vortexTangentFactor = 0;
    public double soulValue = 2.0;
    private int age = 0;

    public enum particletype {
        BLOCK, SPARK, OVAL
    }

    public particletype type;

    public Particle(double x, double y, double vx, double vy, int life, Color color, gamepanel gp ) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.gp = gp;
        this.type = particletype.BLOCK;
        this.trailX = new double[trailLength];
        this.trailY = new double[trailLength];
        for (int i = 0; i < trailLength; i++) {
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
        if (targetSoul != null) {
            updateSoulFragmentHoming();
            return;
        }

        if (gravity) {
            vy += 0.5;
        }
        updateCollision();
        vx += 0.12 * Math.cos(life * 0.12 + wavePhase) * 0.6;
        vx *= 0.99;
        vy *= 0.99;
        updateThermalColor();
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
            vx *= 0.86;
            vy *= 0.86;
        } else {
            double dx = targetSoul.x - this.x;
            double dy = targetSoul.y - this.y;
            double dist = Math.hypot(dx, dy);

            if (dist <= 16.0 || age > 240) {
                targetSoul.onAbsorbFragment(this.soulValue);
                //gp.playSound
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

    public void updateCollision() {
        if (collision) {
            double nextX = x + vx;
            if (isSolidTile(nextX, y)) {
                vx = -vx * 0.6;
            } else {
                x = nextX;
            }

            double nextY = y + vy;
            if (isSolidTile(x, nextY)) {
                if (vy > 0) {
                    int ts = ((PlayState) gp.smg.currentstate).tmg.tilesize;
                    y = ((int) (nextY / ts)) * ts - 1;
                    vy = -vy * 0.45;
                    vx *= 0.75;
                    if (Math.abs(vy) < 1.2) {
                        vy = 0;
                    }
                } else {
                    vy = -vy * 0.5;
                }
            } else {
                y = nextY;
            }
        } else {
            x += vx;
            y += vy;
        }
    }

    private void updateThermalColor() {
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
            size = Math.max(4, (int) (8 * ratio));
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

            for (int i = trailLength - 2; i >= 0; i--) {
                float trailRatio = 1.0f - ((float) i / trailLength);

                int alpha = (int) (color.getAlpha() * trailRatio);
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));

                float strokeW = Math.max(1.0f, (size * 0.6f) * trailRatio);
                g2d.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int x1 = (int) Math.round(trailX[i]) - gp.cameraX;
                int y1 = (int) Math.round(trailY[i]) - gp.cameraY;
                int x2 = (int) Math.round(trailX[i + 1]) - gp.cameraX;
                int y2 = (int) Math.round(trailY[i + 1]) - gp.cameraY;

                g2d.drawLine(x1, y1, x2, y2);
            }

            if (targetSoul != null ) {
                int sx = (int) x - gp.cameraX;
                int sy = (int) y - gp.cameraY;
                g2d.setColor(Color.WHITE);
                g2d.fillOval(sx - 2, sy - 2, 4, 4);
            }
        }
    }
}