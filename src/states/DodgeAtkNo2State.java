package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class DodgeAtkNo2State extends AirBorneState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public DodgeAtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        this.shakeintensity = 10;
        this.dmgmulti = 1.2f;
        this.knockbackintensity = 5;
        this.knockbackintensitybutvertical = 10;
    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        hitbox = null;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        this.yOffset = 25;
        currentfacing = e.facingleft;
        if(currentfacing)this.xOffset = -70;
        if(!currentfacing) this.xOffset = 0;
        e.verticalvelocity = -30;
        e.gp.shakevertically = true;
        e.gp.shakehorizontally = true;
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        if(currentframe == 6)e.gp.playSound(6);
        e.gp.shakevertically = true;
        e.gp.shakehorizontally = true;
        if (currentframe >= 5 && currentframe <= 12) {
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
        if(currentframe <= 4){
            if(currentfacing)e.x -= 8;
            else e.x += 8;
        }
        e.verticalvelocity += e.gravitational_force;
        framecount++;
        if(currentframe > 4 ) e.y += e.verticalvelocity;
        if(currentframe >= 12 && e.wantToAtk() == true) nextatk = true;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true) {
                    e.changeState(e.atkstate);
                }
                else e.changeState(e.fallstate);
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