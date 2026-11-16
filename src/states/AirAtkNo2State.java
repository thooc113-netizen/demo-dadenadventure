package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AirAtkNo2State extends AirBorneState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;

    public AirAtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        this.shakeintensity = 4;
        this.dmgmulti = 1.1f;
    }

    @Override
    public void enter() {
        nextatk = false;
        hitbox = null;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if(e.facingleft) this.xOffset = -100;
        else this.xOffset = -25;
        e.gp.playSound(SoundURL.SWORD_SLASH_5);
    }

    @Override
    public void update() {
        framecount++;
        e.facingleft = currentfacing;
        if (currentframe >= 2 && currentframe <= 12) {
            int frameheight = e.collisionbox.height*2 ;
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
        if(currentframe >= 12 && e.wantToAtk() == true) nextatk = true;
        if (framecount >= 3) {
            if (currentframe == currentframes.length-1) {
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