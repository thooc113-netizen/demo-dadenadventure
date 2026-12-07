package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo3State extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean sound4Played;

    public AtkNo3State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 54;
        this.collisionHeight = 104;
        currentframes = frames;
        this.slowness = 1.5;
        this.dmgmulti = 1.5f;
        this.knockbackintensity = 18;
        this.knockbackintensitybutvertical = 8;
        this.shakeintensity = 15;
        this.shaketime = 13;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 7;
    }

    @Override
    public void enter() {
        e.stats.stamina -= 20;
        currentframe = 0;
        framecount = 0;
        sound4Played = false;
        currentfacing = e.facingleft;
        if (e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
        hitbox = null;
    }

    @Override
    public void update() {
        if (currentframe >= 0 && !sound4Played) {
            sound4Played = true;
            e.gp.playSound(SoundURL.FINAL_SWORD_SLASH);
        }
        if (e.wantToBackDodge() == true && currentframe >= 26) {
            e.changeState(e.backdodgestate);
        }
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        if (currentframe >= 8 && currentframe <= 18) {
            e.x = e.checkHorizontalPrediction(e.x + (currentfacing ? -3 : 3));
        }
        if (currentframe >= 16 && currentframe <= 32) {
            int frameheight = e.collisionbox.height + 20;
            int framewidth = e.collisionbox.width * 2;
            int hitrange = e.stats.hitrange * 6;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width - 40, e.y - frameheight, hitrange, frameheight);
            }
        } else {
            hitbox = null;
        }
        e.facingleft = currentfacing;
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
