package states;
import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class WalkToIdleState extends GroundedState {
    BufferedImage[] currentframes;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;

    public WalkToIdleState(Entity e , BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        currentframe = currentframes.length - 1;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        framecount++;
        if (e.wantToMove() && e.abletotransition) {
            e.changeState(e.walkstate);
            return;
        }
        if (framecount >= 2) {
            if (currentframe == 0) {
                if (e instanceof Playertest p) p.vx = 0;
                e.changeState(e.idlestate);
                return;
            }
            currentframe--;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
