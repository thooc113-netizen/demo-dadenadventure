package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class AtkNo2State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;
    boolean finalatk;

    public AtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        nextatk = false;
        finalatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.yOffset = 0;
        if(e.facingleft) this.xOffset = -100;
        else this.xOffset = -25;
    }

    @Override
    public void update() {
        framecount++;
        if(currentframe <= 19  && currentframe >= 12  && e.wantToAtk() == true)nextatk = true;
        if(currentframe >= 19 && e.wantToAtk() == true) finalatk = true;
        e.facingleft = currentfacing;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true){
                    e.changeState(e.atkno12state);
                    return;
                }
                if(finalatk == true) {
                    e.changeState(e.atkno3state);
                    return;
                }
                e.changeState(e.idlestate);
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