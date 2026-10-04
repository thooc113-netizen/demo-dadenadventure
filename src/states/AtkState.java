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
        this.shakeintensity = 12;
        this.dmgmulti = 1.1f;
        this.knockbackintensity = 20;
    }

    @Override
    public void enter() {
        hitbox = null;
        if(e.facingleft) this.xOffset = -80;
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        framecount++;

            int frameheight = e.collisionbox.height  + 30 ;
            int framewidth = e.collisionbox.width ;
            int hitrange = e.hitrange*6;
            if (currentframe >= 18)hitbox = new Rectangle(e.x - framewidth/2 - 25, e.y - frameheight, hitrange, frameheight);
            else{
                hitbox = null;
            }
        
        if(currentframe == 12){
            e.y = e.closestGrounded();
        }
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                e.changeState(e.idlestate);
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