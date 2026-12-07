package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo1State extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public AtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 54;
        this.collisionHeight = 104;
        currentframes = frames;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 8;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 7;
        this.shaketime = 7;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = false;
        this.selfKnockback = 3;
        this.slowness = 1.5;
    }

    @Override
    public void enter() {
        e.stats.stamina -= 10;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if(e.facingleft) this.xOffset = 0;
        e.gp.playSound(SoundURL.SWORD_SLASH_1);
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        if (currentframe >= 3 && currentframe <= 10) {
            e.x = e.checkHorizontalPrediction(e.x + (currentfacing ? -2 : 2));
        }
        if (currentframe >= 6 && currentframe <= 24) {
            int frameheight = e.collisionbox.height ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*5;
            createSymmetricHitbox(hitrange , 0);
        } else {
            hitbox = null;
        }
        if (currentframe >= 10 && e.wantToAtk() == true) nextatk = true;
        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            if (currentframe >= currentframes.length - 1) {
                if (nextatk == true && e instanceof Playertest) e.changeState(e.atkno2state);
                else e.changeState(e.idlestate);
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
