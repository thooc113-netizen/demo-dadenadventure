package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import GameStates.GameState;
import GameStates.PlayState;
import main.gamepanel;

public class LightBlaster extends Projectile {

    public LightBlaster(int x, int y, int width, int height, double speed, boolean facingleft, BufferedImage[] frames, Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, frames, owner, gp);
        this.dmgmulti = 120; 
        this.pierce = 3;
        this.frames = imageLoader.loadLightBlasterProjectile();
        this.frameDelay = 2;
        this.color = Color.WHITE;
    }

    @Override
    public void update() {
        super.update(); 
        if (Math.abs(vx) < 25) {
            vx *= 1.01; 
        }
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);
        
        VFXDraw lighthit = new VFXDraw(50, -50 , target.centerX , target.centerY ,imageLoader.loadLightBlasterHit() , target ,gp);
        lighthit.vfxscale = 2;
        lighthit.lit = true;
        lighthit.lightradius = 100;
        lighthit.color = Color.WHITE;
        lighthit.speed = 3;
        GameState g = gp.smg.currentstate;
        if(g instanceof PlayState){
            ((PlayState)g).vfxlist.add(lighthit);
        }
        gp.shaketimer = 5;
    }
}