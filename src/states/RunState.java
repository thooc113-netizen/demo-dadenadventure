package states;
import entities.*;
import states.*;

import java.awt.image.BufferedImage;

public class RunState extends GroundedState {
    BufferedImage[] walkframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    public int framewidth, frameheight;

    public RunState(Entity e , BufferedImage[] frames) {
        super(e);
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
        e.gp.playSound(11);
    }

    @Override
    public void update() {
        if((currentframe == 7 || currentframe == 16) && framecount == 0){
            e.gp.playSound(11);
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
        if (framecount >= 2) {
            currentframe = (currentframe + 1) % walkframes.length;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return walkframes[currentframe];
    }
}