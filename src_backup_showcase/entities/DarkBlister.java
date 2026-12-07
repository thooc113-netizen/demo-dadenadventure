package entities;

import GameStates.PlayState;
import entities.Particle.ThermalType;
import entities.Particle.particletype;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class DarkBlister extends Projectile {
    public DarkBlister(int x, int y, int width, int height, double speed, boolean facingleft, Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, owner, gp);

        this.dmgmulti = 120;
        this.pierce = 3;
        applySkillRankScaling(1, 100);
        this.frameDelay = 3;
        this.color = new Color(138, 43, 226);
        this.element = Element.DARK;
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
    public void loadFrames() {
        this.frames = imageLoader.loadDarkBlisterProjectile();
    }

    @Override
    public void loadDecay() {
        this.decayframes = imageLoader.loadDarkVFX2();
    }

    @Override
    public void triggerDecay() {
        if (!decaying && gp != null) gp.playSound(SoundURL.DARKBLISTER_HIT);
        super.triggerDecay();
    }

    @Override
    public void update() {
        super.update();
        if (decaying || !active) return;

        if (gp.smg.currentstate instanceof PlayState ps) {
            for (int i = 0; i < 3; i++) {
                double px = this.x + this.width / 2 + (Math.random() * 30 - 15);
                if (this.facingleft) px += 20;
                else px -= 20;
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
        if (!active) return;
        if (decaying) {
            if (decayframes == null || decayIndex < 0 || decayIndex >= decayframes.length || decayframes[decayIndex] == null) return;
            BufferedImage dImg = decayframes[decayIndex];
            double rf = getRankVisualScaleFactor();
            int dw = (int) Math.round(200 * rf);
            int dh = (int) Math.round(266 * rf);
            int cx = (int) Math.round(x + width / 2.0) - gp.cameraX;
            int cy = (int) Math.round(y + height / 2.0) - gp.cameraY;
            if (facingleft) g.drawImage(dImg, cx + dw / 2, cy - dh / 2, -dw, dh, null);
            else g.drawImage(dImg, cx - dw / 2, cy - dh / 2, dw, dh, null);
            return;
        }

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

            if (facingleft) g2d.drawImage(img, trailX + width, screenY, -width, height, null);
            else g2d.drawImage(img, trailX, screenY, width, height, null);
        }

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        if (facingleft) g2d.drawImage(img, screenX + width, screenY, -width, height, null);
        else g2d.drawImage(img, screenX, screenY, width, height, null);
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);

        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            BufferedImage[] biteFrames = imageLoader.loadDarkBiteVfx();
            if (biteFrames != null && biteFrames[0] != null) {
                VFXDraw bite = new VFXDraw(0, 0, target.centerX, target.centerY, biteFrames, target, gp);
                bite.vfxscale = 2.0;
                bite.speed = 2;
                bite.enterfacingleft = this.facingleft;
                bite.followentity = true;
                ps.forevfx.add(bite);
            }
        }

        if (target != null && target.statusmng != null && target.statusmng.poison != null) {
            target.statusmng.trigger(target.statusmng.poison, this.owner, getRankStatusDuration(300));
        }

        target.generateSparkPartical(30, target.centerX, target.centerY, this.facingleft, 15, false);
        target.knockbackVelocity = this.facingleft ? -10 : 10;
        gp.triggerCameraShake(9, 9, true, true);
    }

    @Override
    public void decayonhit(Enemy target) {
        if (target == null || owner == null) return;
        int aoeDmg = Math.max(1, (int) Math.round(DamageCal.dmgCalFunc(owner, target) * (dmgmulti / 100.0) * getRankAoeDmgRatio(0.50)));
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            ps.dmgtext.add(new DamageText(target.centerX, target.collisionbox.y - 12, aoeDmg, DamageCal.lastHitCrit, DamageCal.lastHitBlocked, this.element, gp));
        }
        target.takeDamage(aoeDmg, owner, true, false);
        if (target.statusmng != null && target.statusmng.poison != null) {
            target.statusmng.trigger(target.statusmng.poison, owner, getRankStatusDuration(240));
        }
    }
}
