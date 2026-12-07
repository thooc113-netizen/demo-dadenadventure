package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class RollLandingState extends GroundedState {
    BufferedImage[] currentframes;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;

    public RollLandingState(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 58;
        this.collisionHeight = 58;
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
        framecount++;
        if (framecount >= 1) {
            if (currentframe == currentframes.length - 1) {
                if (e.wantToRun()) e.changeState(e.runstate);
                else if (e.wantToMove()) e.changeState(e.walkstate);
                else e.changeState(e.idlestate);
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
