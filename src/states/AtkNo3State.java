package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class AtkNo3State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;

    public AtkNo3State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if(e.facingleft) this.xOffset = -160;
        else this.xOffset = -25;
    }

    @Override
    public void update() {
        if(e.wantToBackDodge() == true && currentframe >= 13){
            e.changeState(e.backdodgestate);
        }
        framecount++;
        e.facingleft = currentfacing;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                e.changeState(e.idlestate);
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