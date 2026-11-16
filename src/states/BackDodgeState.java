package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class BackDodgeState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk;
    public BackDodgeState(Entity e, BufferedImage[] frames) {
        super(e);
        this.staminaConsume = 15;
        currentframes = frames;
    }

    @Override
    public void enter() {
        if (e instanceof Playertest) {
            e.dodgeInvulnerabilityTicks = 12;
        }
        nextatk = false;
        currentfacing = e.facingleft;
        currentframe = 0;
        framecount = 0;
        if(e.facingleft)this.xOffset = -100;
        else this.xOffset = 0;
        e.gp.playSound(13);
    }

    @Override
    public void update(){
        if(currentframe == 7 && framecount == 0 ) e.gp.playSound(14);
        if(currentframe >= 7 && e.wantToAtk() == true) nextatk = true;
            e.facingleft = currentfacing;
            if(currentfacing) {
                if(currentframe <= 17)e.x += 10;
                else e.x += 3;
                this.xOffset = -100;
            }
            else {
                this.xOffset = 0;
            if(currentframe <= 17)e.x -= 10;
            else e.x -= 3;
            }
        framecount++;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true) e.changeState(e.dodgeatkno1state);
                else e.changeState(e.idlestate);
                return;
            }
            currentframe++;
            framecount = 0;
        }
    }

    @Override public void exit() { e.dodgeInvulnerabilityTicks = 0; }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}