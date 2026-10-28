package states;

import entities.*;
import java.awt.image.BufferedImage;
import GameStates.PlayState;

public class SoulRelease extends State {

    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    boolean currentfacing;
    BufferedImage[] darkBlisterFrames;
    boolean abletouse;

    public SoulRelease(Entity e, BufferedImage[] frames) {
        super(e);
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
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.xOffset = -20;
        e.gp.shakehorizontally = true;
        this.slowness = 3;
        e.gp.playSound(22);
    }

    @Override
    public void update() {
        e.gp.shakehorizontally = true;
        e.facingleft = currentfacing;
        if (currentframe == 3 ) {
            if(framecount == 0)
            e.gp.playSound(20);
        }
        if (currentframe == 9) {
            if(framecount == 0)
            e.gp.playSound(23);
        }
        if (currentframe == 16) {
            if(framecount == 0)
            e.gp.playSound(24);
        }
        if (currentframe == 8 ) {
            slowness = 100;
        }
        else if (currentframe == 15) {
            slowness = 115;
        }
        else if(currentframe < 4) slowness = 4;
        else
            slowness = 3;
        
        if(currentframe == 12){
            if (e instanceof Playertest) {
                    ((Playertest) e).SoulReleased = true;
                    e.gp.playSound(25);
                }
        }

        framecount++;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length - 1) {
                xOffset = 0;
                ;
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
