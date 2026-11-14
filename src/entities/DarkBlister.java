package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import GameStates.PlayState;
import entities.Particle.ThermalType;
import entities.Particle.particletype;
import main.gamepanel;

public class DarkBlister extends Projectile {

    public DarkBlister(int x, int y, int width, int height, double speed, boolean facingleft, BufferedImage[] frames,
            Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, frames, owner, gp);
        if (this.frames == null || this.frames.length == 0) {
            this.frames = imageLoader.loadDarkBlisterProjectile();
        }

        this.dmgmulti = 120;
        this.pierce = 3;
        this.frameDelay = 3;
        this.color = new Color(138, 43, 226);
        this.lit = true;
        this.lightradius = 120;
        if (owner instanceof Playertest plr && plr.smng != null) {
            Skill.ActiveSkill sk = plr.smng.skillDatabase.get(1);
            if (sk != null) {
                this.dmgmulti = sk.syncedDmgPercent;
                this.pierce = sk.syncedPierce;
            }
        } else {
            this.dmgmulti = 115;
            this.pierce = 2;
        }
    }

    @Override
    public void update() {
        super.update();
        if (Math.abs(vx) < 25) {
            vx *= 1.01;
        }

        if (active && gp.smg.currentstate instanceof PlayState) {
            PlayState ps = (PlayState) gp.smg.currentstate;
            for (int i = 0; i < 3; i++) {
                double px = this.x + this.width / 2 + (Math.random() * 30 - 15);
                if (this.facingleft)
                    px += 20;
                else
                    px -= 20;
                double py = this.y + this.height / 2 + (Math.random() * 40 - 20);
                double pvx = (facingleft ? 2 : -2) + (Math.random() * 2 - 1);
                double pvy = (Math.random() * 8 - 4);

                Color c = (i % 2 == 0) ? new Color(138, 43, 226) : new Color(45, 0, 80);
                Particle p = new Particle(px, py, pvx, pvy, 60 + (int) (Math.random() * 30), c, gp);
                p.gravity = false;
                p.collision = true;
                p.type = particletype.SPARK;
                p.thermalType = ThermalType.DARK_NECRO;
                ps.particlelist.add(p);
            }
        }

    }

    @Override
    public void draw(Graphics g) {
        if (!active)
            return;
        Graphics2D g2d = (Graphics2D) g;
        int screenX = (int) x - gp.cameraX;
        int screenY = (int) y - gp.cameraY;

        if (frames == null || frames.length == 0 || frames[frameIndex] == null) {

            g2d.setColor(this.color);
            g2d.fillOval(screenX + width / 4, screenY + height / 4, width / 2, height / 2);
            return;
        }

        BufferedImage img = frames[frameIndex];

        for (int i = 1; i <= 3; i++) {
            float alpha = 0.4f - (i * 0.1f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int trailX = screenX - (int) (vx * i * 1.5);

            if (facingleft)
                g2d.drawImage(img, trailX + width, screenY, -width, height, null);
            else
                g2d.drawImage(img, trailX, screenY, width, height, null);
        }

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        if (facingleft)
            g2d.drawImage(img, screenX + width, screenY, -width, height, null);
        else
            g2d.drawImage(img, screenX, screenY, width, height, null);
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);

        target.generateSparkPartical(30, target.centerX, target.centerY, this.facingleft, 15, false);
        gp.shaketimer = 5;
    }
}
