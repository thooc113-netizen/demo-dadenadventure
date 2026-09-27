package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class RunTurnState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;

    public RunTurnState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
    }

    @Override
    public void update() {
        e.facingleft = !currentfacing;
        framecount++;
        if (framecount >= 2) {
            if (currentframe == currentframes.length - 1) {
                e.abletorun = true;
                e.facingleft = currentfacing;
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