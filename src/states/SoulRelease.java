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
        this.shakeintensity = 15;
        this.dmgmulti = 1f;
        this.knockbackintensity = 5;
        this.shaketime = 5;
    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = true;
        e.gp.shakevertically = true;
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
        ((Playertest)e).soul.absorbRadius = 30;
        if (currentframe == 10 ) {
            if(framecount == 0)
            e.gp.playSound(20);
        }
        if (currentframe == 28) {
            if(framecount == 0){
            e.gp.playSound(23);
            e.gp.shaketimer = 4;
            }

        }
        if (currentframe == 29) {
            if(framecount == 0)
            e.gp.playSound(24);
            slowness = 3;
        }
        if (currentframe == 22 ) {
            slowness = 3;
            //if(framecount == 9){
            if(framecount == 0)
            e.gp.playSound(SoundURL.TIME_STOP);
            VFXDraw chronus = new VFXDraw((int)(125/1.7)+180 , (int)(-145/1.7)-180 , e.centerX , e.centerY , imageloader.loadChronusCycle() , e, e.gp );
            chronus.vfxscale = 1;
            chronus.speed = 2;
            ((PlayState)e.gp.smg.currentstate).vfxlist.add(chronus);
            //}
        }
        if(currentframe == 24){
            slowness = 3;
        }
        if(currentframe == 23){
            slowness = 60;
        }
        else if (currentframe == 28) {
            ((PlayState)e.gp.smg.currentstate).timestop = true;
            slowness = 115;
            ((Playertest)e).soul.absorbRadius = 650;
        }
        else if(currentframe < 4) slowness = 4;
        
        if(currentframe == 27){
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
                ((PlayState)e.gp.smg.currentstate).timestop = false;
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
