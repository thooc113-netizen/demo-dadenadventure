package entities;

import GameStates.GameState;
import GameStates.PlayState;
import java.awt.Color;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class LightBlaster extends Projectile {
    public LightBlaster(int x, int y, int width, int height, double speed, boolean facingleft, Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, owner, gp);
        this.dmgmulti = 120;
        this.pierce = 3;
        applySkillRankScaling(-1, 115);
        this.frameDelay = 2;
        this.color = Color.WHITE;
        this.element = Element.HOLY;
    }

    @Override
    public void loadFrames() {
        this.frames = imageLoader.loadLightBlasterProjectile();
    }

    @Override
    public void loadDecay() {
        this.decayframes = imageLoader.loadLightBlasterHit();
    }

    @Override
    public void update() {
        super.update();
        if (decaying || !active) return;
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);
        if (gp != null) gp.playSound(SoundURL.LIGHT_BLASTER_HIT);

        VFXDraw lighthit = new VFXDraw(0, 0, target.centerX, target.centerY, imageLoader.loadLightBlasterHit(), target, gp);
        lighthit.vfxscale = 2;
        lighthit.lit = true;
        lighthit.lightradius = 100;
        lighthit.color = Color.WHITE;
        lighthit.speed = 3;
        GameState g = gp.smg.currentstate;
        if (g instanceof PlayState ps) {
            ps.vfxlist.add(lighthit);
        }
        target.knockbackVelocity = this.facingleft ? -8 : 8;
        if (target != null && target.statusmng != null && target.statusmng.judgment != null) {
            target.statusmng.trigger(target.statusmng.judgment, this.owner, getRankStatusDuration(300));
        }
        gp.triggerCameraShake(8, 8, true, true);
    }

    @Override
    public void draw(java.awt.Graphics g) {
        if (!active) return;
        if (decaying) {
            if (decayframes == null || decayIndex < 0 || decayIndex >= decayframes.length || decayframes[decayIndex] == null) return;
            BufferedImage dImg = decayframes[decayIndex];
            double rf = getRankVisualScaleFactor();
            int dw = (int) Math.round(230 * rf);
            int dh = (int) Math.round(230 * rf);
            int cx = (int) Math.round(x + width / 2.0) - gp.cameraX;
            int cy = (int) Math.round(y + height / 2.0) - gp.cameraY;
            if (facingleft) g.drawImage(dImg, cx + dw / 2, cy - dh / 2, -dw, dh, null);
            else g.drawImage(dImg, cx - dw / 2, cy - dh / 2, dw, dh, null);
            return;
        }
        super.draw(g);
    }

    @Override
    public void decayonhit(Enemy target) {
        if (target == null || owner == null) return;
        int aoeDmg = Math.max(1, (int) Math.round(DamageCal.dmgCalFunc(owner, target) * (dmgmulti / 100.0) * getRankAoeDmgRatio(0.55)));
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            ps.dmgtext.add(new DamageText(target.centerX, target.collisionbox.y - 12, aoeDmg, DamageCal.lastHitCrit, DamageCal.lastHitBlocked, this.element, gp));
        }
        target.takeDamage(aoeDmg, owner, true, false);
        if (target.statusmng != null && target.statusmng.judgment != null) {
            target.statusmng.trigger(target.statusmng.judgment, owner, getRankStatusDuration(240));
        }
    }
}
