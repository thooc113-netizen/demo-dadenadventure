package states;

import entities.Entity;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class ActionState extends EnemyAtkNo1State {

    private int dashSpeed = 0;
    private int dashStartFrame = -1;
    private int dashEndFrame = -1;

    private int jumpVy = 0;
    private int jumpForwardSpeed = 0;
    private int jumpFrame = -1;
    private int jumpMoveEndFrame = -1;

    private int holdTicksTotal = 0;
    private int holdTicksRemaining = 0;
    private boolean isInvincible = false;

    private Runnable onCompleteCallback;
    private final Map<Integer, Runnable> frameCallbacks = new HashMap<>();
    private int lastTriggeredFrame = -1;
    private boolean completed = false;

    public ActionState(Entity e, BufferedImage[] frames, int[] activeHitFrames, float[] phaseDmgMulti,
                       int hitReach, int extraHeight, double slowness, float defaultDmgMulti) {
        super(e, frames, activeHitFrames, phaseDmgMulti, hitReach, extraHeight, slowness, defaultDmgMulti);
    }

    public ActionState(Entity e, BufferedImage[] frames, double slowness) {
        super(e, frames, new int[0], null, 0, 0, slowness, 0.0f);
    }

    public ActionState withDash(int dashSpeed, int startFrame, int endFrame) {
        this.dashSpeed = dashSpeed;
        this.dashStartFrame = startFrame;
        this.dashEndFrame = endFrame;
        return this;
    }

    public ActionState withJump(int jumpVy, int forwardSpeed, int jumpFrame, int moveEndFrame) {
        this.jumpVy = jumpVy;
        this.jumpForwardSpeed = forwardSpeed;
        this.jumpFrame = jumpFrame;
        this.jumpMoveEndFrame = moveEndFrame;
        return this;
    }

    public ActionState holdForTicks(int ticks) {
        this.holdTicksTotal = Math.max(0, ticks);
        return this;
    }

    public ActionState invincible(boolean inv) {
        this.isInvincible = inv;
        return this;
    }

    public ActionState knockback(int intensity) {
        this.knockbackintensity = intensity;
        return this;
    }

    public ActionState shake(int intensity, int time) {
        this.shakeintensity = intensity;
        this.shaketime = time;
        return this;
    }

    public ActionState onFrame(int frameIndex, Runnable action) {
        if (action != null) frameCallbacks.put(frameIndex, action);
        return this;
    }

    public ActionState onComplete(Runnable callback) {
        this.onCompleteCallback = callback;
        return this;
    }

    @Override
    public void enter() {
        super.enter();
        this.holdTicksRemaining = this.holdTicksTotal;
        this.lastTriggeredFrame = -1;
        this.completed = false;
    }

    @Override
    public void exit() {
        super.exit();
        if (!completed && onCompleteCallback != null) {
            completed = true;
            onCompleteCallback.run();
        }
    }

    @Override
    public void update() {
        if (isInvincible) {
            e.invinciblecounter = Math.max(e.invinciblecounter, 2);
        }

        if (currentframe != lastTriggeredFrame) {
            lastTriggeredFrame = currentframe;
            Runnable cb = frameCallbacks.get(currentframe);
            if (cb != null) cb.run();

            if (jumpFrame >= 0 && currentframe == jumpFrame) {
                e.verticalvelocity = jumpVy;
            }
        }

        if (dashSpeed > 0 && currentframe >= dashStartFrame && currentframe <= dashEndFrame) {
            int step = e.facingleft ? -dashSpeed : dashSpeed;
            e.x = e.checkHorizontalPrediction(e.x + step);
        }

        if (jumpFrame >= 0 && currentframe >= jumpFrame && currentframe <= jumpMoveEndFrame && jumpForwardSpeed > 0) {
            int step = e.facingleft ? -jumpForwardSpeed : jumpForwardSpeed;
            e.x = e.checkHorizontalPrediction(e.x + step);
        }

        if (holdTicksTotal > 0) {
            if (holdTicksRemaining > 0) {
                holdTicksRemaining--;
                framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
                if (framecount >= slowness) {
                    currentframe++;
                    framecount = 0;
                    if (currentframes != null && currentframe >= currentframes.length - 1) {
                        currentframe = 0;
                    }
                }
                return;
            } else {
                e.changeState(e.idlestate);
                return;
            }
        }

        super.update();
    }
}
