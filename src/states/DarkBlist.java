package states;

import entities.*;
import java.awt.image.BufferedImage;
import GameStates.PlayState;

public class DarkBlist extends State {
    BufferedImage[] currentframes;
    double framecount = 0;
    boolean currentfacing;
    BufferedImage[] darkBlisterFrames;
    boolean abletouse;
    boolean fired = false;

    public DarkBlist(Entity e, BufferedImage[] frames, BufferedImage[] darkBlisterFrames) {
        super(e);
        currentframes = frames;
        this.darkBlisterFrames = darkBlisterFrames;
        this.slowness = 1.5;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 7;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 6;
        this.shaketime = 7;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 6;
    }

    @Override
    public void enter() {
        this.staminaConsume = 10;
        if (e instanceof Playertest p && p.soul != null) {
            abletouse = p.soul.consumeAndLunge(0.0, 28, new java.awt.Color(165, 55, 255));
        }
        currentframe = 0;
        framecount = 0;
        fired = false;
        currentfacing = e.facingleft;
        if (e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;

        if (!fired) {
            fired = true;
            e.knockbackVelocity = e.facingleft ? this.selfKnockback : -this.selfKnockback;
            int spawnX = e.facingleft ? (e.x - 60) : (e.x + e.width - 40);
            int spawnY = e.y - e.height;
            if (abletouse) {
                Projectile darkblister = new DarkBlister(spawnX, spawnY, 100, 100, 8, e.facingleft, e, e.gp);
                darkblister.life = 100;
                if (e.gp.smg.currentstate instanceof PlayState) {
                    ((PlayState) (e.gp.smg.currentstate)).projectiles.add(darkblister);
                    e.gp.playSound(SoundURL.SPELL_DARK_BLIST);
                }
            }
        }

        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        double step = Math.max(0.1, slowness);
        while (framecount >= step) {
            if (currentframe >= currentframes.length - 1) {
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
