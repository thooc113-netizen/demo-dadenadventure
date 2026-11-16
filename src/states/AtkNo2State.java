package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo2State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;
    boolean finalatk;

    public AtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        this.staminaConsume = 10;
        currentframes = frames;
        this.shakeintensity = 10;
        this.dmgmulti = 1.1f;
        this.knockbackintensity = 2;
    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        nextatk = false;
        finalatk = false;
        hitbox = null;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.yOffset = 0;
        if(e.facingleft) this.xOffset = -100;
        else this.xOffset = -25;
        e.gp.shakehorizontally = true;
    }

    @Override
    public void update() {
        if(currentframe == 15) e.gp.playSound(2);
        if(currentframe == 0) e.gp.playSound(1);
        e.gp.shakehorizontally = true;
        e.facingleft = currentfacing;
        framecount += e.stats.haste;
        if (currentframe >= 3 && currentframe <= 12) {
            int frameheight = e.collisionbox.height ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*5;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange+50, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width - 40, e.y - frameheight, hitrange, frameheight);
            }
        
        } else {
            hitbox = null; 
        }
        if(currentframe <= 19  && currentframe >= 12  && e.wantToAtk() == true)nextatk = true;
        if(currentframe >= 19 && e.wantToAtk() == true) finalatk = true;
        e.facingleft = currentfacing;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true){
                    e.changeState(e.atkno12state);
                    return;
                }
                if(finalatk == true) {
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