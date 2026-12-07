package states;

import GameStates.PlayState;
import entities.*;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class ThunderCastState extends State {
    BufferedImage[] currentframes;
    double framecount = 0;
    boolean currentfacing;
    boolean abletouse;
    boolean fired = false;

    public ThunderCastState(Entity e, BufferedImage[] frames) {
        super(e);
        this.currentframes = frames;
        this.slowness = 1.4;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 8;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 6;
        this.shaketime = 6;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
        this.selfKnockback = 5;
    }

    @Override
    public void enter() {
        this.staminaConsume = 10;
        this.abletouse = true;
        if (e instanceof Playertest p && p.soul != null) {
            abletouse = p.soul.consumeAndLunge(0.0, 26, new Color(110, 215, 255));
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
            int spawnX = e.facingleft ? (e.x - 50) : (e.x + e.width - 30);
            int spawnY = e.y - e.height;
            if (abletouse && e.gp != null && e.gp.smg != null && e.gp.smg.currentstate instanceof PlayState ps) {
                Projectile bolt = new ThunderBoltProjectile(spawnX, spawnY, 96, 96, 10, e.facingleft, e, e.gp);
                bolt.life = 100;
                ps.projectiles.add(bolt);
                e.gp.playSound(SoundURL.SPELL_THUNDER_CAST);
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
