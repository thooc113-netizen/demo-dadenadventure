package GameStates;

import main.*;
import states.*;
import tiles.TileManager;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import entities.*;
import entities.Currency.currencytype;
import main.gamepanel;

public class PlayState extends GameState {
    public ArrayList<Entity> enemyList = new ArrayList<>();
    public ArrayList<DamageText> dmgtext = new ArrayList<>();
    public ArrayList<Particle> particlelist = new ArrayList<>();
    public int hitstopcounter;
    public DamageCal dmgcal;
    BufferedImage background1;
    public TileManager tmg = new TileManager(this.gp);
    public ArrayList<VFXDraw> vfxlist = new ArrayList<>();
    public Playertest player = new Playertest(this.gp, 400, 500, 200, 200);

    PlayState(gamepanel gp, StateManager smg, String mapname) {
        super(smg, gp);
        tmg.loadMap("/map.csv");
        tmg.getTileImage("/mosy.png");
        loadBackGround();
        enemyList.add(new Dummy(gp, 1500, 500, 200, 200));
        enemyList.add(new Rat(gp , 2000 , 500  , 200 , 200 , 100));
        enemyList.add(new Currency(gp , 2200 , 500 , 200 , 200 , currencytype.silver ));
        
    }


    public void update() {
        if(gp.keyHandler.inventory){
            gp.keyHandler.inventory = false;
            smg.changeState(new InventoryState(smg , gp , player));
            return;
        }
        Rectangle playerhitbox = player.currentstate.hitbox;

        enemyList.removeIf(enemy -> !enemy.active);

        dmgtext.removeIf(text -> !text.active);

        particlelist.removeIf(p -> p.life <= 0);


        for (int i = enemyList.size() - 1; i >= 0; i--) {
            Entity enemy = enemyList.get(i);
            enemy.update();
            if (playerhitbox != null && enemy.collisionbox != null) {
                if (playerhitbox.intersects(enemy.collisionbox)) {
                    int totaldmg = DamageCal.dmgCalFunc(player, enemy);
                    if(enemy.currentstate != enemy.deadstate && !player.hitlist.contains(enemy) &&!(enemy instanceof DropItem)){
                    player.hitlist.add(enemy);
                    dmgtext.add(new DamageText(enemy.x, enemy.y - 100, totaldmg, gp));
                    enemy.takeDamage(totaldmg , player);
                    hitstopcounter = 0;
                    }
                }
            }
        }
        // update and remove vfx
        for (int i = vfxlist.size() - 1; i >= 0; i--) {
            if (vfxlist.get(i).isfinished == true) {
                vfxlist.remove(i);
            } else {
                vfxlist.get(i).update();
            }
        }
        // update text dmg
        for (DamageText text : dmgtext) {
            text.update();
        }

        for(Particle p : particlelist){
            p.update();
        }
        if(hitstopcounter == 0)player.update();
        else if(hitstopcounter > 0){
            hitstopcounter--;
        }

    }

    public void loadBackGround() {
        try {
            background1 = ImageIO.read(getClass().getResourceAsStream("/darknight.jpg"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics g) {
        g.drawImage(background1, 0, 0, gp.width, gp.height, null);
        for (DamageText text : dmgtext) {
            text.draw(g);
        }
        tmg.draw(g);
        player.draw(g);
        for (Entity enemy : enemyList) {
            enemy.draw(g);
        }
        for(Particle p : particlelist){
            p.draw(g);
        }
        for (VFXDraw vfx : vfxlist) {
            vfx.draw(g);
        }
    }
    // mai làm hàm update, hàm draw, chuyển gamepanel về trung gian (khó vcl)
    // viết tiếp lại statemanager làm trung gian của gamepanel để gọi
    // ezezeze

}