package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AirAtkNo1State extends AirBorneState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public AirAtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        this.staminaConsume = 10;
        currentframes = frames;
        this.shakeintensity = 4;
        this.knockbackintensity = 10;
    }

    @Override
    public void enter() {
        hitbox = null;
        e.verticalvelocity = 0;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if (e.facingleft)
            this.xOffset = -100;
        e.gp.playSound(0);
    }

    @Override
    public void update() {
        framecount += e.stats.haste;
        e.facingleft = currentfacing;
        if (currentframe >= 2 && currentframe <= 3) {
            int frameheight = e.collisionbox.height ;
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
        if (currentframe >= 5 && e.wantToAtk() == true)
            nextatk = true;
        if (framecount >= 2) {
            if (currentframe == currentframes.length - 1) {
                if (nextatk == true)
                    e.changeState(e.dodgeatkno2state);
                else
                    e.changeState(e.fallstate);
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