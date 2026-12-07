package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class HitState extends GroundedState {
    BufferedImage[] currentframes;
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
        if (e != null && e.gp != null) {
            if (e.gp.smg != null && e.gp.smg.currentstate instanceof GameStates.PlayState && e.collisionbox != null) {
                int cx = e.collisionbox.x + e.collisionbox.width / 2;
                int cy = e.collisionbox.y + e.collisionbox.height / 2;
                e.generateSparkPartical(8, cx, cy, e.facingleft, 18, e.fleshnotsolid);
            }
            if (e instanceof Playertest) e.gp.playSound(SoundURL.PLAYER_HURT);
            else if (e instanceof Bat) e.gp.playSound(SoundURL.BAT_HURT);
            else if (e instanceof Bush) e.gp.playSound(SoundURL.BUSH_HURT);
            else if (e instanceof Dummy) e.gp.playSound(SoundURL.DUMMY_HIT);
            else if (e instanceof Golem) e.gp.playSound(SoundURL.GOLEM_HURT);
            else if (e instanceof Imp) e.gp.playSound(SoundURL.IMP_HURT);
            else if (e instanceof Mushroom) e.gp.playSound(SoundURL.MUSHROOM_HURT);
            else if (e instanceof PoisonSkull) e.gp.playSound(SoundURL.POISONSKULL_HURT);
            else if (e instanceof Rat) e.gp.playSound(SoundURL.RAT_HURT);
            else if (e instanceof Slime) e.gp.playSound(SoundURL.SLIME_HURT);
            else if (e instanceof ShadowDemon) e.gp.playSound(SoundURL.SHADOW_DEMON_HURT);
            else if (e instanceof SpearKnight) e.gp.playSound(SoundURL.SPEAR_KNIGHT_HURT);
            else if (e instanceof Djuac2) e.gp.playSound(SoundURL.DJUAC2_HURT);
            else if (e instanceof Broco) e.gp.playSound(SoundURL.BROCO_HURT);
            else if (e instanceof Wraith) e.gp.playSound(SoundURL.WRAITH_HURT);
            else if (e instanceof SilverWolf) e.gp.playSound(SoundURL.WOLF_HURT);
            else if (e instanceof TheEye) e.gp.playSound(SoundURL.EYE_HURT);
        }
    }

    @Override
    public void update() {
        super.update();
        if (e != null && !e.knockedup && !e.isGrounded()) {
            if (e.verticalvelocity < 50) {
                e.verticalvelocity += e.gravitational_force;
            }
            e.y += e.verticalvelocity;
            if (e.isGrounded() && e.verticalvelocity >= 0) {
                e.verticalvelocity = 0;
            }
        }
        framecount++;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length-1) {
                if (e != null && !e.isGrounded() && e.fallstate != null) {
                    e.changeState(e.fallstate);
                } else {
                    e.changeState(e.idlestate);
                }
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
