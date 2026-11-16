package states;

import entities.*;
import java.awt.image.BufferedImage;
import GameStates.PlayState;

public class DarkBlist extends State {
    
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    boolean currentfacing;
    BufferedImage[] darkBlisterFrames;
    boolean abletouse;

    public DarkBlist(Entity e, BufferedImage[] frames, BufferedImage[] darkBlisterFrames) {
        super(e);
        currentframes = frames;
        this.darkBlisterFrames = darkBlisterFrames;
        this.shakeintensity = 10;
        this.dmgmulti = 1f;
        this.knockbackintensity = 5;
        this.shaketime = 18;
    }

    @Override
    public void enter() {
        this.staminaConsume = 10;
        if (e instanceof Playertest p && p.soul != null) {
            abletouse = p.soul.consumeAndLunge(12.0, 28, new java.awt.Color(165, 55, 255));
        }
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        if (e.facingleft) this.xOffset = -100;
        else this.xOffset = 0;
        e.gp.shakehorizontally = true;
    }

    @Override
    public void update() {
        e.gp.shakehorizontally = true;
        e.facingleft = currentfacing;

        if (currentframe == 5 && framecount == 0) {
            int spawnX = e.facingleft ? (e.x - 60) : (e.x + e.width - 40);
            int spawnY = e.y - e.height;
            if(abletouse){
            Projectile darkblister = new DarkBlister(spawnX, spawnY, 100, 100, 8, e.facingleft, darkBlisterFrames, e, e.gp);
            darkblister.life = 100;
            if (e.gp.smg.currentstate instanceof PlayState) {
                ((PlayState) (e.gp.smg.currentstate)).projectiles.add(darkblister);
                e.gp.playSound(SoundURL.SPELL_DARK_BLIST);
            }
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
