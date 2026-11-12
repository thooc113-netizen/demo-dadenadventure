package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import main.*;
import states.*;

public class VFXDraw {
    BufferedImage[] vfxeffect;
    int currentframe = 0;
    public int drawx, drawy;
    int framecount = 0;
    public int offsetx = 0;
    int offsety = 0;
    public Entity e;
    public boolean loop ;
    public int speed = 3;
    public boolean lit;
    public boolean isfinished = false;
    public boolean abletochangedirection = false;
    public boolean followentity = false;
    public boolean enterfacingleft = true;
    public double vfxscale =  1;
    public Rectangle hitbox;
    public Color color ;
    public int lightradius;
    
    protected gamepanel gp;
    public VFXDraw(int offsetx , int offsety ,int drawx, int drawy, BufferedImage[] vfxeffect ,Entity e ,gamepanel gp) {
        this.vfxeffect = vfxeffect;
        this.drawx = drawx;
        this.drawy = drawy;
        this.e = e;
        this.offsetx = offsetx;
        this.offsety = offsety;
        this.gp = gp;
    }

    public void update() {
        if (followentity == true) {
            drawx = e.x;
            drawy = e.y;
        }
        if (isfinished == true)
            return;
        framecount++;
        if (framecount >= speed) {
            if (currentframe == vfxeffect.length - 1){
                if(loop){
                    currentframe = 0 ;
                }
                else
                isfinished = true;
            }
            else
                currentframe++;
            framecount = 0;
        }

    }

    public void draw(Graphics g) {
    int width = (int) (vfxeffect[currentframe].getWidth() * e.scale / vfxscale);
    int height = (int) (vfxeffect[currentframe].getHeight() * e.scale / vfxscale);
    
    int ox = (int) (offsetx * e.scale);
    int oy = (int) (offsety * e.scale);
    int y = drawy - gp.cameraY + oy;

    boolean isFacingLeft = abletochangedirection ? e.facingleft : enterfacingleft;

    if (isFacingLeft) {
        int x = drawx - gp.cameraX - ox;
        g.drawImage(vfxeffect[currentframe], x, y, width, height, null);
    } else {
        int x = drawx - gp.cameraX + ox + width;
        g.drawImage(vfxeffect[currentframe], x, y, -width, height, null);
    }
}
}