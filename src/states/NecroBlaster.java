package states;

import entities.*;
import java.awt.image.BufferedImage;
import GameStates.PlayState;

public class NecroBlaster extends State {
    BufferedImage[] currentframes;
    double framecount = 0;
    boolean currentfacing;
    BufferedImage[] NecroFrames;
    boolean fired = false;

    public NecroBlaster(Entity e, BufferedImage[] frames, BufferedImage[] NecroFrames) {
        super(e);
        currentframes = frames;
        this.NecroFrames = NecroFrames;
        this.slowness = 1.5;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 6;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 5;
        this.shaketime = 6;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = false;
        this.selfKnockback = 5;
    }

    @Override
    public void enter() {
        this.staminaConsume = 10;
        currentframe = 0;
        framecount = 0;
        fired = false;
        currentfacing = e.facingleft;
        if (e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
        e.gp.playSound(SoundURL.NECRO_BALL);
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;

        if (!fired) {
            fired = true;
            e.knockbackVelocity = e.facingleft ? this.selfKnockback : -this.selfKnockback;
            int spawnX = e.facingleft ? (e.x - 60) : (e.x + e.width - 40);
            int spawnY = e.y - e.height;
            Projectile necroball = new NecroBall(spawnX, spawnY, 100, 100, 8, e.facingleft, e, e.gp);
            necroball.life = 100;
            if (e.gp.smg.currentstate instanceof PlayState) {
                ((PlayState) (e.gp.smg.currentstate)).projectiles.add(necroball);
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
