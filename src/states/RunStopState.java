package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class RunStopState extends GroundedState {
    BufferedImage[] currentframes;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    public RunStopState(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 56;
        this.collisionHeight = 100;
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
        if (framecount >= 1) {
            if (currentframe == currentframes.length - 1) {
                if (e.wantToMove()) {
                    e.changeState(e.walkstate);
                } else {
                    if (e instanceof Playertest p) p.vx = 0;
                    e.changeState(e.idlestate);
                }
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
