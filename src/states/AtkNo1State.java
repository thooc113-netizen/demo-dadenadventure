package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class AtkNo1State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;
    public int attackSound = SoundURL.SWORD_SLASH_1;

    public AtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        this.staminaConsume = 10;
        currentframes = frames;
        this.shakeintensity = 10;
        this.dmgmulti = 1f;
        this.knockbackintensity = 5;
        this.shaketime = 18;

    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if (e instanceof Playertest && e.facingleft) this.xOffset = -100;
        else this.xOffset = 0;
        e.gp.shakehorizontally = true;
        if (e.gp != null) e.gp.playSound(attackSound);
    }

    @Override
    public void update() {
        e.gp.shakehorizontally = true;
        e.facingleft = currentfacing;
        framecount += e.stats.haste;
        if (currentframe >= 3 && currentframe <= 12) {
            int frameheight = e.collisionbox.height ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*5;
            createSymmetricHitbox(hitrange , 0);
        
        } else {
            hitbox = null; 
        }
        if(currentframe >= 12 && e.wantToAtk() == true) nextatk = true;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true && e instanceof Playertest) e.changeState(e.atkno2state);
                else e.changeState(e.idlestate);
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