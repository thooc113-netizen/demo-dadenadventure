package states;

import entities.Entity;
import java.awt.image.BufferedImage;

public class EnemyAtkNo1State extends GroundedState {
    protected BufferedImage[] currentframes;
    protected double framecount = 0;
    protected boolean currentfacing;
    public boolean[] hitframes;
    public float[] frameDmgMulti;
    public int hitReach;
    public int extraHeight;
    private boolean wasHitFrame = false;

    public EnemyAtkNo1State(Entity e, BufferedImage[] frames) {
        this(e, frames, 3, Math.max(3, frames.length - 3), 75, 0, 4.0, 1.0f);
    }

    public EnemyAtkNo1State(Entity e, BufferedImage[] frames, int hitStartFrame, int hitEndFrame,
    int hitReach, int extraHeight, double slowness, float dmgMulti) {
        super(e);
        this.currentframes = frames;
        this.hitframes = new boolean[frames != null ? frames.length : 0];
        for (int i = Math.max(0, hitStartFrame); i <= Math.min(this.hitframes.length - 1, hitEndFrame); i++) {
            this.hitframes[i] = true;
        }
        this.hitReach = hitReach;
        this.extraHeight = extraHeight;
        this.slowness = slowness;
        this.dmgmulti = dmgMulti;
        this.knockbackintensity = 5;
        this.shakeintensity = 4;
        this.shaketime = 5;
        this.abletoshakehorizontally = true;
    }

    public EnemyAtkNo1State(Entity e, BufferedImage[] frames, int[] activeHitFrames, float[] phaseDmgMulti,
    int hitReach, int extraHeight, double slowness, float defaultDmgMulti) {
        super(e);
        this.currentframes = frames;
        int len = (frames != null) ? frames.length : 0;
        this.hitframes = new boolean[len];
        if (activeHitFrames != null) {
            for (int idx : activeHitFrames) {
                if (idx >= 0 && idx < len) {
                    this.hitframes[idx] = true;
                }
            }
        }
        this.frameDmgMulti = phaseDmgMulti;
        this.hitReach = hitReach;
        this.extraHeight = extraHeight;
        this.slowness = slowness;
        this.dmgmulti = defaultDmgMulti;
        this.knockbackintensity = 5;
        this.shakeintensity = 4;
        this.shaketime = 5;
        this.abletoshakehorizontally = true;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        hitbox = null;
        wasHitFrame = false;
        currentfacing = e.facingleft;
        e.hitlist.clear();
    }

    @Override
    public void exit() {
        hitbox = null;
        wasHitFrame = false;
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);

        boolean isHitFrame = (hitframes != null && currentframe < hitframes.length && hitframes[currentframe]);
        if (isHitFrame) {
            if (!wasHitFrame) {
                e.hitlist.clear();
            }
            if (frameDmgMulti != null && currentframe < frameDmgMulti.length && frameDmgMulti[currentframe] > 0f) {
                this.dmgmulti = frameDmgMulti[currentframe];
            }
            createSymmetricHitbox(hitReach, extraHeight);
        } else {
            hitbox = null;
        }
        wasHitFrame = isHitFrame;

        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            framecount -= step;
            if (currentframe >= currentframes.length - 1) {
                hitbox = null;
                e.changeState(e.idlestate);
                return;
            }
            currentframe++;
            if (!wasHitFrame && hitframes != null && currentframe < hitframes.length && hitframes[currentframe]) {
                e.hitlist.clear();
                if (frameDmgMulti != null && currentframe < frameDmgMulti.length && frameDmgMulti[currentframe] > 0f) {
                    this.dmgmulti = frameDmgMulti[currentframe];
                }
                createSymmetricHitbox(hitReach, extraHeight);
                wasHitFrame = true;
            }
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return (currentframes != null && currentframes.length > 0) ? currentframes[currentframe] : null;
    }
}
