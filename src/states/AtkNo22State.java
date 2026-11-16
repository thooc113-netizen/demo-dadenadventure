package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo22State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;

    public AtkNo22State(Entity e, BufferedImage[] frames) {
        super(e);
        this.staminaConsume = 5;
        currentframes = frames;
        this.shakeintensity = 4;
        this.dmgmulti = 1.1f;
        this.knockbackintensity = 0;
    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.yOffset = 0;
        if(e.facingleft) this.xOffset = -100;
        else this.xOffset = -25;
        e.gp.shakehorizontally = true;
        e.gp.playSound(3);
    }

    @Override
    public void update() {
        e.gp.shakehorizontally = true;
        framecount += e.stats.haste;
        if (currentframe >= 5 && currentframe <= 8) {
            int frameheight = e.collisionbox.height -20 ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*3;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange - 50, e.y - frameheight, hitrange+50, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width , e.y - frameheight, hitrange, frameheight);
            }
        
        } else {
            hitbox = null; 
        }
        if(currentframe >= 1 && e.wantToAtk() == true) nextatk = true;
        e.facingleft = currentfacing;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true) {
                    e.changeState(e.atkno3state);
                    return;
                }
                e.changeState(e.idlestate);
                xOffset = 0;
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