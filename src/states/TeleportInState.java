package states;

import entities.Entity;
import entities.Playertest;
import entities.SoundURL;
import java.awt.image.BufferedImage;

public class TeleportInState extends State {
    private final BufferedImage[] frames;
    private double framecount = 0;
    private boolean facing;
    private boolean finishedAbsorb = false;

    public TeleportInState(Entity e, BufferedImage[] frames) {
        super(e);
        this.frames = frames;
        this.slowness = 1.5;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        finishedAbsorb = false;
        facing = e.facingleft;
        this.slowness = 1.5;
        e.ableToMove = false;
        e.abletotransition = false;
        e.isinvincible = true;
        e.verticalvelocity = 0;
        e.knockbackVelocity = 0;
        if (e != null && e.gp != null) e.gp.playSound(SoundURL.PLAYER_TELEPORT_IN);
    }

    @Override
    public void update() {
        e.facingleft = facing;
        e.verticalvelocity = 0;
        e.knockbackVelocity = 0;

        if (finishedAbsorb || frames == null || frames.length == 0) {
            return;
        }

        framecount++;
        if (framecount >= slowness) {
            framecount -= slowness;
            if (currentframe >= frames.length - 1) {
                finishedAbsorb = true;
                if (e instanceof Playertest pt) {
                    pt.teleported = true;
                    if (pt.portal != null) {
                        pt.portal.triggerCollapseFromPlayer();
                    }
                }
            } else {
                currentframe++;
            }
        }
    }

    @Override
    public void exit() {
        e.ableToMove = true;
        e.abletotransition = true;
        e.isinvincible = false;
    }

    @Override
    public BufferedImage getCurrentFrame() {
        if (finishedAbsorb || frames == null || currentframe < 0 || currentframe >= frames.length) {
            return null;
        }
        return frames[currentframe];
    }
}
