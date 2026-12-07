package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import GameStates.PlayState;

public class DodgeAtkNo1State extends GroundedState {
    BufferedImage[] currentframes;
    double framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;
    boolean sound5Played = false;

    public DodgeAtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        this.collisionWidth = 54;
        this.collisionHeight = 104;
        currentframes = frames;
        this.dmgmulti = 1.2f;
        this.knockbackintensity = 10;
        this.knockbackintensitybutvertical = 0;
        this.shakeintensity = 9;
        this.shaketime = 9;
        this.abletoshakehorizontally = true;
        this.abletoshakevertically = false;
        this.selfKnockback = 4;
    }

    @Override
    public void enter() {
        nextatk = false;
        sound5Played = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.xOffset = 0;
        if(e.backdodgeatk_fxsmokeFrames!= null){
            VFXDraw dashsmoke = new VFXDraw(0, 0, e.centerX, e.centerY, e.backdodgeatk_fxsmokeFrames, e, e.gp);
            dashsmoke.enterfacingleft = e.facingleft;
            dashsmoke.speed = 5;
            dashsmoke.vfxscale = 0.5;
            ((PlayState) e.gp.smg.currentstate).vfxlist.add(dashsmoke);
        }
        e.gp.playSound(SoundURL.DASH);
        VFXDraw darkboost = new VFXDraw(0, -40, e.centerX, e.centerY, imageloader.loadDarkSpell02(), e, e.gp);
        darkboost.enterfacingleft = !e.facingleft;
        darkboost.speed = 5;
        darkboost.vfxscale = 0.5;
        ((PlayState) e.gp.smg.currentstate).vfxlist.add(darkboost);
    }

    @Override
    public void update() {
        if (currentframe >= 4 && !sound5Played) { sound5Played = true; e.gp.playSound(SoundURL.SWING_SLASH); }
        framecount += (e.stats != null ? Math.max(0.25, e.stats.haste) : 1.0);
        if (currentframe >= 4 && currentframe <= 24) {
            int frameheight = e.collisionbox.height ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*4;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width - 40, e.y - frameheight, hitrange, frameheight);
            }
        } else {
            hitbox = null;
        }
        e.facingleft = currentfacing;
        if (currentframe <= 12 && currentframe >= 4){
            if(currentfacing) e.x -= 50;
            else e.x +=50;
        }
        if (currentframe >= 10 && e.wantToAtk() == true) nextatk = true;
        while (framecount >= 1.0) {
            if (currentframe >= currentframes.length - 1) {
                if (nextatk == true) {
                    e.changeState(e.dodgeatkno2state);
                } else {
                    e.changeState(e.walkstate);
                }
                xOffset = 0;
                return;
            }
            currentframe++;
            framecount -= 1.0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}
