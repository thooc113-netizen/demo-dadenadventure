package entities;

import GameStates.PlayState;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class NecroBall extends Projectile {
    public NecroBall(int x, int y, int width, int height, double speed, boolean facingleft, Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, owner, gp);
        this.dmgmulti = 120;
        this.pierce = 3;
        applySkillRankScaling(2, 130);
        this.frameDelay = 1;
        this.decayDelay = 1;
        this.color = Color.MAGENTA;
        this.element = Element.DARK;
    }

    @Override
    public void loadFrames() {
        this.frames = imageLoader.loadNecroBlaster();
    }

    @Override
    public void loadDecay() {
        this.decayframes = imageLoader.loadNecroHit();
    }

    @Override
    public void triggerDecay() {
        if (!decaying && gp != null) gp.playSound(SoundURL.NECROBALL_HIT);
        super.triggerDecay();
    }

    @Override
    public void update() {
        super.update();
        if (decaying || !active) return;

        if (gp.smg.currentstate instanceof PlayState ps) {
            for (int i = 0; i < 2; i++) {
                double px = this.x + this.width / 2 + (Math.random() * 30 - 15);
                double py = this.y + this.height / 2 + (Math.random() * 40 - 20);
                double pvx = (facingleft ? 2 : -2) + (Math.random() * 2 - 1);
                double pvy = (Math.random() * 4 - 1);

                Color c = (i % 2 == 0) ? new Color(160, 32, 240) : Color.DARK_GRAY;
                Particle p = new Particle(px, py, pvx, pvy, 60, c, gp);
                p.gravity = false;
                p.collision = true;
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
            int dw = (int) Math.round(dImg.getWidth() * 0.55 * rf);
            int dh = (int) Math.round(dImg.getHeight() * 0.55 * rf);
            int cx = (int) Math.round(x + width / 2.0) - gp.cameraX;
            int cy = (int) Math.round(y + height / 2.0) - gp.cameraY;
            int dx = cx - dw / 2;
            int dy = cy - dh / 2;
            if (facingleft) g.drawImage(dImg, dx + dw, dy, -dw, dh, null);
            else g.drawImage(dImg, dx, dy, dw, dh, null);
            return;
        }
        if (frames == null || frames.length == 0) return;

        Graphics2D g2d = (Graphics2D) g;
        BufferedImage img = frames[frameIndex];
        int drawW = (int) Math.round(width * 1.45);
        int drawH = (int) Math.round(img.getHeight() * (drawW / (double) Math.max(1, img.getWidth())));
        int screenX = (int) Math.round(x + width / 2.0) - gp.cameraX - drawW / 2;
        int screenY = (int) Math.round(y + height / 2.0) - gp.cameraY - drawH / 2;

        for (int i = 1; i <= 3; i++) {
            float alpha = 0.35f - (i * 0.08f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int trailX = screenX - (int) (vx * i * 1.5);

            if (facingleft) g2d.drawImage(img, trailX + drawW, screenY, -drawW, drawH, null);
            else g2d.drawImage(img, trailX, screenY, drawW, drawH, null);
        }

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        if (facingleft) g2d.drawImage(img, screenX + drawW, screenY, -drawW, drawH, null);
        else g2d.drawImage(img, screenX, screenY, drawW, drawH, null);
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);
        target.generateSparkPartical(30, target.centerX, target.centerY, this.facingleft, 15, false);
        target.knockbackVelocity = this.facingleft ? -9 : 9;
        if (target != null && target.statusmng != null && target.statusmng.curse != null) {
            target.statusmng.trigger(target.statusmng.curse, this.owner, getRankStatusDuration(360));
        }
        gp.triggerCameraShake(8, 8, true, true);
    }

    @Override
    public void decayonhit(Enemy target) {
        if (target == null || owner == null) return;
        int aoeDmg = Math.max(1, (int) Math.round(DamageCal.dmgCalFunc(owner, target) * (dmgmulti / 100.0) * getRankAoeDmgRatio(0.65)));
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            ps.dmgtext.add(new DamageText(target.centerX, target.collisionbox.y - 12, aoeDmg, DamageCal.lastHitCrit, DamageCal.lastHitBlocked, this.element, gp));
        }
        target.takeDamage(aoeDmg, owner, true, false);
        if (target.statusmng != null && target.statusmng.curse != null) {
            target.statusmng.trigger(target.statusmng.curse, owner, getRankStatusDuration(300));
        }
    }
}
