package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class RunStartState extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;

    public RunStartState(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 56;
        this.collisionHeight = 100;
        currentframes = frames;
        this.slowness = 4.0 / 3.0;
    }

    @Override
    public void enter() {
        if (e instanceof Playertest && e.gp != null) e.gp.playSound(SoundURL.RUN_START);
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        framecount++;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length - 1) {
                e.changeState(e.runstate);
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
