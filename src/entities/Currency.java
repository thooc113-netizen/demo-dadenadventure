package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import main.gamepanel;

public class Currency extends DropItem {
    int value;
    public enum currencytype {
        bronze, silver, gold , gem
    }

    private static BufferedImage[] bronzeCache = null;
    private static BufferedImage[] silverCache = null;
    private static BufferedImage[] goldCache = null;
    private static BufferedImage[] gemCache = null;

    currencytype currtype;
    BufferedImage[] coinidle;
    public static void preloadImages() {
        try {
            if (bronzeCache == null) {
                BufferedImage sheet = ImageIO.read(Currency.class.getResourceAsStream("/ItemAndResources/bronze.png"));
                bronzeCache = new BufferedImage[6];
                int w = sheet.getWidth() / 6;
                int h = sheet.getHeight();
                for (int i = 0; i < 6; i++) {
                    bronzeCache[i] = sheet.getSubimage(i * w, 0, w, h);
                }
            }
            
            if (silverCache == null) {
                BufferedImage sheet = ImageIO.read(Currency.class.getResourceAsStream("/ItemAndResources/silver.png"));
                silverCache = new BufferedImage[6];
                int w = sheet.getWidth() / 6;
                int h = sheet.getHeight();
                for (int i = 0; i < 6; i++) {
                    silverCache[i] = sheet.getSubimage(i * w, 0, w, h);
                }
            }
            
            if (goldCache == null) {
                BufferedImage sheet = ImageIO.read(Currency.class.getResourceAsStream("/ItemAndResources/gold.png"));
                goldCache = new BufferedImage[6];
                int w = sheet.getWidth() / 6;
                int h = sheet.getHeight();
                for (int i = 0; i < 6; i++) {
                    goldCache[i] = sheet.getSubimage(i * w, 0, w, h);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public BufferedImage[] loadIdle() {
        if (this.currtype == currencytype.bronze && bronzeCache != null) return bronzeCache;
        if (this.currtype == currencytype.silver && silverCache != null) return silverCache;
        if (this.currtype == currencytype.gold && goldCache != null) return goldCache;
        if (this.currtype == currencytype.gem && gemCache != null) return gemCache;

        coinidle = new BufferedImage[6]; 
        try {
            BufferedImage sheet = null;
            
            if (this.currtype == currencytype.bronze) {
                sheet = ImageIO.read(getClass().getResourceAsStream("/ItemAndResources/bronze.png"));
            } else if (this.currtype == currencytype.silver) {
                sheet = ImageIO.read(getClass().getResourceAsStream("/ItemAndResources/silver.png"));
            } else if (this.currtype == currencytype.gold) {
                sheet = ImageIO.read(getClass().getResourceAsStream("/ItemAndResources/gold.png"));
            }
            else if (this.currtype == currencytype.gem) {
                for (int i = 0; i < 6; i++) {
                    coinidle[i] = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                }
                return coinidle;
            }

            if (sheet != null) {
                int cols = 6;
                int frameWidth = sheet.getWidth() / cols; 
                int frameHeight = sheet.getHeight();      

                for (int i = 0; i < cols; i++) {
                    coinidle[i] = sheet.getSubimage(i * frameWidth, 0, frameWidth, frameHeight);
                }
            }

            if (this.currtype == currencytype.bronze) bronzeCache = coinidle;
            else if (this.currtype == currencytype.silver) silverCache = coinidle;
            else if (this.currtype == currencytype.gold) goldCache = coinidle;
            else if (this.currtype == currencytype.gem) gemCache = coinidle;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return coinidle;
    }

    public Currency(gamepanel gp, int x, int y, int width, int height, currencytype t) {
        super(gp, x, y, width, height);
        this.currtype = t;
        BufferedImage[] frames = loadIdle();
        this.idlestate = new states.IdleState(this, frames);
        this.fallstate = new states.FallState(this, frames);
        this.scale = 1;
        this.width = 16;
        this.height = 14;
        this.showcollisionbox = false;
        this.chaseplayer = true;
        this.spriteOffsetX = 0;
        this.spriteOffsetY = 0;
        this.changeState(fallstate);
        this.currtype = t;
    }
    @Override 
    public void update(){
    super.update();
    if(gp.smg.currentstate instanceof PlayState){
    this.chasePlayer(((PlayState)gp.smg.currentstate).player);
    }
    collectFuct(((PlayState)gp.smg.currentstate).player);
    }
    @Override 
    public void draw(Graphics g){
        super.draw(g);
    }
    public int returnValue(currencytype c){
        if (c == currencytype.bronze){
            return 1;
        }
        if (c == currencytype.silver){
            return 10;
        }
        if (c == currencytype.gold){
            return 100;
        }
        return 0;
    }
    public void remove(){
        if(gp.smg.currentstate instanceof PlayState)
        ((PlayState)gp.smg.currentstate).enemyList.remove(this);
    }
    public void collectFuct(Playertest p){
        if(this.collisionbox.intersects(p.collisionbox) && (this.x < (p.collisionbox.x*2+p.collisionbox.width)/2+10 || this.x > (p.collisionbox.x*2+p.collisionbox.width)/2-10) ){
        if(this.currtype == currencytype.bronze || this.currtype == currencytype.silver || this.currtype == currencytype.gold ){
        p.inventory.coin += returnValue(this.currtype);
        gp.playSound(18);
        }
        else if(this.currtype == currencytype.gem){
        p.inventory.gem += returnValue(this.currtype);
        }

        remove();
    }
    }
}