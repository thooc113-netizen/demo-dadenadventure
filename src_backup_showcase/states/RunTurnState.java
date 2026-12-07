package states;

import entities.*;
import java.awt.image.BufferedImage;

public class RunTurnState extends GroundedState {
    BufferedImage[] currentframes;
    int framecount = 0;
    boolean currentfacing;

    public RunTurnState(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 56;
        this.collisionHeight = 100;
        currentframes = frames;
    }

    private void syncFinalFacing() {
        e.finalfacing = e.flip ? !e.facingleft : e.facingleft;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if (e != null && e.gp != null) e.gp.playSound(SoundURL.SKID);

        e.facingleft = !currentfacing;
        syncFinalFacing();
    }

    @Override
    public void update() {
        e.facingleft = !currentfacing;
        syncFinalFacing();

        if (e instanceof Playertest p) {
            int half = Math.max(1, currentframes.length / 2);
            if (currentframe < half) {
                p.applyHorizontalVelocity(0, 1.8);
            } else {
                double dir = currentfacing ? -1 : 1;
                p.applyHorizontalVelocity(dir * e.runspeed * 0.7 * p.stats.mobility, 1.4);
            }
        }

        framecount++;
        if (framecount >= 1) {
            if (currentframe == currentframes.length - 1) {
                e.abletorun = true;
                e.facingleft = currentfacing;

                syncFinalFacing();
                e.changeState(e.runstate);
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
