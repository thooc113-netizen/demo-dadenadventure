package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class RunStopState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    public RunStopState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentfacing = e.facingleft;
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        if(currentfacing != e.facingleft){
            e.changeState(e.runturnstate);
            return;
        }
        framecount++;
        if (framecount >= 2) {
            if (currentframe == currentframes.length -1  ) {
                e.changeState(e.walkstate);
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