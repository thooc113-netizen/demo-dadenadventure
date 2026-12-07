package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AirAtkNo1State extends AirBorneState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public AirAtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 50;
        this.collisionHeight = 96;
        currentframes = frames;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 8;
        this.knockbackintensitybutvertical = 4;
        this.shakeintensity = 6;
        this.shaketime = 7;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = false;
        this.selfKnockback = 4;
    }

    @Override
    public void enter() {
        e.stats.stamina -= 10;
        hitbox = null;
        e.verticalvelocity = 0;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if (e.facingleft)
        this.xOffset = 0;
        e.gp.playSound(SoundURL.SWORD_SLASH_1);
    }

    @Override
    public void update() {
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        e.facingleft = currentfacing;

        boolean hitActive = (currentframe >= 4 && currentframe <= 6);
        while (framecount >= 1.0) {
            if (currentframe >= currentframes.length - 1) {
                if (nextatk == true)
                e.changeState(e.dodgeatkno2state);
                else
                e.changeState(e.fallstate);
                xOffset = 0;
                return;
            }
            currentframe++;
            framecount -= 1.0;
            if (currentframe >= 4 && currentframe <= 6) {
                hitActive = true;
            }
            if (currentframe >= 10 && e.wantToAtk() == true) {
                nextatk = true;
            }
        }

        if (hitActive) {
            int frameheight = e.collisionbox.height;
            int framewidth = e.collisionbox.width;
            int hitrange = e.stats.hitrange * 3;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + framewidth, e.y - frameheight, hitrange, frameheight);
            }
        } else {
            hitbox = null;
        }
        if (currentframe >= 10 && e.wantToAtk() == true) {
            nextatk = true;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
