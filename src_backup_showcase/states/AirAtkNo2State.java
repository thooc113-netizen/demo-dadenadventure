package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AirAtkNo2State extends AirBorneState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;

    public AirAtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 50;
        this.collisionHeight = 96;
        currentframes = frames;
        this.dmgmulti = 1.2f;
        this.knockbackintensity = 10;
        this.knockbackintensitybutvertical = 8;
        this.shakeintensity = 8;
        this.shaketime = 9;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 5;
    }

    @Override
    public void enter() {
        nextatk = false;
        hitbox = null;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if(e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
        e.gp.playSound(SoundURL.SWORD_SLASH_5);
    }

    @Override
    public void update() {
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        e.facingleft = currentfacing;
        if (currentframe >= 4 && currentframe <= 24) {
            int frameheight = e.collisionbox.height*2 ;
            int framewidth = e.collisionbox.width ;
            int hitrange = e.stats.hitrange*3;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + framewidth, e.y - frameheight, hitrange, frameheight);
            }
        } else {
            hitbox = null;
        }
        if (currentframe >= 24 && e.wantToAtk() == true) nextatk = true;
        while (framecount >= 1.5) {
            if (currentframe >= currentframes.length - 1) {
                e.changeState(e.fallstate);
                xOffset = 0;
                return;
            }
            currentframe++;
            framecount -= 1.5;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
