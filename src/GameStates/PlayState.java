package GameStates;

import main.*;
import states.*;
import tiles.TileManager;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import Map.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.imageio.ImageIO;

import Map.TrainingGroundMap;
import entities.*;
import entities.Currency.currencytype;
import main.gamepanel;

public class PlayState extends GameState {
public CopyOnWriteArrayList<Entity> enemyList = new CopyOnWriteArrayList<>();
public CopyOnWriteArrayList<DamageText> dmgtext = new CopyOnWriteArrayList<>();
public CopyOnWriteArrayList<Particle> particlelist = new CopyOnWriteArrayList<>();
public CopyOnWriteArrayList<Projectile> projectiles = new CopyOnWriteArrayList<>();
public CopyOnWriteArrayList<VFXDraw> vfxlist = new CopyOnWriteArrayList<>();
    public int hitstopcounter;
    public DamageCal dmgcal;
    public TileManager tmg = new TileManager(this.gp);
    public Playertest player = new Playertest(this.gp, 400, 500, 200, 200);
    private static final int LIGHT_SCALE = 4; // Giảm độ phân giải lightmap đi 4 lần (nhẹ hơn 16 lần)
    private final int lightMapW = gp.width / LIGHT_SCALE;
    private final int lightMapH = gp.height / LIGHT_SCALE;

    BufferedImage Darkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
    BufferedImage baseDarkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
    BufferedImage lightMask;
    HashMap<Integer, BufferedImage> lightTintCache = new HashMap<>();
    Map currentmap;

    private static final Color AMBIENT_DARK = new Color(5, 8, 22, 160);
    private static final Color MOON_COLOR = new Color(245, 190, 130);
    private static final Color PLAYER_LIGHT_COLOR = new Color(255, 50, 50);

    PlayState(gamepanel gp, StateManager smg, String mapname) {
        super(smg, gp);
        currentmap = new TrainingGroundMap(this , gp);
        int nextindex = tmg.loadTilesetImage(currentmap.layer2maptileset , 0 , true );
        nextindex = tmg.loadTilesetImage(currentmap.layer0maptileset , 256 , false);
        tmg.loadLayerCSV(currentmap.layer0mapcsv , 0  ,256);
        tmg.loadLayerCSV(currentmap.layer2mapcsv , 2 , 0);

        currentmap.spawnMob();

    }



    public void update() {
        System.out.println(player.x + " "+  player.y);
        currentmap.update();

        if (gp.keyHandler.inventory) {
            gp.keyHandler.inventory = false;
            smg.changeState(new InventoryState(smg, gp, player));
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
                    if (enemy.currentstate != enemy.deadstate && !player.hitlist.contains(enemy)
                            && !(enemy instanceof DropItem)) {
                        player.hitlist.add(enemy);
                        dmgtext.add(new DamageText(enemy.x, enemy.y - 100, totaldmg,DamageCal.lastHitCrit , DamageCal.lastHitBlocked,  gp));
                        enemy.takeDamage(totaldmg, player);
                        hitstopcounter = 0;
                    }
                }
            }
            if (player.collisionbox != null && enemy.currentstate.hitbox != null) {
                if (enemy.currentstate.hitbox.intersects(player.collisionbox)) {
                    int totaldmg = DamageCal.dmgCalFunc(enemy, player);
                    if (player.currentstate != player.deadstate && !enemy.hitlist.contains(player)
                            && !(enemy instanceof DropItem)) {
                        enemy.hitlist.add(player);
                        dmgtext.add(new DamageText(enemy.x, enemy.y - 100, totaldmg,DamageCal.lastHitCrit , DamageCal.lastHitBlocked ,gp));
                        player.takeDamage(totaldmg, enemy);
                        hitstopcounter = 0;
                    }
                }
            }

        }
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile p = projectiles.get(i);
            p.update();

            if (p.owner == player) {
                for (Entity enemy : enemyList) {
                    if (!p.canHit(enemy))
                        continue;
                    if (p.hitbox.intersects(enemy.collisionbox)) {
                        int dmg = DamageCal.dmgCalFunc(player, enemy) * p.dmgmulti;
                        dmgtext.add(new DamageText(enemy.x, enemy.y - 100, dmg,DamageCal.lastHitCrit , DamageCal.lastHitBlocked, gp));
                        enemy.takeDamage(dmg, player);
                        p.onHit(enemy);
                        if (!p.active)
                            break;
                    }
                }
            } else if (p.canHit(player)) {
                if (p.hitbox.intersects(player.collisionbox)) {
                    int dmg = DamageCal.dmgCalFunc(p.owner, player) * p.dmgmulti / 100;
                    dmgtext.add(new DamageText(player.x, player.y - 100, dmg,DamageCal.lastHitCrit , DamageCal.lastHitBlocked, gp));
                    player.takeDamage(dmg, p.owner);
                    p.onHit(player);
                }
            }

            if (!p.active)
                projectiles.remove(i);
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

        for (Particle p : particlelist) {
            p.update();
        }
        if (hitstopcounter == 0)
            player.update();
        else if (hitstopcounter > 0) {
            hitstopcounter--;
        }

    }

    public void draw(Graphics g) {
        currentmap.drawParralax(g);
        tmg.drawLayer(g , 0);
        for (Entity enemy : enemyList) {
            enemy.draw(g);
        }
        tmg.drawLayer(g , 2);
        for (VFXDraw vfx : vfxlist) {
            vfx.draw(g);
        }
        currentmap.drawDynamicLight(g);
        player.draw(g);
        for (Projectile p : projectiles) {
            p.draw(g);
        }
        for (Particle p : particlelist) {
            p.draw(g);
        }
        for (DamageText text : dmgtext) {
            text.draw(g);
        }
    }

}