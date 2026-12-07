package entities;

import java.awt.Color;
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
        if(gp.smg.currentstate instanceof PlayState ps){
            this.chasePlayer(ps.player);
            collectFuct(ps.player);
        }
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
        if (p == null) return;
        if(this.collisionbox.intersects(p.collisionbox) && (this.x < (p.collisionbox.x*2+p.collisionbox.width)/2+10 || this.x > (p.collisionbox.x*2+p.collisionbox.width)/2-10) ){
            if(this.currtype == currencytype.bronze || this.currtype == currencytype.silver || this.currtype == currencytype.gold ){
                p.inventory.coin += returnValue(this.currtype);
                gp.playSound(SoundURL.COIN_COLLECT);
                spawnCollectEffect(getCoinPrimaryColor(), getCoinHighlightColor(),
                this.currtype == currencytype.gold ? 12 : 8);
            }
            else if(this.currtype == currencytype.gem){
                p.inventory.gem += returnValue(this.currtype);
                spawnCollectEffect(new Color(80, 245, 220), new Color(210, 255, 250), 10);
            }

            remove();
        }
    }

    private Color getCoinPrimaryColor() {
        if (currtype == currencytype.bronze) return new Color(225, 140, 70);
        if (currtype == currencytype.silver) return new Color(195, 225, 255);
        return new Color(255, 210, 45);
    }

    private Color getCoinHighlightColor() {
        if (currtype == currencytype.bronze) return new Color(255, 205, 140);
        if (currtype == currencytype.silver) return new Color(255, 255, 255);
        return new Color(255, 250, 170);
    }

    protected void spawnCollectEffect(Color primary, Color highlight, int sparkCount) {
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) {
            return;
        }

        double cx = this.collisionbox.x + this.collisionbox.width * 0.5;
        double cy = this.collisionbox.y + this.collisionbox.height * 0.5;

        for (int i = 0; i < sparkCount; i++) {
            double angle = (Math.PI * 2.0 * i) / sparkCount + (Math.random() - 0.5) * 0.4;
            double speed = 3.0 + Math.random() * 3.8;
            Color c = (i % 2 == 0) ? primary : highlight;

            Particle spark = new Particle(cx, cy, Math.cos(angle) * speed, Math.sin(angle) * speed,
            14 + (int) (Math.random() * 8), c, gp);
            spark.type = Particle.particletype.SPARK;
            spark.gravity = false;
            spark.fiction = true;
            spark.collision = false;
            spark.lit = true;
            spark.lightradius = 28;
            spark.exception = true;
            spark.particlesize = 4;
            spark.trailLength = 5;
            spark.drawOval = true;
            ps.particlelist.add(spark);
        }

        int moteCount = Math.max(4, sparkCount / 2);
        for (int i = 0; i < moteCount; i++) {
            double vx = (Math.random() - 0.5) * 1.8;
            double vy = -1.5 - Math.random() * 2.0;
            Particle mote = new Particle(cx + (Math.random() - 0.5) * 10, cy + (Math.random() - 0.5) * 8,
            vx, vy, 20 + (int) (Math.random() * 10), highlight, gp);
            mote.type = Particle.particletype.OVAL;
            mote.gravity = false;
            mote.fiction = true;
            mote.collision = false;
            mote.lit = true;
            mote.lightradius = 24;
            mote.exception = true;
            mote.particlesize = 4 + (int) (Math.random() * 3);
            ps.particlelist.add(mote);
        }
    }
}
