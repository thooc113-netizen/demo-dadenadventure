package entities;

import GameStates.PlayState;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class VineWhipProjectile extends Projectile {
    private static final int SPRITE_W = 328;
    private static final int SPRITE_H = 168;
    private static final int ANCHOR_X = 42;
    private static final int ANCHOR_Y = 102;

    // Exact per-frame bounding boxes (x0, x1, y0, y1) from the 25-frame FrameGen strip
    private static final int[] REACH_X0 = {
         8,  8,  8, 13, 34, 34, 42, 42, 42, 42, 42, 42, 42,
        42, 42, 42, 42, 42, 42, 42, 42, 42, 42, 42, 44
    };
    private static final int[] REACH_X1 = {
         55,  55,  55,  70,  75,  75, 197, 197, 285, 295, 307, 308, 309,
        312, 313, 313, 309, 311, 311, 302, 299, 298, 105, 103,  69
    };
    private static final int[] REACH_Y0 = {
        62, 53, 46, 24, 16, 16,  8,  8, 80, 79, 94, 86, 88,
        86, 86, 85, 86, 85, 92, 90, 90, 90, 90, 90, 98
    };
    private static final int[] REACH_Y1 = {
        109, 109, 109, 109, 109, 109, 109, 109, 115, 125, 139, 153, 153,
        148, 131, 130, 131, 134, 135, 139, 143, 143, 121, 121, 115
    };

    private boolean natureTriggered = false;

    public VineWhipProjectile(int x, int y, int width, int height, double speed, boolean facingleft, Entity owner, gamepanel gp) {
        super(x, y, SPRITE_W, SPRITE_H, 0.0, facingleft, owner, gp);
        this.vx = 0.0;
        this.vy = 0.0;
        this.accel = 1.0;
        this.maxSpeed = 0.0;
        this.dmgmulti = 130;
        this.pierce = 99;
        this.frameDelay = 1;
        this.life = 60;
        this.color = new Color(110, 235, 90);
        this.element = Element.NONE;
        this.lit = true;
        this.lightradius = 120;
        this.scale = 1.15;
        applySkillRankScaling(10, 0);
        this.scale = 1.15 * getRankVisualScaleFactor();
        syncAnchorToOwner();
        syncHitbox();
    }

    @Override
    public void loadFrames() {
        this.frames = imageLoader.loadVineWhip();
    }

    @Override
    public void loadDecay() {
        this.decayframes = null;
    }

    private void syncAnchorToOwner() {
        if (owner == null) return;
        this.facingleft = owner.facingleft;
        int frontOffset = 14;
        int rootWorldX = owner.centerX + (facingleft ? -frontOffset : frontOffset);
        int rootWorldY = owner.centerY + 4;
        int drawW = (int) Math.round(SPRITE_W * scale);
        this.x = facingleft
            ? (rootWorldX - (drawW - ANCHOR_X * scale))
            : (rootWorldX - ANCHOR_X * scale);
        this.y = rootWorldY - ANCHOR_Y * scale;
    }

    @Override
    public void syncHitbox() {
        int idx = Math.max(0, Math.min(REACH_X0.length - 1, frameIndex));
        int drawW = (int) Math.round(SPRITE_W * scale);
        int rx0 = REACH_X0[idx];
        int rx1 = REACH_X1[idx];
        int ry0 = REACH_Y0[idx];
        int ry1 = REACH_Y1[idx];

        int wPx = Math.max(8, (int) Math.round((rx1 - rx0) * scale));
        int hPx = Math.max(8, (int) Math.round((ry1 - ry0) * scale));

        if (facingleft) {
            hitbox.x = (int) Math.round(x + drawW - rx1 * scale);
        } else {
            hitbox.x = (int) Math.round(x + rx0 * scale);
        }
        hitbox.y = (int) Math.round(y + ry0 * scale);
        hitbox.width = wPx;
        hitbox.height = hPx;
    }

    @Override
    public void update() {
        if (!active) return;

        if (!natureTriggered && owner != null && owner.statusmng != null && owner.statusmng.nature != null) {
            natureTriggered = true;
            owner.statusmng.trigger(owner.statusmng.nature, owner, getRankStatusDuration(360));
        }

        this.vx = 0.0;
        this.vy = 0.0;
        syncAnchorToOwner();
        syncHitbox();

        if (frames == null || frames.length == 0) {
            active = false;
            return;
        }

        if (++frameTimer >= frameDelay) {
            frameTimer = 0;
            frameIndex++;
            if (frameIndex >= frames.length) {
                active = false;
                return;
            }
            syncHitbox();
        }
    }

    @Override
    public void onHit(Entity target) {
        hitlist.add(target);
        if (target != null && target.statusmng != null) {
            if (target.statusmng.poison != null) {
                target.statusmng.trigger(target.statusmng.poison, this.owner, getRankStatusDuration(240));
            }
            if (target.statusmng.stun != null) {
                target.statusmng.trigger(target.statusmng.stun, this.owner, getRankStatusDuration(45));
            }
        }
        if (target != null) {
            target.generateSparkPartical(18, target.centerX, target.centerY, this.facingleft, 12, false, new Color(110, 235, 90));
            target.knockbackVelocity = this.facingleft ? -9 : 9;
        }
        if (gp != null) gp.triggerCameraShake(5, 5, true, true);
    }

    @Override
    public void draw(Graphics g) {
        if (!active || frames == null || frameIndex < 0 || frameIndex >= frames.length) return;
        BufferedImage img = frames[frameIndex];
        if (img == null) return;

        Graphics2D g2d = (Graphics2D) g;
        int drawW = (int) Math.round(SPRITE_W * scale);
        int drawH = (int) Math.round(SPRITE_H * scale);
        int screenX = (int) Math.round(x) - gp.cameraX;
        int screenY = (int) Math.round(y) - gp.cameraY;

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        if (facingleft) {
            g2d.drawImage(img, screenX + drawW, screenY, -drawW, drawH, null);
        } else {
            g2d.drawImage(img, screenX, screenY, drawW, drawH, null);
        }
    }
}
