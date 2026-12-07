package states;
import entities.*;
import states.*;

import java.awt.image.BufferedImage;

public class RunState extends GroundedState {
    BufferedImage[] walkframes;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    public int framewidth, frameheight;

    public RunState(Entity e , BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 56;
        this.collisionHeight = 100;
        framewidth *= 5;
        frameheight *= 5;
        walkframes = frames;
    }

    @Override
    public void enter() {
        currentfacing = e.facingleft;
        e.speed += 0;
        currentframe = 0;
        framecount = 0;
        e.gp.playSound(SoundURL.RUN_STEP);
    }

    @Override
    public void update() {
        if ((currentframe == 14 || currentframe == 32) && framecount == 0){
            e.gp.playSound(SoundURL.RUN_STEP);
        }
        if(currentfacing != e.facingleft){
            e.changeState(e.runturnstate);
            return;
        }
        if(e.wantToRun() == false){
            e.changeState(e.runstopstate);
            return;
        }
        super.update();
        framecount++;
        if (framecount >= 1) {
            currentframe = (currentframe + 1) % walkframes.length;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return walkframes[currentframe];
    }
}
