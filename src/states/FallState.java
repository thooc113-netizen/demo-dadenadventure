package states;
import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class FallState extends AirBorneState {
    BufferedImage[] idleframes;
    int framecount = 0;
    public FallState(Entity entity , BufferedImage[] frames) {
        super(entity);
        this.collisionWidth = 46;
        this.collisionHeight = 96;
        idleframes = frames;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        super.update();
        framecount++;
        int thresh = (e instanceof Playertest) ? 2 : 4;
        if (framecount >= thresh) {
            currentframe = (currentframe+1)%idleframes.length;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return idleframes[currentframe];
    }
}
