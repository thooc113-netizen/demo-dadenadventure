package states;

import GameStates.PlayState;
import entities.*;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class EnumaElishState extends State {
    BufferedImage[] currentframes;
    double framecount = 0;
    boolean currentfacing;
    boolean abletouse;
    boolean fired = false;

    public EnumaElishState(Entity e, BufferedImage[] frames) {
        super(e);
        this.currentframes = frames;
        this.slowness = 1.5;
        this.dmgmulti = 2.20f;
        this.knockbackintensity = 10;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 4;
        this.shaketime = 8;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 4;
    }

    @Override
    public void enter() {
        this.staminaConsume = 25;
        if (e instanceof Playertest p && p.soul != null) {
            abletouse = p.soul.consumeAndLunge(0.0, 30, new Color(255, 70, 70));
        } else {
            abletouse = true;
        }
        currentframe = 0;
        framecount = 0;
        fired = false;

        if (e.gp != null && e.gp.mouseHandler != null) {
            int mouseWorldX = e.gp.mouseHandler.mouseX + e.gp.cameraX;
            e.facingleft = (mouseWorldX < e.centerX);
        }
        currentfacing = e.facingleft;
        this.xOffset = 0;
        if (abletouse && e.gp != null) {
            e.gp.playSound(entities.SoundURL.VOICE_ULT_EA);
            if (e.gp.bgmPlayer != null) e.gp.bgmPlayer.duckToZero(450);
        }
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;

        if (!fired) {
            fired = true;
            e.knockbackVelocity = e.facingleft ? this.selfKnockback : -this.selfKnockback;

            int muzzleX = e.facingleft ? (e.centerX - 180) : (e.centerX + 180);
            int muzzleY = e.y - 84;

            if (abletouse && e.gp != null && e.gp.smg != null && e.gp.smg.currentstate instanceof PlayState ps) {
                EnumaElishBeam beam = new EnumaElishBeam(muzzleX, muzzleY, e.facingleft, e, e.gp);
                beam.setBaseStats(Math.round(this.dmgmulti * 100), 99);
                ps.projectiles.add(beam);
                e.gp.playSound(SoundURL.ULT_CAST_SURGE);
            }
        }

        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            if (currentframe >= currentframes.length - 1) {
                if (!fired && abletouse && e.gp != null && e.gp.bgmPlayer != null) {
                    e.gp.bgmPlayer.restoreFromDuck(800);
                }
                xOffset = 0;
                e.changeState(e.idlestate);
                return;
            }
            currentframe++;
            framecount -= step;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
