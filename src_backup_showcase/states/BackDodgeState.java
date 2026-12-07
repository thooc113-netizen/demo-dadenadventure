package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class BackDodgeState extends GroundedState {
    BufferedImage[] currentframes;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;
    boolean sound14Played;

    public BackDodgeState(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 52;
        this.collisionHeight = 96;
        this.staminaConsume = 16;
        currentframes = frames;
    }

    @Override
    public void enter() {
        nextatk = false;
        sound14Played = false;
        currentfacing = e.facingleft;
        currentframe = 0;
        framecount = 0;
        if (e.facingleft) this.xOffset = 0;
        else this.xOffset = 0;
        e.gp.playSound(SoundURL.BACK_DODGE);
    }

    @Override
    public void update() {
        if (currentframe == 14 && !sound14Played) {
            sound14Played = true;
            e.gp.playSound(SoundURL.BACK_DODGE_TOUCH);
        }
        if (currentframe >= 14 && e.wantToAtk() == true) nextatk = true;
        e.facingleft = currentfacing;
        if (currentfacing) {
            if (currentframe <= 34) e.x += 10;
            else e.x += 3;
            this.xOffset = 0;
        } else {
            this.xOffset = 0;
            if (currentframe <= 34) e.x -= 10;
            else e.x -= 3;
        }
        framecount++;
        if (framecount >= 1) {
            if (currentframe == currentframes.length - 1) {
                if (nextatk == true) e.changeState(e.dodgeatkno1state);
                else e.changeState(e.idlestate);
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
