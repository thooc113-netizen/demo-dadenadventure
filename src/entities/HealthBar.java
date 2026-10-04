package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;

import javax.imageio.ImageIO;

import GameStates.PlayState;
import main.*;
import states.*;
import tiles.TileManager;
public class HealthBar {
    int scale = 2;
    Entity e;
    gamepanel gp;
    double healthpercentage;
    BufferedImage[] uiaui;
    public BufferedImage[] loadHealthBarUI() {
        BufferedImage[] uiParts = new BufferedImage[3];
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/RPG Style (1).png"));
            // frame
            uiParts[0] = sheet.getSubimage(1, 41, 90, 16);
            // darkbar
            uiParts[1] = sheet.getSubimage(15, 28, 74, 8);
            // hpbar
            uiParts[1] = sheet.getSubimage(15, 19, 74, 8);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return uiParts;
    }
    public void update(){
        healthpercentage = (double)e.hp/e.basemaxhp;

    }
    public HealthBar(Entity e , gamepanel gp){
        uiaui = loadHealthBarUI();
        this.e = e;
        this.gp = gp;
    }
    public void draw(Graphics g){
        int drawX = e.collisionbox.x - gp.cameraX;
        int drawY = e.collisionbox.y - uiaui[0].getHeight() - gp.cameraY;
        
        g.drawImage(uiaui[0] , drawX , drawY , uiaui[0].getWidth() , uiaui[0].getHeight() , null);
        if((int)(74*healthpercentage) > 0){
        BufferedImage currenthealthbar = uiaui[1].getSubimage(0 , 0 , (int)(74*healthpercentage) , 8);  
        g.drawImage(currenthealthbar , drawX+14 , drawY+2 , currenthealthbar.getWidth() , currenthealthbar.getHeight() , null);
        }
    }
    
}
