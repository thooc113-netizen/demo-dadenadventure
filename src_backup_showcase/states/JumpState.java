package states;
import GameStates.PlayState;
import entities.*;
import java.awt.image.BufferedImage;

public class JumpState extends AirBorneState {
    BufferedImage[] idleframes;
    int framecount = 0;
    public JumpState(Entity entity , BufferedImage[] frames) {
        super(entity);
        this.collisionWidth = 46;
        this.collisionHeight = 96;
        idleframes = frames;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        e.coyoteTimer = 0;
        e.verticalvelocity = -e.jumpforce;
        e.gp.playSound(SoundURL.JUMP);
        spawnFootDust();
    }

    private void spawnFootDust() {
        if (e == null || e.gp == null || e.gp.smg == null || !(e.gp.smg.currentstate instanceof PlayState ps)) return;
        BufferedImage[] dustFrames = new GetImageClass().loadJumpParticle();
        if (dustFrames == null || dustFrames.length == 0 || dustFrames[0] == null) return;
        int footX = (e.collisionbox != null) ? (e.collisionbox.x + e.collisionbox.width / 2) : e.centerX;
        int footY = (e.collisionbox != null) ? (e.collisionbox.y + e.collisionbox.height) : (e.y + e.height);
        VFXDraw dust = new VFXDraw(0, 24, footX, footY, dustFrames, e, e.gp);
        dust.ignoreEntityScale = true;
        dust.vfxscale = 1.0;
        dust.drawScale = 1.0;
        dust.anchorBottom = true;
        dust.speed = 1.0;
        ps.vfxlist.add(dust);
    }

    @Override
    public void update() {
        super.update();
        if(e.currentstate != this) return;
        framecount++;
        if (framecount >= 1) {
            if(currentframe == idleframes.length-1 || e.verticalvelocity == 0) e.changeState(e.fallstate);
            currentframe++;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return idleframes[currentframe];
    }
}
