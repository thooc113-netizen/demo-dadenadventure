package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class SlideState extends GroundedState {
    BufferedImage[] currentframes;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;

    public SlideState(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 58;
        this.collisionHeight = 58;
        this.staminaConsume = 16;
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentfacing = e.facingleft;
        currentframe = 0;
        framecount = 0;
        if (e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
        e.gp.playSound(SoundURL.SLIDE);
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        if (currentfacing) {
            if (currentframe <= 29) e.x -= 10;
            else e.x -= 3;
            xOffset = 0;
        } else {
            if (currentframe <= 29) e.x += 10;
            else e.x += 3;
            xOffset = 0;
        }
        framecount++;
        if (framecount >= 1) {
            if (currentframe == currentframes.length - 1) {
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
