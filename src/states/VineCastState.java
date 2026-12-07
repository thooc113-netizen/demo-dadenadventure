package states;

import GameStates.PlayState;
import entities.*;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class VineCastState extends State {
    BufferedImage[] currentframes;
    double framecount = 0;
    boolean currentfacing;
    boolean abletouse;
    boolean fired = false;

    public VineCastState(Entity e, BufferedImage[] frames) {
        super(e);
        this.currentframes = frames;
        this.slowness = 1.4;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 9;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 5;
        this.shaketime = 5;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 2;
    }

    @Override
    public void enter() {
        this.staminaConsume = 10;
        this.abletouse = true;
        if (e instanceof Playertest p && p.soul != null) {
            abletouse = p.soul.consumeAndLunge(0.0, 18, new Color(110, 235, 90));
        }
        currentframe = 0;
        framecount = 0;
        fired = false;
        currentfacing = e.facingleft;
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;

        if (!fired) {
            fired = true;
            e.knockbackVelocity = e.facingleft ? this.selfKnockback : -this.selfKnockback;
            if (abletouse && e.gp != null && e.gp.smg != null && e.gp.smg.currentstate instanceof PlayState ps) {
                Projectile vine = new VineWhipProjectile(e.centerX, e.centerY, 328, 168, 0.0, e.facingleft, e, e.gp);
                ps.projectiles.add(vine);
                e.gp.playSound(SoundURL.SPELL_DARK_BLIST);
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
