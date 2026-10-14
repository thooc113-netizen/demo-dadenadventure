package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class SlideState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    public SlideState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentfacing = e.facingleft;
        currentframe = 0;
        framecount = 0;
        if(e.facingleft)this.xOffset = -10;
        else this.xOffset = -60;
        e.gp.playSound(15);
    }

    @Override
    public void update(){
            e.facingleft = currentfacing;
            if(currentfacing) {
                if(currentframe <= 14)e.x -= 10;
                else e.x -= 3;
                xOffset = -10;
            }
            else {
            if(currentframe <= 14)e.x += 10;
            else e.x += 3;
            xOffset = -70;
            }
        framecount++;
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