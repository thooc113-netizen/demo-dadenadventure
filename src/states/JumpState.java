package states;
import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class JumpState extends AirBorneState {
    BufferedImage[] idleframes;
    int currentframe = 0;
    int framecount = 0;
    public JumpState(Entity entity , BufferedImage[] frames) {
        super(entity);
        idleframes = frames;
    }

    @Override
    public void enter() {
        if (e instanceof Playertest) e.gp.keyHandler.jump = false;
        currentframe = 0;
        framecount = 0;
        e.verticalvelocity = -e.jumpforce;
        e.gp.playSound(SoundURL.JUMP);
    }

    @Override
    public void update() {
        super.update(); 

        framecount++;
        if (framecount >= 2) { 
            if(currentframe == idleframes.length-1 || e.verticalvelocity ==   0 ) e.changeState(e.fallstate);
            currentframe++;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return idleframes[currentframe];
    }
}