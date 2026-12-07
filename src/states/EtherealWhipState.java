package states;

import GameStates.PlayState;
import entities.*;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class EtherealWhipState extends State {
    BufferedImage[] currentframes;
    double framecount = 0;
    boolean currentfacing;
    boolean abletouse;
    boolean fired = false;

    public EtherealWhipState(Entity e, BufferedImage[] frames) {
        super(e);
        this.currentframes = frames;
        this.slowness = 1.5;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 8;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 3;
        this.shaketime = 7;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 4;
    }

    @Override
    public void enter() {
        this.staminaConsume = 20;
        if (e instanceof Playertest p && p.soul != null) {
            abletouse = p.soul.consumeAndLunge(0.0, 28, new Color(255, 215, 75));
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
            e.gp.playSound(entities.SoundURL.VOICE_ULT_WHIP);
            if (e.gp.bgmPlayer != null) e.gp.bgmPlayer.duckToZero(450);
        }
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;

        if (!fired) {
            fired = true;
            e.knockbackVelocity = e.facingleft ? this.selfKnockback : -this.selfKnockback;

            int spawnX = e.facingleft ? (e.x - 140) : (e.x + e.width + 140);
            int spawnY = e.y + e.height;
            if (e.gp != null && e.gp.mouseHandler != null) {
                spawnX = e.gp.mouseHandler.mouseX + e.gp.cameraX;
                spawnY = e.gp.mouseHandler.mouseY + e.gp.cameraY;
            }

            if (abletouse && e.gp != null && e.gp.smg != null && e.gp.smg.currentstate instanceof PlayState ps) {
                Projectile whip = new EtherealWhip(spawnX, spawnY, e.facingleft, e, e.gp);
                ps.projectiles.add(whip);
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
