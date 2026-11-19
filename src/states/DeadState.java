package states;

import entities.*;
import states.*;
import java.awt.Color;
import java.awt.image.BufferedImage;

import GameStates.PlayState;

public class DeadState extends GroundedState {
    private static BufferedImage[] cachedDeathVfxFrames;
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean facing;

    public DeadState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        facing = e.facingleft;
    }

    @Override
    public void enter() {
        if (this.e instanceof Playertest) e.gp.playSound(SoundURL.PLAYER_DEATH);
        currentframe = 0;
        framecount = 0;
        hitbox = null;
        e.hitlist.clear();
    }

    @Override
    public void update() {
        if (!e.active) return;
        e.facingleft = facing;
        e.verticalvelocity = 0;
        framecount++;
        if (framecount >= 4) {
            if (currentframe == currentframes.length - 1) {
                e.active = false;
                if ((e instanceof Enemy || e instanceof FlyingEnemy) && e.gp.smg.currentstate instanceof PlayState) {
                    PlayState ps = (PlayState) e.gp.smg.currentstate;
                    e.gp.playSound(SoundURL.ENEMY_DEATH);
                    Enemy.EnemyTier tier = (e instanceof Enemy en) ? en.tier : Enemy.EnemyTier.NORMAL;
                    DropItemGenerate.dropLoot(e.stats.level, tier, e.centerX, e.centerY, ps);
                    if (ps.player != null && ps.player.soul != null) {
                        ps.player.soul.spawnSoulFragments(e.centerX, e.centerY, e.stats.level, ps);
                    }

                    if (cachedDeathVfxFrames == null) {
                        cachedDeathVfxFrames = new GetImageClass().loadDarkVFX2();
                    }
                    BufferedImage[] deathVfxFrames = cachedDeathVfxFrames;
                    if (deathVfxFrames != null && deathVfxFrames.length > 0 && deathVfxFrames[0] != null) {
                        int vfxW = deathVfxFrames[0].getWidth() * e.scale;
                        int vfxH = deathVfxFrames[0].getHeight() * e.scale;
                        int drawX = e.centerX - vfxW / 2;
                        int drawY = e.y - vfxH;
                        VFXDraw deathVfx = new VFXDraw(0, 0, drawX, drawY, deathVfxFrames, e, e.gp);
                        deathVfx.speed = 3;
                        deathVfx.lit = true;
                        deathVfx.lightradius = 80;
                        deathVfx.color = new Color(160, 32, 240);
                        ps.vfxlist.add(deathVfx);
                    }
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