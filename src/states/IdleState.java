package states;
import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class IdleState extends GroundedState {
    BufferedImage[] idleframes;
    int framecount = 0;
    public int framewidth, frameheight;
    public IdleState(Entity entity , BufferedImage[] frames) {
        super(entity);
        idleframes = frames;
        framewidth = entity.width;
        frameheight = entity.height;
        this.slowness = (entity instanceof Playertest) ? 2 : 4;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        if (e.wantToMove() && e.abletotransition == true && e instanceof Playertest) {
            e.changeState(e.idletowalkstate);
            return;
        }

        framecount++;
        if (framecount >= slowness) {
            currentframe = (currentframe + 1) % idleframes.length;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return idleframes[currentframe];
    }
}
