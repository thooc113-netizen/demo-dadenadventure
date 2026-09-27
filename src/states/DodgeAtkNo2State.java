package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class DodgeAtkNo2State extends AirBorneState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public DodgeAtkNo2State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        this.yOffset = 25;
        currentfacing = e.facingleft;
        if(currentfacing)this.xOffset = -70;
        if(!currentfacing) this.xOffset = 0;
        e.verticalvelocity = -30;
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        if(currentframe <= 4){
            if(currentfacing)e.x -= 8;
            else e.x += 8;
        }
        e.verticalvelocity += e.gravitational_force;
        framecount++;
        if(currentframe > 4 ) e.y += e.verticalvelocity;
        if(currentframe >= 12 && e.wantToAtk() == true) nextatk = true;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true) {
                    e.changeState(e.atkstate);
                }
                else e.changeState(e.fallstate);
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