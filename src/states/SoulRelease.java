package states;

import entities.*;
import java.awt.image.BufferedImage;
import GameStates.PlayState;

public class SoulRelease extends State {
    BufferedImage[] currentframes;
    double framecount = 0;
    boolean currentfacing;
    BufferedImage[] darkBlisterFrames;
    boolean abletouse;

    private boolean s20Played;
    private boolean timeStopSoundPlayed;
    private boolean s25Played;
    private boolean s23Played;
    private boolean s24Played;

    public SoulRelease(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        this.dmgmulti = 1.0f;
        this.knockbackintensity = 12;
        this.knockbackintensitybutvertical = 6;
        this.shakeintensity = 10;
        this.shaketime = 12;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = true;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.xOffset = 0;
        this.slowness = 2.0;

        s20Played = false;
        timeStopSoundPlayed = false;
        s25Played = false;
        s23Played = false;
        s24Played = false;

        e.gp.playSound(SoundURL.PICK_SOUL_UP);

        if (e.gp.smg.currentstate instanceof PlayState ps) {
            VFXDraw chronus = new VFXDraw(0, -200, e.centerX, e.centerY,
            imageloader.loadChronusCycle(), e, e.gp);
            chronus.vfxscale = 1.5;
            chronus.speed = 75.0 / 49.0;
            chronus.followentity = true;
            ps.vfxlist.add(chronus);
        }
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;
        ((Playertest) e).soul.absorbRadius = 30;

        if (currentframe == 20 && !s20Played) {
            s20Played = true;
            e.gp.playSound(SoundURL.SOUL_CHARGE);
        }
        if (currentframe == 40 && !timeStopSoundPlayed) {
            timeStopSoundPlayed = true;
            e.gp.playSound(SoundURL.TIME_STOP);
            VFXDraw chronoClock = new VFXDraw(0, -200, e.centerX, e.centerY,
            imageloader.loadChronoClock(), e, e.gp);
            chronoClock.vfxscale = 0.25;
            chronoClock.speed = 82.0 / 81.0;
            ((PlayState) e.gp.smg.currentstate).vfxlist.add(chronoClock);
        }
        if (currentframe == 54 && !s25Played) {
            s25Played = true;
            if (e instanceof Playertest) {
                ((Playertest) e).SoulReleased = true;
                e.gp.playSound(SoundURL.ENERGY_BELL);
            }
        }
        if (currentframe == 56 && !s23Played) {
            s23Played = true;
            e.gp.playSound(SoundURL.ENERGY_INSERT);
            e.gp.triggerCameraShake(12, 10, true, true);
        }
        if (currentframe == 58 && !s24Played) {
            s24Played = true;
            e.gp.playSound(SoundURL.SOUL_RETURN);
        }

        if (currentframe <= 43) {
            slowness = 2.0;
        } else if (currentframe <= 45) {
            slowness = 1.5;
        } else if (currentframe == 46) {
            slowness = 58.0;
        } else if (currentframe == 47) {
            slowness = 2.0;
        } else if (currentframe <= 55) {
            slowness = 1.5;
        } else if (currentframe == 56) {
            ((PlayState) e.gp.smg.currentstate).timestop = true;
            ((Playertest) e).soul.absorbRadius = 650;
            slowness = 113.0;
        } else if (currentframe == 57) {
            ((PlayState) e.gp.smg.currentstate).timestop = true;
            ((Playertest) e).soul.absorbRadius = 650;
            slowness = 2.0;
        } else {
            slowness = 1.8;
        }

        framecount++;
        if (framecount >= slowness) {
            if (currentframe == currentframes.length - 1) {
                xOffset = 0;
                e.changeState(e.idlestate);
                ((PlayState) e.gp.smg.currentstate).timestop = false;
                return;
            }
            currentframe++;
            framecount -= slowness;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
