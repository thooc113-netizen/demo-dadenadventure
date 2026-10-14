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
    double staminapercentage;
    int statusbarframe = 2;
    int count;
    BufferedImage[] uiaui;

    public BufferedImage[] loadHealthBarUI() {
        BufferedImage[] uiParts = new BufferedImage[8];
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/statusbar/RPG Style (1).png"));
            // frame
            uiParts[0] = sheet.getSubimage(1, 41, 90, 16);
            // darkbar
            uiParts[1] = sheet.getSubimage(15, 28, 74, 8);
            // hpbar
            uiParts[1] = sheet.getSubimage(15, 19, 74, 8);
            sheet = ImageIO.read(getClass().getResourceAsStream("/statusbar/HeartSpriteSheet.png"));
            // empty healthbar frame1
            uiParts[2] = sheet.getSubimage(0 , 0 , 90 , 28);
            // empty healthbar frame2
            uiParts[3] = sheet.getSubimage(90 , 0 , 90 , 28);
            // empty healthbar inner;
            sheet = ImageIO.read(getClass().getResourceAsStream("/statusbar/Health Bar Empty.png"));
            uiParts[4] = sheet.getSubimage(26 , 6 , 62 , 20);
            // healthbarfull
            sheet = ImageIO.read(getClass().getResourceAsStream("/statusbar/Health Bar Full.png"));
            uiParts[5] = sheet.getSubimage(26 , 6 , 62 , 10);
            // staminabarfull
            uiParts[6] = sheet.getSubimage(26 , 16 , 62 , 10);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return uiParts;
    }
    public void update(){
        healthpercentage = (double)e.stats.hp/e.stats.basemaxhp;
        staminapercentage = (double)e.stats.stamina/e.stats.basestamina;
        if(e instanceof Playertest){
            count++;
            if(count == (int)(healthpercentage*45)){
            statusbarframe++;
           if(statusbarframe == 4) statusbarframe = 2;
           count = 0;
            }
        }
    }
    public HealthBar(Entity e , gamepanel gp){
        uiaui = loadHealthBarUI();
        this.e = e;
        this.gp = gp;
    }
    public void draw(Graphics g){
        if(e instanceof Playertest){
        g.drawImage(uiaui[statusbarframe] , 0 , 0 , uiaui[statusbarframe].getWidth()*3 , uiaui[statusbarframe].getHeight()*3 , null);
        g.drawImage(uiaui[4] , (27-1)*3 , (7-1)*3 , uiaui[4].getWidth()*3 , uiaui[4].getHeight()*3 , null);
        if((int)(74*healthpercentage) > 0){
        BufferedImage currenthealthbar = uiaui[5].getSubimage(0 , 0 , (int)(62*healthpercentage) , 10); 
        g.drawImage(currenthealthbar , (27-1)*3 , (7-1)*3 , currenthealthbar.getWidth()*3 , currenthealthbar.getHeight()*3 , null);
        }
        if((int)(74*staminapercentage) > 0){
        BufferedImage currentstaminabar =uiaui[6].getSubimage(0 , 0 , (int)(62*staminapercentage) , 10); 
        g.drawImage(currentstaminabar , (27-1)*3 , (17-1)*3 , currentstaminabar.getWidth()*3 ,currentstaminabar.getHeight()*3 , null);
        }
    }
 else if(!(e instanceof DropItem)) {
        int drawX = e.collisionbox.x - gp.cameraX;
        int drawY = e.collisionbox.y - uiaui[0].getHeight() - gp.cameraY;
        g.drawImage(uiaui[0] , drawX , drawY , uiaui[0].getWidth() , uiaui[0].getHeight() , null);
        if((int)(74*healthpercentage) > 0){
        BufferedImage currenthealthbar = uiaui[1].getSubimage(0 , 0 , (int)(74*healthpercentage) , 8);  
        g.drawImage(currenthealthbar , drawX+14 , drawY+2 , currenthealthbar.getWidth() , currenthealthbar.getHeight() , null);
    }
}
    
}
}
