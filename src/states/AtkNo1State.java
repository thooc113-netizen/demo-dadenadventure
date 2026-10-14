package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo1State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public AtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        this.shakeintensity = 10;
        this.dmgmulti = 1f;
        this.knockbackintensity = 5;
        this.shaketime = 18;
    }

    @Override
    public void enter() {
        e.stats.stamina -= 10;
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if(e.facingleft) this.xOffset = -100;
        e.gp.shakehorizontally = true;
        e.gp.playSound(0);
    }

    @Override
    public void update() {
        e.gp.shakehorizontally = true;
        e.facingleft = currentfacing;
        framecount++;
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
        if(currentframe >= 12 && e.wantToAtk() == true) nextatk = true;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true) e.changeState(e.atkno2state);
                else e.changeState(e.walkstate);
                xOffset = 0;
                return;
            }
            currentframe++;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}