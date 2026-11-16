package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;
import GameStates.*;

public class AirDashState extends AirBorneState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    int dashspeed = 20;

    public AirDashState(Entity e, BufferedImage[] frames) {
        super(e);
        this.staminaConsume = 15;
        currentframes = frames;
    }

    @Override
    public void enter() {
        if (e instanceof Playertest) {
            e.dodgeInvulnerabilityTicks = 12;
            e.abletoairdash = false;
        }
        e.verticalvelocity = 0;
        dashspeed = 30;
        currentframe = 0;
        framecount = 0;
        if(e.aerialdash_fxsmokeFrames != null){
            VFXDraw dashsmoke = new VFXDraw(0 , -100 , e.x, e.y, e.aerialdash_fxsmokeFrames , e , e.gp);
            dashsmoke.enterfacingleft = e.facingleft;
            dashsmoke.speed = 5;
            ((PlayState) e.gp.smg.currentstate).vfxlist.add(dashsmoke);
            
        }
        e.gp.playSound(10);
        if (e.aerialdash_fxFrames != null) {
            VFXDraw dashillusion = new VFXDraw(20 , -52 , e.x, e.y, e.aerialdash_fxFrames , e , e.gp);
            dashillusion.followentity = true;
            dashillusion.speed = 5;
            dashillusion.enterfacingleft = e.facingleft; 
            dashillusion.abletochangedirection = true;
            ((PlayState) e.gp.smg.currentstate).vfxlist.add(dashillusion);
        }
    }

    @Override
    public void update() {
        framecount++;
        if (e.facingleft)
            e.x -= dashspeed;
        else
            e.x += dashspeed ;

        if (framecount >= 2) {
            if(currentframe == 5) dashspeed = 15;
            if(currentframe == 7) dashspeed = 10;
            if(currentframe == 8) dashspeed = 5;
            if(currentframe == 10) dashspeed = 3;

            if (currentframe == currentframes.length - 1) {
                e.changeState(e.fallstate);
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