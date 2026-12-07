package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class DodgeAtkNo2State extends AirBorneState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;
    boolean sound6Played = false;

    public DodgeAtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 50;
        this.collisionHeight = 96;
        currentframes = frames;
        this.dmgmulti = 1.25f;
        this.knockbackintensity = 6;
        this.knockbackintensitybutvertical = 15;
        this.shakeintensity = 10;
        this.shaketime = 10;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 3;
    }

    @Override
    public void enter() {
        hitbox = null;
        nextatk = false;
        sound6Played = false;
        currentframe = 0;
        framecount = 0;
        this.yOffset = 0;
        currentfacing = e.facingleft;
        if(currentfacing)this.xOffset = 0;
        if(!currentfacing) this.xOffset = 0;
        e.verticalvelocity = -30;
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        if (currentframe >= 12 && !sound6Played) { sound6Played = true; e.gp.playSound(SoundURL.KNOCK_UP); }
        if (currentframe >= 10 && currentframe <= 24) {
            int frameheight = e.collisionbox.height*2 - 50 ;
            int framewidth = e.collisionbox.width -40 ;
            int hitrange = e.stats.hitrange*3;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + framewidth, e.y - frameheight, hitrange, frameheight);
            }
        } else {
            hitbox = null;
        }
        if (currentframe <= 8){
            if(currentfacing)e.x -= 8;
            else e.x += 8;
        }
        e.verticalvelocity += e.gravitational_force;
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        if (currentframe > 8) e.y += e.verticalvelocity;
        if (currentframe >= 24 && e.wantToAtk() == true) nextatk = true;
        while (framecount >= 1.0) {
            if (currentframe >= currentframes.length - 1) {
                if (nextatk == true) {
                    e.changeState(e.atkstate);
                } else {
                    e.changeState(e.fallstate);
                }
                return;
            }
            currentframe++;
            framecount -= 1.0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
