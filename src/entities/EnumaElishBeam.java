package entities;

import GameStates.PlayState;
import entities.Particle.ThermalType;
import entities.Particle.particletype;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import main.gamepanel;

public class EnumaElishBeam extends Projectile {
    public enum Phase {
        CAST,
        BEAM_OVERRIDE,
        DECAY
    }

    public static final int FRAME_W = 440;
    public static final int FRAME_H = 180;
    public static final int GUN_BACK_X = 21;
    public static final int MUZZLE_X = 232;
    public static final int MUZZLE_Y = 90;

    public static final int ANIME_BEAM_W = 880;
    public static final int ANIME_BEAM_H = 540;
    public static final int ANIME_MUZZLE_X = 304;
    public static final int ANIME_MUZZLE_Y = 270;
    private static final int BARREL_SLICE_X1 = 620;
    private static final int BARREL_SLICE_X2 = 860;
    private static final int BEAM_EXTEND_PX = 2000;

    private static final int MEGA_SWELL_IDX = 38;
    private static final int MEGA_LOOP_START = 46;
    private static final int MEGA_LOOP_END = 56;
    private static final int BEAM_DISSOLVE_START = 61;

    private static final int CAST_DELAY = 2;
    private static final int BEAM_DELAY = 1;
    private static final int DECAY_DELAY = 2;

    public static final double BEAM_DRAW_SCALE = 3.0;
    public static final double GUN_SCALE_RATIO = 2.0 / 3.0;
    public static final double ANIME_BEAM_SCALE = 1.25;

    public Phase phase = Phase.CAST;
    private BufferedImage[] castFrames;
    private BufferedImage[] beamFrames;
    private BufferedImage[] gunOverrideFrames;
    private int gunTick = 0;
    private int megaLoopsRemaining = 20;

    private double gunRecoilOffset = 0.0;
    private int tremorY = 0;

    private int baseDmgMulti = 260;
    private int basePierce = 99;
    private int lastDamagePulseKey = -1;

    public EnumaElishBeam(int muzzleX, int muzzleY, boolean facingleft, Entity owner, gamepanel gp) {
        super(muzzleX, muzzleY, 600, 180, 0.0, facingleft, owner, gp);

        this.vx = 0.0;
        this.vy = 0.0;
        this.dmgmulti = 260;
        this.pierce = 99;
        this.frameDelay = CAST_DELAY;
        this.decayDelay = DECAY_DELAY;
        this.life = 1000;
        this.color = new Color(255, 55, 55);
        this.lit = true;
        this.element = Element.FIRE;
        this.lightradius = 280;

        this.baseDmgMulti = Math.max(1, this.dmgmulti);
        this.basePierce = Math.max(1, this.pierce);
        this.phase = Phase.CAST;
        this.frames = this.castFrames;
        this.frameIndex = 0;
        this.frameTimer = 0;
        syncHitbox();
    }

    public void setBaseStats(int dmgPercent, int pierceCount) {
        this.baseDmgMulti = Math.max(1, dmgPercent);
        this.basePierce = Math.max(1, pierceCount);
        this.dmgmulti = this.baseDmgMulti;
        this.pierce = this.basePierce;
    }

    @Override
    public void loadFrames() {
        this.castFrames = imageLoader.loadEnumaElishCast();
        this.beamFrames = imageLoader.loadEnumaElishBeam();
        this.gunOverrideFrames = imageLoader.loadEnumaElishGunOverride();
        this.frames = this.castFrames;
    }

    @Override
    public void loadDecay() {
        this.decayframes = imageLoader.loadEnumaElishDecay();
    }

    private double getMegaYMultiplier() {
        if (frameIndex < 40) return 1.0;
        if (frameIndex < BEAM_DISSOLVE_START) return 1.0;
        return 1.15;
    }

    @Override
    public void syncHitbox() {
        double bScale = ANIME_BEAM_SCALE * scale;
        double yMult = getMegaYMultiplier();
        int scaledW = Math.max(1, (int) Math.round((ANIME_BEAM_W - ANIME_MUZZLE_X) * bScale) + BEAM_EXTEND_PX);
        int baseH = (frameIndex >= MEGA_SWELL_IDX) ? 280 : 110;
        int scaledH = Math.max(1, (int) Math.round(baseH * bScale * yMult));
        hitbox.x = facingleft ? (int) Math.round(x) - scaledW : (int) Math.round(x);
        hitbox.y = (int) Math.round(y) - scaledH / 2;
        hitbox.width = scaledW;
        hitbox.height = scaledH;
    }

    private void spawnBackBlastImpulse(int count, double speedScale, boolean heavy) {
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return;
        double gunScale = BEAM_DRAW_SCALE * GUN_SCALE_RATIO * scale;
        int gunLen = (int) Math.round((MUZZLE_X - GUN_BACK_X) * gunScale);
        int backX = facingleft ? (int) Math.round(x) + gunLen : (int) Math.round(x) - gunLen;
        int backDir = facingleft ? 1 : -1;

        for (int i = 0; i < count; i++) {
            double spreadY = (Math.random() - 0.5) * (heavy ? 12.0 : 7.0);
            double pvx = backDir * (7.0 + Math.random() * 11.0) * speedScale;
            double pvy = spreadY;
            double py = this.y + (Math.random() - 0.5) * (heavy ? 54 : 28);
            Color c = (i % 3 == 0) ? new Color(255, 240, 210) : ((i % 2 == 0) ? new Color(255, 65, 65) : new Color(255, 195, 70));
            Particle p = new Particle(backX, py, pvx, pvy, 18 + (int) (Math.random() * 16), c, gp);
            p.particlesize = heavy ? (3 + (int) (Math.random() * 4)) : (2 + (int) (Math.random() * 3));
            p.gravity = false;
            p.collision = false;
            p.type = particletype.SPARK;
            p.thermalType = ThermalType.FIRE_SPARK;
            ps.particlelist.add(p);
        }
    }

    @Override
    public void triggerDecay() {
        if (decaying) return;
        this.phase = Phase.DECAY;
        stopEnumaSound(SoundURL.ENUMA_MEGA_BEAM);
        stopEnumaSound(SoundURL.ENUMA_THIN_BEAM);
        playEnumaSound(SoundURL.ENUMA_DECAY, -1);
        super.triggerDecay();
        this.decayIndex = 14;
    }

    private void playEnumaSound(int slot, int fallbackSlot) {
        if (gp == null) return;
        if (gp.clipCache != null && slot >= 0 && slot < gp.clipCache.length) {
            if (gp.clipCache[slot] == null && gp.soundsource != null && gp.soundsource.soundURL[slot] != null) {
                try {
                    javax.sound.sampled.AudioInputStream ais = javax.sound.sampled.AudioSystem.getAudioInputStream(gp.soundsource.soundURL[slot]);
                    javax.sound.sampled.Clip clip = javax.sound.sampled.AudioSystem.getClip();
                    clip.open(ais);
                    gp.clipCache[slot] = clip;
                } catch (Exception ignored) {}
            }
            if (gp.clipCache[slot] != null) {
                gp.playSound(slot);
                return;
            }
        }
        if (fallbackSlot >= 0) {
            gp.playSound(fallbackSlot);
        }
    }

    private void stopEnumaSound(int slot) {
        if (gp != null && gp.clipCache != null && slot >= 0 && slot < gp.clipCache.length && gp.clipCache[slot] != null) {
            try {
                if (gp.clipCache[slot].isRunning()) {
                    gp.clipCache[slot].stop();
                }
            } catch (Exception ignored) {}
        }
    }

    private void startBeamPhase() {
        this.phase = Phase.BEAM_OVERRIDE;
        this.frames = this.beamFrames;
        this.frameIndex = 0;
        this.frameTimer = 0;
        this.gunTick = 0;
        this.megaLoopsRemaining = 20;
        this.lastDamagePulseKey = -1;
        if (beamFrames == null || beamFrames.length == 0) {
            triggerDecay();
            return;
        }

        playEnumaSound(SoundURL.ENUMA_THIN_BEAM, SoundURL.LIGHT_SHOOT);
        this.gunRecoilOffset = 22.0;
        spawnBackBlastImpulse(28, 1.25, false);
        applyBeamDamagePulse(0);
        if (gp != null) {
            gp.cameraX += facingleft ? 105 : -105;
            gp.triggerCameraShake(16, 11, true, true);
        }
    }

    private void applyBeamDamagePulse(int idx) {
        int pulseKey = -1;
        double ratio = 0.10;
        if (idx >= 0 && idx < 30 && idx % 6 == 0) {
            pulseKey = idx;
            ratio = 0.10;
        } else if (idx == MEGA_SWELL_IDX) {
            pulseKey = 1000;
            ratio = 0.22;
            playEnumaSound(SoundURL.ENUMA_MEGA_BEAM, SoundURL.DARKBLISTER_HIT);
            this.gunRecoilOffset = 34.0;
            spawnBackBlastImpulse(46, 1.65, true);
            if (gp != null) {
                gp.cameraX += facingleft ? 145 : -145;
            }
        } else if (idx > MEGA_SWELL_IDX && idx < BEAM_DISSOLVE_START && idx % 3 == 0) {
            pulseKey = 2000 + megaLoopsRemaining * 100 + idx;
            ratio = 0.11;
            if (idx % 6 == 0) {
                this.gunRecoilOffset = Math.max(this.gunRecoilOffset, 16.0);
                spawnBackBlastImpulse(10, 1.25, true);
            }
        } else if (idx == 59) {
            pulseKey = 9999;
            ratio = 0.24;
        }

        if (pulseKey != -1 && pulseKey != lastDamagePulseKey) {
            lastDamagePulseKey = pulseKey;
            hitlist.clear();
            pierce = basePierce;
            dmgmulti = Math.max(1, (int) Math.round(baseDmgMulti * ratio));
            if (gp != null && idx > 0) {
                gp.triggerCameraShake(idx == MEGA_SWELL_IDX ? 24 : 12, idx == MEGA_SWELL_IDX ? 12 : 6, true, true);
            }
        }
    }

    @Override
    public void update() {
        if (!active) return;

        vx = 0.0;
        vy = 0.0;
        syncHitbox();

        gunRecoilOffset *= 0.86;
        if (phase == Phase.BEAM_OVERRIDE && frameIndex < BEAM_DISSOLVE_START) {
            tremorY = (int) Math.round((Math.random() - 0.5) * (frameIndex >= MEGA_SWELL_IDX ? 6.0 : 3.0));
        } else {
            tremorY = 0;
        }

        if (decaying || phase == Phase.DECAY) {
            if (decayframes == null || decayframes.length == 0) {
                active = false;
                if (gp != null && gp.bgmPlayer != null) gp.bgmPlayer.restoreFromDuck(800);
                return;
            }
            if (++decayTimer >= decayDelay) {
                decayTimer = 0;
                gunTick++;
                decayIndex++;
                if (decayIndex >= decayframes.length) {
                    active = false;
                    if (gp != null && gp.bgmPlayer != null) gp.bgmPlayer.restoreFromDuck(800);
                }
            }
            return;
        }

        if (phase == Phase.CAST) {
            if (castFrames == null || castFrames.length == 0) {
                startBeamPhase();
                return;
            }
            if (++frameTimer >= CAST_DELAY) {
                frameTimer = 0;
                frameIndex++;

                if (gp != null) {
                    boolean inTransition = (frameIndex >= 100 && frameIndex <= 127)
                    || (frameIndex >= 158 && frameIndex <= 185)
                    || (frameIndex >= 206 && frameIndex <= 233);
                    if (inTransition && frameIndex % 6 == 0) {
                        gp.triggerCameraShake(5, 4, true, true);
                    }
                    if (frameIndex == 1) {
                        playEnumaSound(SoundURL.ENUMA_CONVERGE, SoundURL.LIGHTBARRET_CHARGE);
                    } else if (frameIndex == 18) {
                        playEnumaSound(SoundURL.ENUMA_SPIN_MECH, SoundURL.LIGHTBARRET_CHARGE);
                    } else if (frameIndex == 100) {
                        playEnumaSound(SoundURL.ENUMA_UNSEAL_1, SoundURL.LIGHTBARRET_CHARGE);
                    } else if (frameIndex == 158) {
                        playEnumaSound(SoundURL.ENUMA_UNSEAL_2, SoundURL.LIGHTBARRET_CHARGE);
                    } else if (frameIndex == 206) {
                        playEnumaSound(SoundURL.ENUMA_UNSEAL_3, SoundURL.LIGHTBARRET_CHARGE);
                    } else if (frameIndex == 234) {
                        playEnumaSound(SoundURL.ENUMA_CHARGE, SoundURL.VASAVI_CAST);
                    }
                    if (frameIndex == 114 || frameIndex == 172 || frameIndex == 220) {
                        gp.triggerCameraShake(8, 6, true, true);
                    }
                }
                if (frameIndex >= castFrames.length) {
                    startBeamPhase();
                }
            }
            return;
        }

        if (beamFrames == null || beamFrames.length == 0) {
            triggerDecay();
            return;
        }
        if (++frameTimer >= BEAM_DELAY) {
            frameTimer = 0;
            if (frameIndex % 2 == 0) gunTick++;

            if (gp != null && frameIndex < BEAM_DISSOLVE_START && frameIndex % 4 == 0) {
                boolean isMega = frameIndex >= MEGA_SWELL_IDX;
                gp.triggerCameraShake(6, isMega ? 8 : 4, true, true);
            }
            if (frameIndex == MEGA_LOOP_END && megaLoopsRemaining > 0) {
                megaLoopsRemaining--;
                frameIndex = MEGA_LOOP_START;
            } else {
                frameIndex++;
            }
            if (frameIndex >= beamFrames.length) {
                triggerDecay();
                return;
            }
            applyBeamDamagePulse(frameIndex);
        }
    }

    @Override
    public boolean canHit(Entity target) {
        return active
        && phase == Phase.BEAM_OVERRIDE
        && !decaying
        && frameIndex < BEAM_DISSOLVE_START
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
            target.generateSparkPartical(18, target.centerX, target.centerY, this.facingleft, 14, false, new Color(255, 65, 65));
            target.knockbackVelocity = this.facingleft ? -10 : 10;
        }
    }

    private void drawGunOnly(Graphics2D g2, BufferedImage gunImg, int screenMuzzleX, int screenMuzzleY, double gunScale) {
        if (gunImg == null) return;
        int gW = (int) Math.round(FRAME_W * gunScale);
        int gH = (int) Math.round(FRAME_H * gunScale);
        int gMuzX = (int) Math.round(MUZZLE_X * gunScale);
        int gMuzY = (int) Math.round(MUZZLE_Y * gunScale);
        int recoilShift = (int) Math.round(gunRecoilOffset) * (facingleft ? 1 : -1);
        int drawY = screenMuzzleY - gMuzY + tremorY;
        if (facingleft) {
            int gx = screenMuzzleX + gMuzX + recoilShift;
            g2.drawImage(gunImg, gx, drawY, gx - gW, drawY + gH, 0, 0, FRAME_W, FRAME_H, null);
        } else {
            int gx = screenMuzzleX - gMuzX + recoilShift;
            g2.drawImage(gunImg, gx, drawY, gx + gW, drawY + gH, 0, 0, FRAME_W, FRAME_H, null);
        }
    }

    @Override
    public void draw(Graphics g) {
        if (!active || gp == null) return;

        double gunScale = BEAM_DRAW_SCALE * GUN_SCALE_RATIO * scale;
        int screenMuzzleX = (int) Math.round(x) - gp.cameraX;
        int screenMuzzleY = (int) Math.round(y) - gp.cameraY;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        if (phase == Phase.CAST) {
            BufferedImage img = (castFrames != null && frameIndex >= 0 && frameIndex < castFrames.length) ? castFrames[frameIndex] : null;
            drawGunOnly(g2, img, screenMuzzleX, screenMuzzleY, gunScale);
            g2.dispose();
            return;
        }

        if (decaying || phase == Phase.DECAY) {
            BufferedImage img = (decayframes != null && decayIndex >= 0 && decayIndex < decayframes.length) ? decayframes[decayIndex] : null;
            drawGunOnly(g2, img, screenMuzzleX, screenMuzzleY, gunScale);
            g2.dispose();
            return;
        }

        if (gunOverrideFrames != null && gunOverrideFrames.length > 0) {
            BufferedImage gunImg = gunOverrideFrames[gunTick % gunOverrideFrames.length];
            drawGunOnly(g2, gunImg, screenMuzzleX, screenMuzzleY, gunScale);
        }

        BufferedImage beamImg = (beamFrames != null && frameIndex >= 0 && frameIndex < beamFrames.length) ? beamFrames[frameIndex] : null;
        if (beamImg != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double bScale = ANIME_BEAM_SCALE * scale;
            double yMult = getMegaYMultiplier();
            int bW = (int) Math.round(ANIME_BEAM_W * bScale);
            int bH = (int) Math.round(ANIME_BEAM_H * bScale * yMult);
            int bMuzX = (int) Math.round(ANIME_MUZZLE_X * bScale);
            int bMuzY = (int) Math.round(ANIME_MUZZLE_Y * bScale * yMult);
            int beamDrawY = screenMuzzleY - bMuzY + tremorY;

            if (facingleft) {
                int drawRight = screenMuzzleX + bMuzX;
                int drawLeft = drawRight - bW;
                g2.drawImage(beamImg, drawRight, beamDrawY, drawLeft, beamDrawY + bH, 0, 0, ANIME_BEAM_W, ANIME_BEAM_H, null);
                if (frameIndex < BEAM_DISSOLVE_START) {
                    g2.drawImage(beamImg, drawLeft, beamDrawY, drawLeft - BEAM_EXTEND_PX, beamDrawY + bH, BARREL_SLICE_X2, 0, BARREL_SLICE_X1, ANIME_BEAM_H, null);
                }
            } else {
                int drawLeft = screenMuzzleX - bMuzX;
                int drawRight = drawLeft + bW;
                g2.drawImage(beamImg, drawLeft, beamDrawY, drawRight, beamDrawY + bH, 0, 0, ANIME_BEAM_W, ANIME_BEAM_H, null);
                if (frameIndex < BEAM_DISSOLVE_START) {
                    g2.drawImage(beamImg, drawRight, beamDrawY, drawRight + BEAM_EXTEND_PX, beamDrawY + bH, BARREL_SLICE_X1, 0, BARREL_SLICE_X2, ANIME_BEAM_H, null);
                }
            }
        }
        g2.dispose();
    }
}
