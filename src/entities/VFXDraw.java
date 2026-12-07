package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import main.*;
import states.*;

public class VFXDraw {
    protected BufferedImage[] vfxeffect;
    protected int currentframe = 0;
    public int drawx, drawy;
    protected double framecount = 0;
    public int offsetx = 0;
    int offsety = 0;
    public Entity e;
    public boolean loop ;
    public double speed = 3;
    public boolean lit;
    public boolean isfinished = false;
    public boolean abletochangedirection = false;
    public boolean followentity = false;
    public boolean enterfacingleft = true;
    public double vfxscale =  1;
    public double drawScale = 1.0;
    public boolean ignoreEntityScale = false;
    public boolean anchorBottom = false;
    public float alpha = 1.0f;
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
            drawx = e.centerX;
            drawy = e.centerY;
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
            framecount -= speed;
        }
    }

    public void draw(Graphics g) {
        if (vfxeffect == null || currentframe < 0 || currentframe >= vfxeffect.length || vfxeffect[currentframe] == null)
        return;

        double entityScale = ignoreEntityScale ? 1.0 : e.scale;
        int width = (int) (vfxeffect[currentframe].getWidth() * entityScale * drawScale / vfxscale);
        int height = (int) (vfxeffect[currentframe].getHeight() * entityScale * drawScale / vfxscale);

        int ox = (int) (offsetx * e.scale);
        int oy = (int) (offsety * e.scale);
        int centerScreenX = drawx - gp.cameraX;
        int centerScreenY = drawy - gp.cameraY + oy;
        int topY = anchorBottom ? (centerScreenY - height) : (centerScreenY - height / 2);

        boolean isFacingLeft = abletochangedirection ? e.facingleft : enterfacingleft;

        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (alpha < 1.0f) {
            g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        }
        if (isFacingLeft) {
            int leftX = centerScreenX - width / 2 - ox;
            g2.drawImage(vfxeffect[currentframe], leftX, topY, width, height, null);
        } else {
            int rightX = centerScreenX + width / 2 + ox;
            g2.drawImage(vfxeffect[currentframe], rightX, topY, -width, height, null);
        }
        g2.dispose();
    }

    public void reset(int drawx, int drawy) {
        this.drawx = drawx;
        this.drawy = drawy;
        this.currentframe = 0;
        this.framecount = 0;
        this.isfinished = false;
    }
}
