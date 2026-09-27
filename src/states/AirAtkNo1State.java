package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class AirAtkNo1State extends AirBorneState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public AirAtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if(e.facingleft) this.xOffset = -100;
    }

    @Override
    public void update() {
        framecount++;
        e.facingleft = currentfacing;
        if(currentframe >= 5 && e.wantToAtk() == true) nextatk = true;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true) e.changeState(e.dodgeatkno2state);
                else e.changeState(e.fallstate);
                xOffset = 0;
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