package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo3State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;

    public AtkNo3State(Entity e, BufferedImage[] frames) {
        super(e);
        this.staminaConsume = 20;
        currentframes = frames;
        this.shakeintensity = 20;
        this.dmgmulti = 1.5f;
        this.knockbackintensity = 10;
        this.shaketime = 10;
    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if(e.facingleft) this.xOffset = -160;
        else this.xOffset = -25;
        hitbox = null;
        e.gp.shakehorizontally = true;
    }

    @Override
    public void update() {
        if(currentframe == 0) e.gp.playSound(4);
        e.gp.shakehorizontally = true;
        if(e.wantToBackDodge() == true && currentframe >= 13){
            e.changeState(e.backdodgestate);
        }
        framecount += e.stats.haste;
        if (currentframe >= 8 && currentframe <= 16) {
            int frameheight = e.collisionbox.height+20 ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*6;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width - 40, e.y - frameheight, hitrange, frameheight);
            }
        
        } else {
            hitbox = null; 
        }
        e.facingleft = currentfacing;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length-1) {
                e.changeState(e.idlestate);
                return;
            }
            currentframe++;
            framecount -= slowness;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}