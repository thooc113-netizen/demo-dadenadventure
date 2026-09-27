package states;
import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class FallState extends AirBorneState {
    BufferedImage[] idleframes;
    int currentframe = 0;
    int framecount = 0;
    public FallState(Entity entity , BufferedImage[] frames) {
        super(entity);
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
        if (framecount >= 4) { 
            currentframe = (currentframe+1)%idleframes.length;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return idleframes[currentframe];
    }
}