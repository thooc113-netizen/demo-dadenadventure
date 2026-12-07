package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

import GameStates.PlayState;

public class DoubleJumpState extends AirBorneState {
    BufferedImage[] idleframes;
    int framecount = 0;

    public DoubleJumpState(Entity entity, BufferedImage[] frames) {
        super(entity);
        this.collisionWidth = 46;
        this.collisionHeight = 96;
        this.staminaConsume = 14;
        idleframes = frames;
    }

    @Override
    public void enter() {
        e.verticalvelocity = 0;
        currentframe = 0;
        framecount = 0;
        e.abletodoublejump = false;
        e.verticalvelocity = -e.jumpforce;
        VFXDraw smoke = new VFXDraw(0, 0, e.centerX, e.y - 30, e.jumpsmoke_fxFrames, e, e.gp);
        smoke.vfxscale = 1;
        ((PlayState) e.gp.smg.currentstate).vfxlist.add(smoke);
        e.gp.playSound(SoundURL.DOUBLE_JUMP);
    }

    @Override
    public void update() {
        super.update();

        framecount++;
        if (framecount >= 1) {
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
