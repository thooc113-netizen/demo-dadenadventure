package states;

import GameStates.PlayState;
import entities.Entity;
import entities.Projectile;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class EnemySpellAtkNo1State extends GroundedState {
    protected BufferedImage[] currentframes;
    protected BufferedImage[] projectileFrames;
    protected BufferedImage[] decayFrames;
    protected double framecount = 0;
    protected boolean currentfacing;

    public boolean[] castframes;
    public int spawnOffsetX;
    public int spawnOffsetY;
    public int projWidth = 48;
    public int projHeight = 48;
    public double projSpeed = 7.0;
    public int projDmgMulti = 100;
    public int projLife = 120;
    public Color projColor = Color.ORANGE;
    public double decayScale = 1.0;
    public int decayDelay = 4;
    public int projStunDuration = 0;
    public int projKnockback = 0;
    public int projShakeDuration = 0;
    public int projShakeIntensity = 0;

    protected int lastFiredFrame = -1;

    public EnemySpellAtkNo1State(Entity e, BufferedImage[] castFrames, BufferedImage[] projectileFrames,
    int castFrame, int spawnOffsetX, int spawnOffsetY,
    double projSpeed, double slowness) {
        this(e, castFrames, projectileFrames, null, new int[] { castFrame },
        spawnOffsetX, spawnOffsetY, 48, 48, projSpeed, 100, 120, Color.ORANGE, slowness);
    }

    public EnemySpellAtkNo1State(Entity e, BufferedImage[] castFrames, BufferedImage[] projectileFrames,
    int[] castFrameIndices, int spawnOffsetX, int spawnOffsetY,
    int projWidth, int projHeight, double projSpeed,
    int projDmgMulti, int projLife, Color projColor, double slowness) {
        this(e, castFrames, projectileFrames, null, castFrameIndices,
        spawnOffsetX, spawnOffsetY, projWidth, projHeight, projSpeed,
        projDmgMulti, projLife, projColor, slowness);
    }

    public EnemySpellAtkNo1State(Entity e, BufferedImage[] castFrames, BufferedImage[] projectileFrames,
    BufferedImage[] decayFrames, int[] castFrameIndices,
    int spawnOffsetX, int spawnOffsetY,
    int projWidth, int projHeight, double projSpeed,
    int projDmgMulti, int projLife, Color projColor, double slowness) {
        super(e);
        this.currentframes = castFrames;
        this.projectileFrames = projectileFrames;
        this.decayFrames = decayFrames;
        int len = (castFrames != null) ? castFrames.length : 0;
        this.castframes = buildFrameMask(len, castFrameIndices);
        this.spawnOffsetX = spawnOffsetX;
        this.spawnOffsetY = spawnOffsetY;
        this.projWidth = projWidth;
        this.projHeight = projHeight;
        this.projSpeed = projSpeed;
        this.projDmgMulti = projDmgMulti;
        this.projLife = projLife;
        this.projColor = (projColor != null) ? projColor : Color.ORANGE;
        this.slowness = slowness;
        this.dmgmulti = 1.0f;
    }

    protected static boolean[] buildFrameMask(int len, int[] indices) {
        boolean[] mask = new boolean[len];
        if (indices != null) {
            for (int idx : indices) {
                if (idx >= 0 && idx < len) {
                    mask[idx] = true;
                }
            }
        }
        return mask;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        hitbox = null;
        lastFiredFrame = -1;
        currentfacing = e.facingleft;
        e.hitlist.clear();
    }

    @Override
    public void exit() {
        hitbox = null;
        lastFiredFrame = -1;
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);

        if (currentframe != lastFiredFrame) {
            boolean fired = onCheckCastFrame(currentframe);
            if (fired) {
                lastFiredFrame = currentframe;
            }
        }

        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            framecount -= step;
            if (currentframes == null || currentframes.length == 0 || currentframe >= currentframes.length - 1) {
                e.changeState(e.idlestate);
                return;
            }
            currentframe++;
            if (currentframe != lastFiredFrame) {
                boolean fired = onCheckCastFrame(currentframe);
                if (fired) {
                    lastFiredFrame = currentframe;
                }
            }
        }
    }

    protected boolean onCheckCastFrame(int frame) {
        if (castframes != null && frame >= 0 && frame < castframes.length && castframes[frame]) {
            spawnProjectile(projectileFrames, decayFrames);
            return true;
        }
        return false;
    }

    protected void spawnProjectile(BufferedImage[] frames) {
        spawnProjectile(frames, decayFrames);
    }

    protected void spawnProjectile(BufferedImage[] frames, BufferedImage[] decay) {
        if (frames == null || e.gp == null || e.gp.smg == null || !(e.gp.smg.currentstate instanceof PlayState ps)) {
            return;
        }
        int sx = e.centerX + (e.facingleft ? -spawnOffsetX : spawnOffsetX) - projWidth / 2;
        int sy = e.centerY + spawnOffsetY - projHeight / 2;

        Projectile proj = new Projectile(sx, sy, projWidth, projHeight, projSpeed, e.facingleft, e, e.gp);
        proj.frames = frames;
        if (decay != null) {
            proj.decayframes = decay;
        }
        proj.dmgmulti = projDmgMulti;
        proj.life = projLife;
        proj.color = projColor;
        proj.decayDelay = decayDelay;
        proj.decayScale = decayScale;
        proj.stunDuration = projStunDuration;
        proj.knockbackPower = projKnockback;
        proj.shakeDuration = projShakeDuration;
        proj.shakeIntensity = projShakeIntensity;
        if (projShakeDuration > 0 && projShakeIntensity > 0 && e.gp != null) {
            e.gp.triggerCameraShake(Math.max(5, projShakeDuration / 2), Math.max(4, projShakeIntensity / 2), true, true);
        }
        ps.projectiles.add(proj);
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return (currentframes != null && currentframes.length > 0) ? currentframes[currentframe] : null;
    }
}
