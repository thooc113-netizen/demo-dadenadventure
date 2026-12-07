package states;

import NPC.Portal;
import entities.Entity;
import entities.Playertest;
import entities.SoundURL;
import java.awt.image.BufferedImage;

public class TeleportOutState extends State {
    private final BufferedImage[] frames;
    private double framecount = 0;
    private boolean facing;
    private boolean waitingForPortalAppear = false;

    public TeleportOutState(Entity e, BufferedImage[] frames) {
        super(e);
        this.frames = frames;
        this.slowness = 1.5;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        facing = e.facingleft;
        this.slowness = 1.5;
        e.ableToMove = false;
        e.abletotransition = false;
        e.isinvincible = true;
        e.verticalvelocity = 0;
        e.knockbackVelocity = 0;

        waitingForPortalAppear = (e instanceof Playertest pt
        && pt.portal != null
        && pt.portal.getState() == Portal.PortalState.APPEAR);
        if (!waitingForPortalAppear && e != null && e.gp != null) e.gp.playSound(SoundURL.PLAYER_TELEPORT_OUT);
    }

    @Override
    public void update() {
        e.facingleft = facing;
        e.verticalvelocity = 0;
        e.knockbackVelocity = 0;

        if (waitingForPortalAppear) {
            if (e instanceof Playertest pt
            && pt.portal != null
            && pt.portal.getState() == Portal.PortalState.APPEAR
            && !pt.portal.isfinished) {
                return;
            }
            waitingForPortalAppear = false;
            if (e != null && e.gp != null) e.gp.playSound(SoundURL.PLAYER_TELEPORT_OUT);
        }

        if (frames == null || frames.length == 0) {
            finishTeleportOut();
            return;
        }

        framecount++;
        if (framecount >= slowness) {
            framecount -= slowness;
            if (currentframe >= frames.length - 1) {
                finishTeleportOut();
            } else {
                currentframe++;
            }
        }
    }

    private void finishTeleportOut() {
        if (e instanceof Playertest pt && pt.portal != null) {
            pt.portal.triggerCollapseFromPlayer();
            pt.portal = null;
        }
        e.changeState(e.idlestate);
    }

    @Override
    public void exit() {
        e.ableToMove = true;
        e.abletotransition = true;
        e.isinvincible = false;
    }

    @Override
    public BufferedImage getCurrentFrame() {
        if (waitingForPortalAppear || frames == null || currentframe < 0 || currentframe >= frames.length) {
            return null;
        }
        return frames[currentframe];
    }
}
