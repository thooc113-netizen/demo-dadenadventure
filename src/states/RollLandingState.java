package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class RollLandingState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;

    public RollLandingState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentframe = 0;
        e.gp.playSound(SoundURL.JUMP_LAND);
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        e.ableToMove();
        framecount++;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                e.changeState(e.runstate);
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