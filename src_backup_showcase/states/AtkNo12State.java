package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo12State extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;

    public AtkNo12State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 54;
        this.collisionHeight = 104;
        currentframes = frames;
        this.dmgmulti = 1.1f;
        this.knockbackintensity = 6;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 6;
        this.shaketime = 6;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = false;
        this.selfKnockback = 3;
        this.slowness = 1.5;
    }

    @Override
    public void enter() {
        e.stats.stamina -= 5;
        nextatk = false;
        currentframe = 0;
        hitbox = null;
        framecount = 0;
        currentfacing = e.facingleft;
        this.yOffset = 0;
        if(e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
        e.gp.playSound(SoundURL.SWORD_SLASH_4);
    }

    @Override
    public void update() {
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        if (currentframe >= 4 && currentframe <= 24) {
            int frameheight = e.collisionbox.height  + 30 ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*3-30;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange - 60, e.y - frameheight, hitrange+60, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width , e.y - frameheight, hitrange, frameheight);
            }
        } else {
            hitbox = null;
        }
        if (currentframe >= 2 && e.wantToAtk() == true) nextatk = true;
        e.facingleft = currentfacing;
        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            if (currentframe >= currentframes.length - 1) {
                if (nextatk == true) {
                    e.changeState(e.atkno22state);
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
