package states;

import java.awt.image.BufferedImage;

import entities.*;

public class MimicAwakeState extends GroundedState {

    private final BufferedImage[] openingFrames;
    private final BufferedImage[] transformFrames;
    private final int frameDelay;
    private final Runnable onComplete;

    private int currentframe = 0;
    private int framecount = 0;
    private boolean transforming = false;
    private boolean finished = false;

    public MimicAwakeState(Entity e, BufferedImage[] openingFrames, BufferedImage[] transformFrames,
            int frameDelay, Runnable onComplete) {
        super(e);
        this.openingFrames = openingFrames;
        this.transformFrames = transformFrames;
        this.frameDelay = frameDelay;
        this.onComplete = onComplete;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        transforming = false;
        finished = false;
    }

    @Override
    public void update() {
        if (finished)
            return;

        if (!transforming) {
            if (openingFrames == null || openingFrames.length == 0) {
                transforming = true;
                currentframe = 0;
                framecount = 0;
                return;
            }
            framecount++;
            if (framecount < frameDelay)
                return;
            framecount = 0;
            if (currentframe < openingFrames.length - 1) {
                currentframe++;
            } else {
                transforming = true;
                currentframe = 0;
            }
            return;
        }

        if (transformFrames == null || transformFrames.length == 0) {
            complete();
            return;
        }
        framecount++;
        if (framecount < frameDelay)
            return;
        framecount = 0;
        if (currentframe < transformFrames.length - 1) {
            currentframe++;
        } else {
            complete();
        }
    }

    private void complete() {
        if (finished)
            return;
        finished = true;
        if (onComplete != null)
            onComplete.run();
    }

    @Override
    public BufferedImage getCurrentFrame() {
        if (!transforming) {
            if (openingFrames != null && openingFrames.length > 0)
                return openingFrames[Math.min(currentframe, openingFrames.length - 1)];
            if (transformFrames != null && transformFrames.length > 0)
                return transformFrames[0];
        } else if (transformFrames != null && transformFrames.length > 0) {
            return transformFrames[Math.min(currentframe, transformFrames.length - 1)];
        }
        return null;
    }

}
