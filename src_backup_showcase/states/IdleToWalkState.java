package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class IdleToWalkState extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;

    public IdleToWalkState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        this.slowness = 10.0 / 3.0;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        framecount++;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length - 1) {
                e.changeState(e.walkstate);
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
