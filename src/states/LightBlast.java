package states;

import entities.*;
import java.awt.image.BufferedImage;
import GameStates.PlayState;

public class LightBlast extends State {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    boolean currentfacing;
    BufferedImage[] NecroFrames;

    public LightBlast(Entity e, BufferedImage[] frames, BufferedImage[] NecroFrames) {
        super(e);
        this.staminaConsume = 10;
        currentframes = frames;
        this.NecroFrames = NecroFrames;
        this.shakeintensity = 10;
        this.dmgmulti = 1f;
        this.knockbackintensity = 5;
        this.shaketime = 18;
    }

    @Override
    public void enter() {
        
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if (e.facingleft) this.xOffset = -100; 
        else this.xOffset = 0;
        e.gp.shakehorizontally = true;
        e.gp.playSound(SoundURL.SPELL_LIGHT_BLAST);
    }

    @Override
    public void update() {
        e.gp.shakehorizontally = true;
        e.facingleft = currentfacing;

        if (currentframe == 5 && framecount == 0) {
            int spawnX = e.facingleft ? (e.x - 60) : (e.x + e.width - 40);
            int spawnY = e.y - e.height;
            Projectile light = new LightBlaster(spawnX, spawnY, 100, 100, 8, e.facingleft, NecroFrames, e, e.gp);
            light.life = 100;
            if (e.gp.smg.currentstate instanceof PlayState) {
                ((PlayState) (e.gp.smg.currentstate)).projectiles.add(light);
            }
        }

        framecount++;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length - 1) {
                xOffset = 0;
                e.changeState(e.idlestate);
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