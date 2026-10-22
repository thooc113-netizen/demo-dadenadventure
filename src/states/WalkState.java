package states;
import entities.*;
import states.*;

import java.awt.image.BufferedImage;

public class WalkState extends GroundedState {
    BufferedImage[] walkframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    int soundcount;
    public int framewidth, frameheight;

    public WalkState(Entity e , BufferedImage[] frames) {
        super(e);
        framewidth *= 5;
        frameheight *= 5;
        walkframes = frames;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        if((currentframe == 6 ||currentframe == 17 ) && framecount == 0){
            if(e instanceof Playertest)
            e.gp.playSound(11);
        }
        if (e.wantToMove() == false && e  instanceof Playertest) {
            if(e.abletotransition == true){
                    e.changeState(e.walktoidlestate);
                    return;
            }
            else e.changeState(e.idlestate);
                }
        
        framecount++;
        if (framecount >= 4) {
            currentframe = (currentframe + 1) % walkframes.length;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return walkframes[currentframe];
    }
}