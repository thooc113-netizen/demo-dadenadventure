package entities;

import GameStates.PlayState;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class FireFistProjectile extends Projectile {
    public FireFistProjectile(int x, int y, int width, int height, double speed, boolean facingleft, Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, owner, gp);
        this.dmgmulti = 120;
        this.pierce = 2;
        this.frameDelay = 1;
        this.decayDelay = 1;
        this.color = new Color(255, 130, 40);
        this.element = Element.FIRE;
        this.lit = true;
        this.lightradius = 160;
        applySkillRankScaling(9, 135);
    }

    @Override public void loadFrames() { this.frames = imageLoader.loadFireFistLoop(); }
    @Override public void loadDecay() { this.decayframes = imageLoader.loadFireFistDecay(); }

    @Override
    public void triggerDecay() {
        if (!decaying && gp != null) gp.playSound(SoundURL.BROCO_SPELL_FIRE);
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
            int dw = (int) Math.round(256 * rf);
            int dh = (int) Math.round(256 * rf);
            int cx = (int) Math.round(x + width / 2.0) - gp.cameraX;
            int cy = (int) Math.round(y + height / 2.0) - gp.cameraY;
            if (facingleft) g.drawImage(dImg, cx + dw / 2, cy - dh / 2, -dw, dh, null);
            else g.drawImage(dImg, cx - dw / 2, cy - dh / 2, dw, dh, null);
            return;
        }
        if (frames == null || frames.length == 0 || frames[frameIndex] == null) return;
        Graphics2D g2d = (Graphics2D) g;
        BufferedImage img = frames[frameIndex];
        int drawW = (int) Math.round(width * 1.5);
        int drawH = (int) Math.round(img.getHeight() * (drawW / (double) Math.max(1, img.getWidth())));
        int screenX = (int) Math.round(x + width / 2.0) - gp.cameraX - drawW / 2;
        int screenY = (int) Math.round(y + height / 2.0) - gp.cameraY - drawH / 2;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        if (facingleft) g2d.drawImage(img, screenX + drawW, screenY, -drawW, drawH, null);
        else g2d.drawImage(img, screenX, screenY, drawW, drawH, null);
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);
        if (target != null && target.statusmng != null && target.statusmng.burn != null) {
            target.statusmng.trigger(target.statusmng.burn, this.owner, getRankStatusDuration(300));
        }
        if (target != null) {
            target.generateSparkPartical(24, target.centerX, target.centerY, this.facingleft, 14, false, new Color(255, 130, 40));
            target.knockbackVelocity = this.facingleft ? -8 : 8;
        }
        if (gp != null) gp.triggerCameraShake(7, 7, true, true);
    }

    @Override
    public void decayonhit(Enemy target) {
        if (target == null || owner == null) return;
        int aoeDmg = Math.max(1, (int) Math.round(DamageCal.dmgCalFunc(owner, target) * (dmgmulti / 100.0) * getRankAoeDmgRatio(0.65)));
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            ps.dmgtext.add(new DamageText(target.centerX, target.collisionbox.y - 12, aoeDmg, DamageCal.lastHitCrit, DamageCal.lastHitBlocked, this.element, gp));
        }
        target.takeDamage(aoeDmg, owner, true, false);
        if (target.statusmng != null && target.statusmng.burn != null) {
            target.statusmng.trigger(target.statusmng.burn, owner, getRankStatusDuration(240));
        }
    }
}
