package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class HitState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;

    public HitState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        if (e instanceof Playertest && e.gp != null) {
            e.gp.playSound(SoundURL.PLAYER_HURT);
        }
    }

    @Override
    public void update() {
        framecount++;
        if (framecount >= slowness) {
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