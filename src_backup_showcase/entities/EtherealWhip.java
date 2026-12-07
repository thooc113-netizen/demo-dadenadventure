package entities;

import GameStates.PlayState;
import tiles.TileManager;
import entities.Particle.ThermalType;
import entities.Particle.particletype;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class EtherealWhip extends Projectile {
    public enum Phase {
        CAST,
        LAUNCH
    }

    public Phase phase = Phase.CAST;
    private BufferedImage[] castFrames;
    private BufferedImage[] launchFrames;

    private final double drawScale = 2.0;
    private static final int FRAME_W = 192;
    private static final int FRAME_H = 272;
    private static final int GROUND_ANCHOR_Y = 244;

    private final double vyAccel = 3.2;
    private final double maxVy = 54.0;
    private boolean impactTriggered = false;
    private boolean castSoundPlayed = false;

    private int baseDmgMulti = 165;
    private int basePierce = 4;
    private int currentDmgPhase = 0;

    public EtherealWhip(int spawnX, int spawnY, boolean facingleft, Entity owner, gamepanel gp) {
        super(
        spawnX,
        resolveSafeSpawnY(spawnX, spawnY, owner, gp),
        140,
        180,
        0.0,
        facingleft,
        owner,
        gp
        );

        this.vx = 0.0;
        this.vy = 0.0;

        this.dmgmulti = 165;
        this.pierce = 4;
        this.frameDelay = 2;
        this.decayDelay = 2;
        this.life = 240;
        this.color = new Color(255, 215, 75);
        this.element = Element.HOLY;
        this.lit = true;
        this.lightradius = 180;

        if (owner instanceof Playertest plr && plr.smng != null) {
            Skill.ActiveSkill sk = plr.smng.skillDatabase.get(3);
            if (sk != null) {
                this.dmgmulti = sk.syncedDmgPercent;
                this.pierce = sk.syncedPierce;
            }
        }

        this.baseDmgMulti = Math.max(1, this.dmgmulti);
        this.basePierce = Math.max(1, this.pierce);
        this.currentDmgPhase = 0;
        this.dmgmulti = Math.max(1, (int) Math.round(this.baseDmgMulti * 0.20));

        this.hitbox = new Rectangle((int) Math.round(x) - width / 2, (int) Math.round(y) - height, width, height);
        this.phase = Phase.CAST;
        this.frames = this.castFrames;
        this.frameIndex = 0;
        this.frameTimer = 0;
    }

    private static boolean isSolidTile(TileManager tm, int r, int c) {
        if (tm == null || tm.mapLayers == null || tm.tile == null) return false;
        if (r < 0 || r >= tm.maxWorldRow || c < 0 || c >= tm.maxWorldCol) return false;
        int gid = tm.mapLayers[2][r][c];
        return gid > 0 && gid < tm.tile.length && tm.tile[gid] != null && tm.tile[gid].collision;
    }

    private static int resolveSafeSpawnY(int spawnX, int spawnY, Entity owner, gamepanel gp) {
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return spawnY;
        TileManager tm = ps.tmg;
        if (tm == null || tm.mapLayers == null || tm.tile == null) return spawnY;
        int ts = tm.tilesize;
        int col = Math.max(0, Math.min(tm.maxWorldCol - 1, spawnX / ts));
        int row = Math.max(0, Math.min(tm.maxWorldRow - 1, spawnY / ts));

        if (isSolidTile(tm, row, col)) {
            int r = row;
            while (r > 0 && isSolidTile(tm, r - 1, col)) {
                r--;
            }
            int surfaceY = r * ts;
            return Math.max(16, Math.min(spawnY, surfaceY - 64));
        }

        int minSearchRow = (owner != null) ? Math.max(0, (owner.y / ts) - 6) : 0;
        for (int r = row; r >= minSearchRow; r--) {
            if (isSolidTile(tm, r, col)) {
                int topSolid = r;
                while (topSolid > 0 && isSolidTile(tm, topSolid - 1, col)) {
                    topSolid--;
                }
                int surfaceY = topSolid * ts;
                return Math.max(16, Math.min(spawnY, surfaceY - 64));
            }
        }

        int nextRow = Math.min(tm.maxWorldRow - 1, (spawnY + 12) / ts);
        if (isSolidTile(tm, nextRow, col)) {
            int surfaceY = nextRow * ts;
            return Math.max(16, Math.min(spawnY, surfaceY - 64));
        }

        return spawnY;
    }

    private void snapToGroundSurface(double prevY) {
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return;
        TileManager tm = ps.tmg;
        if (tm == null || tm.mapLayers == null || tm.tile == null) return;
        int ts = tm.tilesize;

        int leftCol = Math.max(0, hitbox.x / ts);
        int rightCol = Math.min(tm.maxWorldCol - 1, (hitbox.x + hitbox.width - 1) / ts);
        int startRow = Math.max(0, (int) Math.floor(prevY / ts));
        int endRow = Math.min(tm.maxWorldRow - 1, (hitbox.y + hitbox.height - 1) / ts);

        for (int r = startRow; r <= endRow; r++) {
            for (int c = leftCol; c <= rightCol; c++) {
                if (isSolidTile(tm, r, c)) {
                    this.y = r * ts;
                    syncHitbox();
                    return;
                }
            }
        }
    }

    @Override
    public void loadFrames() {
        this.castFrames = imageLoader.loadEtherealWhipCast();
        this.launchFrames = imageLoader.loadEtherealWhipLaunch();
        this.frames = this.castFrames;
    }

    @Override
    public void loadDecay() {
        this.decayframes = imageLoader.loadEtherealWhipDecay();
    }

    @Override
    public void syncHitbox() {
        int scaledW = Math.max(1, (int) Math.round(width * scale));
        int scaledH = Math.max(1, (int) Math.round(height * scale));
        hitbox.x = (int) Math.round(x) - scaledW / 2;
        hitbox.y = (int) Math.round(y) - scaledH;
        hitbox.width = scaledW;
        hitbox.height = scaledH;
    }

    private void playVasaviSound(int slot, int fallbackSlot) {
        if (gp == null) return;
        if (gp.clipCache != null && slot >= 0 && slot < gp.clipCache.length && gp.clipCache[slot] != null) {
            gp.playSound(slot);
        } else {
            System.err.println("[Vasavi SFX] Chua load duoc slot " + slot + " (hay Clean/Rebuild project de copy res/sfx/*.wav vao bin/sfx/)");
            if (fallbackSlot >= 0) {
                gp.playSound(fallbackSlot);
            }
        }
    }

    @Override
    public void triggerDecay() {
        if (decaying) return;
        if (!impactTriggered && gp != null) {
            impactTriggered = true;
            playVasaviSound(SoundURL.VASAVI_IMPACT, SoundURL.DARKBLISTER_HIT);
            gp.triggerCameraShake(12, 6, true, true);
            spawnGroundImpactParticles();
        }
        super.triggerDecay();
    }

    private void spawnGroundImpactParticles() {
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return;
        for (int i = 0; i < 18; i++) {
            double px = this.x + (Math.random() * 44 - 22);
            double py = this.y - 6 + (Math.random() * 12 - 6);
            double pvx = (Math.random() * 10 - 5);
            double pvy = -(2.0 + Math.random() * 7.0);
            Color c = (i % 2 == 0) ? new Color(255, 225, 110) : new Color(255, 165, 35);
            Particle p = new Particle(px, py, pvx, pvy, 35 + (int) (Math.random() * 25), c, gp);
            p.particlesize = 2;
            p.gravity = true;
            p.collision = true;
            p.type = particletype.SPARK;
            p.thermalType = ThermalType.FIRE_SPARK;
            ps.particlelist.add(p);
        }

        Color[] rockColors = {
            new Color(192, 148, 115),
            new Color(137, 76, 43),
            new Color(96, 44, 44),
            new Color(68, 42, 36)
        };
        for (int i = 0; i < 12; i++) {
            double px = this.x + (Math.random() * 52 - 26);
            double py = this.y - 4 - Math.random() * 8;
            double pvx = (Math.random() * 11.0 - 5.5);
            double pvy = -(4.5 + Math.random() * 8.5);
            Color rc = rockColors[i % rockColors.length];
            Particle rock = new Particle(px, py, pvx, pvy, 45 + (int) (Math.random() * 30), rc, gp);
            rock.particlesize = 4 + (int) (Math.random() * 5);
            rock.gravity = true;
            rock.collision = true;
            rock.type = particletype.BLOCK;
            rock.thermalType = ThermalType.NONE;
            ps.particlelist.add(rock);
        }
    }

    private void startLaunchPhase() {
        this.phase = Phase.LAUNCH;
        this.frames = this.launchFrames;
        this.frameIndex = 0;
        this.frameTimer = 0;
        this.vx = 0.0;
        this.vy = 22.0;

        double prevY = Math.max(0.0, this.y - 108.0 * drawScale * scale);
        this.y = prevY + this.vy;
        syncHitbox();
        if (checkTileCollision()) {
            snapToGroundSurface(prevY);
            triggerDecay();
        }
    }

    @Override
    public void update() {
        if (!active) return;

        if (decaying) {
            if (decayframes == null || decayframes.length == 0) {
                active = false;
                if (gp != null && gp.bgmPlayer != null) gp.bgmPlayer.restoreFromDuck(800);
                return;
            }
            int curDelay = (decayIndex == 0 || decayIndex == 17 || decayIndex == 28) ? (decayDelay + 3) : decayDelay;
            if (++decayTimer >= curDelay) {
                decayTimer = 0;
                decayIndex++;
                if (decayIndex >= decayframes.length) {
                    active = false;
                    if (gp != null && gp.bgmPlayer != null) gp.bgmPlayer.restoreFromDuck(800);
                } else {
                    updateDecayDamagePhase();
                    if (gp != null) {
                        if (decayIndex == 5) {
                            playVasaviSound(SoundURL.VASAVI_BOLT_1, SoundURL.LIGHTBARRET_IMPACT);
                            gp.triggerCameraShake(6, 3, true, true);
                        } else if (decayIndex == 10) {
                            gp.triggerCameraShake(6, 3, true, true);
                        } else if (decayIndex == 11) {
                            playVasaviSound(SoundURL.VASAVI_BOLT_2, SoundURL.LIGHTBARRET_IMPACT);
                        } else if (decayIndex == 17) {
                            playVasaviSound(SoundURL.VASAVI_ORB_HIT, SoundURL.SLAM_SFX);
                            gp.triggerCameraShake(10, 5, true, true);
                        } else if (decayIndex == 21 || decayIndex == 24 || decayIndex == 27) {
                            gp.triggerCameraShake(5, 3, true, true);
                        } else if (decayIndex == 28) {
                            playVasaviSound(SoundURL.VASAVI_PILLAR_EXPLODE, SoundURL.DARKBLISTER_HIT);
                            gp.triggerCameraShake(16, 7, true, true);
                        } else if (decayIndex == 35) {
                            playVasaviSound(SoundURL.VASAVI_CLIMAX_BOLT, SoundURL.LIGHTBARRET_IMPACT);
                            gp.triggerCameraShake(8, 3, true, true);
                        }
                    }
                }
            }
            return;
        }

        if (phase == Phase.CAST) {
            vx = 0.0;
            vy = 0.0;
            syncHitbox();
            if (!castSoundPlayed && gp != null) {
                castSoundPlayed = true;
                playVasaviSound(SoundURL.VASAVI_CAST, SoundURL.LIGHTBARRET_CHARGE);
            }
            if (castFrames == null || castFrames.length == 0) {
                startLaunchPhase();
                return;
            }
            if (++frameTimer >= frameDelay) {
                frameTimer = 0;
                frameIndex++;
                if (frameIndex == 14 && gp != null) {
                    playVasaviSound(SoundURL.VASAVI_LAUNCH, SoundURL.LIGHT_SHOOT);
                }
                if (frameIndex >= castFrames.length) {
                    startLaunchPhase();
                }
            }
            return;
        }

        double prevY = y;
        vx = 0.0;
        vy = Math.min(64.0, vy * 1.25 + 3.0);
        x += vx;
        y += vy;
        syncHitbox();

        if (checkTileCollision()) {
            snapToGroundSurface(prevY);
            triggerDecay();
            return;
        }
        if (--life <= 0) {
            triggerDecay();
            return;
        }

        if (launchFrames != null && launchFrames.length > 0) {
            if (frameIndex < launchFrames.length - 1) {
                frameIndex++;
            } else if (launchFrames.length >= 4) {
                frameIndex = launchFrames.length - 4 + ((frameIndex + 1) % 4);
            }
        }
    }

    private void updateDecayDamagePhase() {
        int nextPhase = currentDmgPhase;
        double ratio = 0.20;
        if (decayIndex >= 28 && decayIndex <= 42) {
            nextPhase = 4;
            ratio = 0.35;
        } else if (decayIndex >= 17 && decayIndex < 28) {
            nextPhase = 3;
            ratio = 0.15;
        } else if (decayIndex >= 11 && decayIndex < 17) {
            nextPhase = 2;
            ratio = 0.15;
        } else if (decayIndex >= 5 && decayIndex < 11) {
            nextPhase = 1;
            ratio = 0.15;
        }
        if (nextPhase != currentDmgPhase) {
            currentDmgPhase = nextPhase;
            hitlist.clear();
            pierce = basePierce;
            dmgmulti = Math.max(1, (int) Math.round(baseDmgMulti * ratio));
        }
    }

    @Override
    public boolean canHit(Entity target) {
        boolean inHitPhase = (!decaying && phase == Phase.LAUNCH)
        || (decaying && decayIndex >= 0 && decayIndex <= 42);
        return active
        && inHitPhase
        && pierce > 0
        && target != owner
        && target != null
        && target.active
        && target.collisionbox != null
        && target.currentstate != target.deadstate
        && !(target instanceof DropItem)
        && !hitlist.contains(target);
    }

    @Override
    public void onHit(Entity target) {
        hitlist.add(target);
        pierce--;

        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            BufferedImage[] hitVfx = imageLoader.loadHitVFX2();
            if (hitVfx != null && hitVfx.length > 0 && hitVfx[0] != null) {
                VFXDraw vfx = new VFXDraw(0, 0, target.centerX, target.centerY, hitVfx, target, gp);
                vfx.vfxscale = 1.15;
                vfx.speed = 2.4;
                vfx.ignoreEntityScale = true;
                vfx.enterfacingleft = this.facingleft;
                vfx.followentity = true;
                ps.forevfx.add(vfx);
            }
        }

        if (target != null) {
            target.generateSparkPartical(24, target.centerX, target.centerY, this.facingleft, 15, false, new Color(255, 215, 75));
            target.knockbackVelocity = this.facingleft ? -8 : 8;
        }
        if (gp != null) {
            gp.triggerCameraShake(6, 3, true, true);
        }
    }

    @Override
    public void draw(Graphics g) {
        if (!active || gp == null) return;

        BufferedImage img = null;
        if (decaying) {
            if (decayframes != null && decayIndex >= 0 && decayIndex < decayframes.length) {
                img = decayframes[decayIndex];
            }
        } else if (phase == Phase.CAST) {
            if (castFrames != null && frameIndex >= 0 && frameIndex < castFrames.length) {
                img = castFrames[frameIndex];
            }
        } else {
            if (launchFrames != null && frameIndex >= 0 && frameIndex < launchFrames.length) {
                img = launchFrames[frameIndex];
            }
        }

        if (img == null) return;

        double effectiveScale = drawScale * scale;
        int drawW = (int) Math.round(FRAME_W * effectiveScale);
        int drawH = (int) Math.round(FRAME_H * effectiveScale);
        int screenX = (int) Math.round(x) - drawW / 2 - gp.cameraX;
        int screenY = (int) Math.round(y) - (int) Math.round(GROUND_ANCHOR_Y * effectiveScale) - gp.cameraY;

        if (facingleft) {
            g.drawImage(img, screenX + drawW, screenY, -drawW, drawH, null);
        } else {
            g.drawImage(img, screenX, screenY, drawW, drawH, null);
        }
    }
}
