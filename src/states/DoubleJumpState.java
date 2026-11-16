package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

import GameStates.PlayState;

public class DoubleJumpState extends AirBorneState {
    BufferedImage[] idleframes;
    int currentframe = 0;
    int framecount = 0;

    public DoubleJumpState(Entity entity, BufferedImage[] frames) {
        super(entity);
        idleframes = frames;
    }

    @Override
    public void enter() {
        if (e instanceof Playertest) e.gp.keyHandler.jump = false;
        e.verticalvelocity = 0;
        currentframe = 0;
        framecount = 0;
        e.abletodoublejump = false;
        e.verticalvelocity = -e.jumpforce;
        VFXDraw smoke =  new VFXDraw(-10 , -70 , e.x , e.y , e.jumpsmoke_fxFrames , e , e.gp);
        smoke.vfxscale = 2;
        ((PlayState) e.gp.smg.currentstate).vfxlist.add(smoke);
        e.gp.playSound(8);
    }

    @Override
    public void update() {
        super.update();

        framecount++;
        if (framecount >= 2) {
            if (currentframe == idleframes.length - 1) {
                e.changeState(e.fallstate);
                return;
            }
            currentframe++;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return idleframes[currentframe];
    }
}