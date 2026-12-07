package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo2State extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;
    boolean finalatk;
    boolean sound1Played;
    boolean sound2Played;

    public AtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 54;
        this.collisionHeight = 104;
        currentframes = frames;
        this.slowness = 1.5;
        this.dmgmulti = 1.1f;
        this.knockbackintensity = 10;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 9;
        this.shaketime = 8;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = false;
        this.selfKnockback = 3;
    }

    @Override
    public void enter() {
        e.stats.stamina -= 10;
        nextatk = false;
        finalatk = false;
        sound1Played = false;
        sound2Played = false;
        hitbox = null;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.yOffset = 0;
        if (e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
    }

    @Override
    public void update() {
        if (currentframe >= 30 && !sound2Played) {
            sound2Played = true;
            e.gp.playSound(SoundURL.SWORD_SLASH_3);
        }
        if (currentframe >= 0 && !sound1Played) {
            sound1Played = true;
            e.gp.playSound(SoundURL.SWORD_SLASH_2);
        }
        e.facingleft = currentfacing;
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        if (currentframe >= 3 && currentframe <= 10) {
            e.x = e.checkHorizontalPrediction(e.x + (currentfacing ? -2 : 2));
        }
        if (currentframe >= 6 && currentframe <= 24) {
            int frameheight = e.collisionbox.height;
            int framewidth = e.collisionbox.width * 2;
            int hitrange = e.stats.hitrange * 5;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange + 50, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width - 40, e.y - frameheight, hitrange, frameheight);
            }
        } else {
            hitbox = null;
        }
        if (currentframe <= 38 && currentframe >= 14 && e.wantToAtk() == true) nextatk = true;
        if (currentframe >= 38 && e.wantToAtk() == true) finalatk = true;
        e.facingleft = currentfacing;
        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            if (currentframe >= currentframes.length - 1) {
                if (nextatk == true) {
                    e.changeState(e.atkno12state);
                    return;
                }
                if (finalatk == true) {
                    e.changeState(e.atkno3state);
                    return;
                }
                e.changeState(e.idlestate);
                xOffset = 0;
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
