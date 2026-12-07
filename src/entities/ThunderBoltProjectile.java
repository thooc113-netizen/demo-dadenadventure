package entities;

import GameStates.PlayState;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class ThunderBoltProjectile extends Projectile {
    public ThunderBoltProjectile(int x, int y, int width, int height, double speed, boolean facingleft, Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, owner, gp);
        this.dmgmulti = 125;
        this.pierce = 2;
        this.frameDelay = 1;
        this.decayDelay = 1;
        this.color = new Color(110, 215, 255);
        this.element = Element.LIGHTNING;
        applySkillRankScaling(7, 110);
    }

    @Override public void loadFrames() { this.frames = imageLoader.loadThunderBolt(); }
    @Override public void loadDecay() { this.decayframes = imageLoader.loadThunderHit(); }

    @Override
    public void triggerDecay() {
        if (!decaying && gp != null) gp.playSound(SoundURL.THUNDER_BOLT_HIT);
        super.triggerDecay();
    }

    @Override
    public void update() {
        super.update();
        if (decaying || !active) return;
    }

    @Override
    public void draw(Graphics g) {
        if (!active) return;
        if (decaying) {
            if (decayframes == null || decayIndex < 0 || decayIndex >= decayframes.length || decayframes[decayIndex] == null) return;
            BufferedImage dImg = decayframes[decayIndex];
            double rf = getRankVisualScaleFactor();
            int dw = (int) Math.round(220 * rf);
            int dh = (int) Math.round(220 * rf);
            int cx = (int) Math.round(x + width / 2.0) - gp.cameraX;
            int cy = (int) Math.round(y + height / 2.0) - gp.cameraY;
            if (facingleft) g.drawImage(dImg, cx + dw / 2, cy - dh / 2, -dw, dh, null);
            else g.drawImage(dImg, cx - dw / 2, cy - dh / 2, dw, dh, null);
            return;
        }
        if (frames == null || frames.length == 0) return;
        Graphics2D g2d = (Graphics2D) g;
        BufferedImage img = frames[frameIndex];
        int drawW = (int) Math.round(width * 1.35);
        int drawH = (int) Math.round(height * 1.35);
        int screenX = (int) Math.round(x + width / 2.0) - gp.cameraX - drawW / 2;
        int screenY = (int) Math.round(y + height / 2.0) - gp.cameraY - drawH / 2;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        if (facingleft) g2d.drawImage(img, screenX + drawW, screenY, -drawW, drawH, null);
        else g2d.drawImage(img, screenX, screenY, drawW, drawH, null);
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);
        if (target != null && target.statusmng != null && target.statusmng.stun != null) {
            target.statusmng.trigger(target.statusmng.stun, this.owner, getRankStatusDuration(60));
        }
        if (target != null) {
            target.generateSparkPartical(24, target.centerX, target.centerY, this.facingleft, 14, false);
            target.knockbackVelocity = this.facingleft ? -8 : 8;
        }
        if (gp != null) gp.triggerCameraShake(7, 7, true, true);
    }

    @Override
    public void decayonhit(Enemy target) {
        if (target == null || owner == null) return;
        int aoeDmg = Math.max(1, (int) Math.round(DamageCal.dmgCalFunc(owner, target) * (dmgmulti / 100.0) * getRankAoeDmgRatio(0.60)));
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            ps.dmgtext.add(new DamageText(target.centerX, target.collisionbox.y - 12, aoeDmg, DamageCal.lastHitCrit, DamageCal.lastHitBlocked, this.element, gp));
        }
        target.takeDamage(aoeDmg, owner, true, false);
        if (target.statusmng != null && target.statusmng.stun != null) {
            target.statusmng.trigger(target.statusmng.stun, owner, getRankStatusDuration(40));
        }
    }
}
