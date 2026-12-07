package states;

import entities.*;
import states.*;
import java.awt.Color;
import java.awt.image.BufferedImage;

import GameStates.PlayState;

public class DeadState extends GroundedState {
    BufferedImage[] currentframes;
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
        if (this.e != null && e.gp != null) {
            if (this.e instanceof Playertest) e.gp.playSound(SoundURL.PLAYER_DEATH);
            else if (this.e instanceof Bat) e.gp.playSound(SoundURL.BAT_DEATH);
            else if (this.e instanceof Bush) e.gp.playSound(SoundURL.BUSH_DEATH);
            else if (this.e instanceof Dummy) e.gp.playSound(SoundURL.DUMMY_BREAK);
            else if (this.e instanceof Golem) e.gp.playSound(SoundURL.GOLEM_DEATH);
            else if (this.e instanceof Imp) e.gp.playSound(SoundURL.IMP_DEATH);
            else if (this.e instanceof Mushroom) e.gp.playSound(SoundURL.MUSHROOM_DEATH);
            else if (this.e instanceof PoisonSkull) e.gp.playSound(SoundURL.POISONSKULL_DEATH);
            else if (this.e instanceof Rat) e.gp.playSound(SoundURL.RAT_DEATH);
            else if (this.e instanceof Slime) e.gp.playSound(SoundURL.SLIME_DEATH);
            else if (this.e instanceof TheEye) e.gp.playSound(SoundURL.EYE_DEATH);
            else if (this.e instanceof ShadowDemon) e.gp.playSound(SoundURL.SHADOW_DEMON_DEATH);
            else if (this.e instanceof SpearKnight) e.gp.playSound(SoundURL.SPEAR_KNIGHT_DEATH);
            else if (this.e instanceof Djuac2) e.gp.playSound(SoundURL.DJUAC2_DEATH);
            else if (this.e instanceof Broco) e.gp.playSound(SoundURL.BROCO_DEATH);
            else if (this.e instanceof Wraith) e.gp.playSound(SoundURL.WRAITH_DEATH);
            else if (this.e instanceof SilverWolf) e.gp.playSound(SoundURL.WOLF_DEATH);
        }
        if (e instanceof Playertest && e.gp != null && e.gp.smg != null && e.gp.smg.currentstate instanceof PlayState ps) {
            Map.Map respawnMap = resolveBiomeRespawnMap(ps);
            ps.changeMapWithTransition(respawnMap, respawnMap.spawnX, respawnMap.spawnY);
        }
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        e.facingleft = facing;
        e.verticalvelocity = 0;
        framecount++;
        int thresh = (this.e instanceof Playertest) ? 2 : 4;
        if (framecount >= thresh) {
            if (currentframe == currentframes.length - 1) {
                if (this.e instanceof Playertest && e.gp != null && e.gp.smg != null && e.gp.smg.currentstate instanceof PlayState ps) {
                    e.active = true;
                    e.stats.hp = e.stats.basemaxhp;
                    e.stats.energyshield = e.stats.maxenergyshield;
                    e.stats.stamina = e.stats.basestamina;
                    e.verticalvelocity = 0;
                    e.knockbackVelocity = 0;
                    e.hitlist.clear();
                    if (e.statusmng != null) {
                        e.statusmng.clearAll();
                    }
                    if (e.idlestate != null) {
                        e.changeState(e.idlestate);
                    }

                    return;
                }
                e.active = false;
                if (!(this.e instanceof Playertest) && e.gp.smg.currentstate instanceof PlayState) {
                    PlayState ps = (PlayState) e.gp.smg.currentstate;
                    if (!(this.e instanceof Bat || this.e instanceof Bush || this.e instanceof Dummy
                    || this.e instanceof Golem || this.e instanceof Imp || this.e instanceof Mushroom
                    || this.e instanceof PoisonSkull || this.e instanceof Rat || this.e instanceof Slime
                    || this.e instanceof TheEye || this.e instanceof ShadowDemon || this.e instanceof SpearKnight
                    || this.e instanceof Djuac2 || this.e instanceof Broco || this.e instanceof Wraith
                    || this.e instanceof SilverWolf)) {
                        e.gp.playSound(SoundURL.ENEMY_DEATH);
                    }
                    Enemy.EnemyTier tier = (e instanceof Enemy en) ? en.tier : Enemy.EnemyTier.NORMAL;
                    DropItemGenerate.dropLoot(e.stats.level, tier, e.centerX, e.centerY, ps);
                    if (ps.player != null && ps.player.soul != null) {
                        ps.player.soul.spawnSoulFragments(e.centerX, e.centerY, e.stats.level, ps);
                    }

                    GetImageClass imageLoader = new GetImageClass();
                    BufferedImage[] deathVfxFrames = imageLoader.loadDarkVFX2();
                    if (deathVfxFrames != null && deathVfxFrames.length > 0 && deathVfxFrames[0] != null) {
                        VFXDraw deathVfx = new VFXDraw(0, 0, e.centerX, e.centerY, deathVfxFrames, e, e.gp);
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

    private Map.Map resolveBiomeRespawnMap(PlayState ps) {
        if (ps != null && ps.currentmap != null) {
            String cls = ps.currentmap.getClass().getSimpleName();
            if (cls.startsWith("Sporewood")) {
                return new Map.SporewoodSpawnMap(ps, e.gp);
            }
            if (cls.startsWith("RockyPass")) {
                return new Map.RockyPassSpawnMap(ps, e.gp);
            }
            if (cls.startsWith("SunsetValley")) {
                return new Map.SunsetValleySpawnMap(ps, e.gp);
            }
        }
        return new Map.TrainingGroundMap(ps, e.gp);
    }
}
