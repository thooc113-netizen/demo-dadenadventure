package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkState extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean shakeTriggered = false;
    boolean groundSnapped = false;
    boolean windupSfxPlayed = false;
    boolean plungeSfxPlayed = false;
    boolean slamSfxPlayed = false;

    public AtkState(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 54;
        this.collisionHeight = 104;
        currentframes = frames;
        this.slowness = 1.5;
        this.dmgmulti = 1.4f;
        this.knockbackintensity = 16;
        this.knockbackintensitybutvertical = 10;
        this.shakeintensity = 16;
        this.shaketime = 14;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
    }

    @Override
    public void enter() {
        hitbox = null;
        if (e.facingleft) this.xOffset = 0;
        currentframe = 0;
        framecount = 0;
        shakeTriggered = false;
        groundSnapped = false;
        windupSfxPlayed = false;
        plungeSfxPlayed = false;
        slamSfxPlayed = false;
    }

    @Override
    public void update() {
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        this.yOffset = 128;
        if (currentframe >= 12 && !windupSfxPlayed) {
            windupSfxPlayed = true;
            if (e.gp != null) e.gp.playSound(SoundURL.WHOOSH);
        }
        if (currentframe >= 30 && !plungeSfxPlayed) {
            plungeSfxPlayed = true;
            if (e.gp != null) e.gp.playSound(SoundURL.SWING_SLASH);
        }
        if (currentframe >= 34 && !slamSfxPlayed) {
            slamSfxPlayed = true;
            if (e.gp != null) e.gp.playSound(SoundURL.SLAM_SFX);
        }
        if (currentframe >= 36 && !shakeTriggered) {
            shakeTriggered = true;
            if (e.gp != null) {
                if (e.gp.smg.currentstate instanceof GameStates.PlayState ps) {
                    for (int i = 0; i < 16; i++) {
                        double vx = (Math.random() - 0.5) * 10;
                        double vy = -(1.5 + Math.random() * 4.5);
                        Particle dust = new Particle(e.centerX + (Math.random() - 0.5) * 40, e.y - 4,
                        vx, vy, 18 + (int) (Math.random() * 14), new java.awt.Color(200, 185, 165), e.gp);
                        dust.gravity = true;
                        dust.collision = true;
                        dust.particlesize = 5;
                        ps.particlelist.add(dust);
                    }
                }
            }
        }
        int frameheight = e.collisionbox.height + 30;
        int framewidth = e.collisionbox.width;
        int hitrange = e.stats.hitrange * 6;
        if (currentframe >= 36) {
            hitbox = new Rectangle(e.x - framewidth / 2 - 25, e.y - frameheight, hitrange, frameheight);
        } else {
            hitbox = null;
        }

        if (currentframe >= 24 && !groundSnapped) {
            groundSnapped = true;
            e.y = e.closestGrounded();
        }
        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            if (currentframe >= currentframes.length - 1) {
                e.changeState(e.idlestate);
                return;
            }
            currentframe++;
            framecount -= step;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
