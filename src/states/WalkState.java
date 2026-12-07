package states;
import entities.*;
import states.*;

import java.awt.image.BufferedImage;

public class WalkState extends GroundedState {
    BufferedImage[] walkframes;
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
        this.slowness = (e instanceof Playertest) ? 2 : 4;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        if ((currentframe == 12 || currentframe == 34) && framecount == 0) {
            if(e instanceof Playertest)
            e.gp.playSound(SoundURL.WALK);
        }
        if (e.wantToMove() == false && e  instanceof Playertest) {
            if(e.abletotransition == true){
                e.changeState(e.walktoidlestate);
                return;
            }
            else e.changeState(e.idlestate);
        }

        framecount++;
        if (framecount >= slowness) {
            currentframe = (currentframe + 1) % walkframes.length;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return walkframes[currentframe];
    }
}
