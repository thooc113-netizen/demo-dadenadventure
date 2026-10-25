package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;

    public AtkState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        this.shakeintensity = 30;
        this.dmgmulti = 1.1f;
        this.knockbackintensity = 20;
        this.shaketime = 10;
    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = true;
        e.gp.shakevertically = false;
        hitbox = null;
        if(e.facingleft) this.xOffset = -80;
        currentframe = 0;
        framecount = 0;
        e.gp.shakevertically = true;
        e.gp.playSound(7);
    }

    @Override
    public void update() {
        framecount++;
        e.gp.shakehorizontally = true;
        e.gp.shakevertically = true;
            if(currentframe == 18) e.gp.shaketimer = 6;
            int frameheight = e.collisionbox.height  + 30 ;
            int framewidth = e.collisionbox.width ;
            int hitrange = e.stats.hitrange*6;
            if (currentframe >= 18)hitbox = new Rectangle(e.x - framewidth/2 - 25, e.y - frameheight, hitrange, frameheight);
            else{
                hitbox = null;
            }
        
        if(currentframe == 12){
            e.y = e.closestGrounded();
        }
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