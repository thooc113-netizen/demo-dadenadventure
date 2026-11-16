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
    public ArrayList<Entity> enemyList = new ArrayList<>();
    public ArrayList<DamageText> dmgtext = new ArrayList<>();
    public ArrayList<Particle> particlelist = new ArrayList<>();
    public ArrayList<Projectile> projectiles = new ArrayList<>();
    public ArrayList<VFXDraw> vfxlist = new ArrayList<>();
    public ArrayList<VFXDraw> forevfx = new ArrayList<>();
    public int hitstopcounter;
    public int hitstopFrames = 0;
    public int hitstopCooldown = 0;
    public DamageCal dmgcal;
    public TileManager tmg = new TileManager(this.gp);
    public Playertest player = new Playertest(this.gp, 400, 1120, 200, 200);
    private static final int LIGHT_SCALE = 4; // Giảm độ phân giải lightmap đi 4 lần (nhẹ hơn 16 lần)
    private final int lightMapW = gp.width / LIGHT_SCALE;
    private final int lightMapH = gp.height / LIGHT_SCALE;
    public boolean timestop;

    BufferedImage Darkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
    BufferedImage baseDarkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
    BufferedImage lightMask;
    HashMap<Integer, BufferedImage> lightTintCache = new HashMap<>();
    public Map currentmap;

    private static final Color AMBIENT_DARK = new Color(5, 8, 22, 160);
    private static final Color MOON_COLOR = new Color(245, 190, 130);
    private static final Color PLAYER_LIGHT_COLOR = new Color(255, 50, 50);

    PlayState(gamepanel gp, StateManager smg) {
        super(smg, gp);
        currentmap = new TrainingGroundMap(this, gp);
        int nextIndex = 0;
        nextIndex = tmg.loadTilesetImage("/Map/TrainingGround/TX Tileset Ground.png", nextIndex, true);
        nextIndex = tmg.loadTilesetImage("/Map/TrainingGround/TX Village Props.png", nextIndex, false);
        nextIndex = tmg.loadTilesetImage("/Map/TrainingGround/fore.png", nextIndex, false);
        // 2. NẠP 4 LAYER TỪ FILE .TMX (Gõ tên khớp 100% với bảng Layers trong Tiled)
        String tmxPath = "/Map/TrainingGround/GAY.tmx"; // Đổi theo đường dẫn bạn lưu file .tmx
        tmg.loadLayerFromTMX(tmxPath, "Tile Layer 1", 2); // Giả sử Layer 1 là mặt đất chính -> bắt buộc để vào số 2
        tmg.loadLayerFromTMX(tmxPath, "Tile Layer 2", 3); // Đồ trang trí lớp sau -> để vào số 0
        tmg.loadLayerFromTMX(tmxPath, "Tile Layer 3", 1); // Đồ trang trí lớp giữa -> để vào số 1
        tmg.loadLayerFromTMX(tmxPath, "Tile Layer 4", 0); // Đồ trang trí lớp trước -> để vào số 3

        currentmap.spawnMob();
    }

    public void triggerHitstop(int frames, boolean isCrit) {
        if (frames <= 0) return;
        int minCooldownGate = isCrit ? 6 : 0;
        if (hitstopCooldown <= minCooldownGate) {
            this.hitstopFrames = Math.max(this.hitstopFrames, frames);
            this.hitstopCooldown = 16;
        }
    }

    public void update() {
        if (hitstopCooldown > 0) {
            hitstopCooldown--;
        }
        if (hitstopFrames > 0) {
            hitstopFrames--;
            return;
        }
        if (timestop) {
            player.update();
            for (int i = 0; i < particlelist.size(); i++) {
                Particle p = particlelist.get(i);
                p.update();
            }

            return;
        }
        if (gp.mouseHandler.mouseClicked) {
            System.out.println((gp.mouseHandler.mouseX + gp.cameraX) + " " + (gp.mouseHandler.mouseY + gp.cameraY));
            gp.mouseHandler.mouseClicked = false;
        }
        currentmap.update();

        if (gp.keyHandler.inventory) {
            gp.keyHandler.inventory = false;
            gp.playSound(SoundURL.INVENTORY_OPEN);
            smg.changeState(smg.inventoryState);
            return;
        }
        Rectangle playerhitbox = player.currentstate.hitbox;

        enemyList.removeIf(enemy -> !enemy.active);

        dmgtext.removeIf(text -> !text.active);

        for (int i = enemyList.size() - 1; i >= 0; i--) {
            Entity enemy = enemyList.get(i);
            enemy.update();
            if (playerhitbox != null && enemy.collisionbox != null) {
                if (playerhitbox.intersects(enemy.collisionbox)) {
                    int totaldmg = DamageCal.dmgCalFunc(player, enemy);
                    if (enemy.currentstate != enemy.deadstate && !player.hitlist.contains(enemy)
                            && !(enemy instanceof DropItem)) {

                        player.psmng.notifyOnHitEnemy(enemy, Math.max(1, totaldmg), DamageCal.lastHitCrit);

                        player.hitlist.add(enemy);
                        dmgtext.add(new DamageText(enemy.x, enemy.y - 100, totaldmg, DamageCal.lastHitCrit,
                                DamageCal.lastHitBlocked, gp));
                        enemy.takeDamage(totaldmg, player, true, true);
                        if (DamageCal.lastHitCrit) gp.playSound(SoundURL.CRIT_HIT);
                        if (DamageCal.lastHitBlocked) gp.playSound(SoundURL.SHIELD_BLOCK);
                        hitstopcounter = 0;
                        triggerHitstop(DamageCal.lastHitCrit ? 3 : 2, DamageCal.lastHitCrit);
                    }
                }
            }
            if (player.collisionbox != null && enemy.currentstate.hitbox != null) {
                if (enemy.currentstate.hitbox.intersects(player.collisionbox)) {
                    int totaldmg = DamageCal.dmgCalFunc(enemy, player);
                    if (player.currentstate != player.deadstate && !enemy.hitlist.contains(player)
                            && !(enemy instanceof DropItem)) {
                        enemy.hitlist.add(player);
                        dmgtext.add(new DamageText(enemy.x, enemy.y - 100, totaldmg, DamageCal.lastHitCrit,
                                DamageCal.lastHitBlocked, gp));
                        player.takeDamage(totaldmg, enemy, true, true);
                        if (DamageCal.lastHitBlocked) gp.playSound(SoundURL.SHIELD_BLOCK);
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
                        int dmg = Math.max(1,
                                (int) Math.round(DamageCal.dmgCalFunc(player, enemy) * (p.dmgmulti / 100.0)));
                        player.psmng.notifyOnHitEnemy(enemy, dmg, DamageCal.lastHitCrit);
                        dmgtext.add(new DamageText(enemy.x, enemy.y - 100, dmg, DamageCal.lastHitCrit,
                                DamageCal.lastHitBlocked, gp));
                        enemy.takeDamage(dmg, player, true, true);
                        if (DamageCal.lastHitCrit) {
                            triggerHitstop(2, true);
                        }
                        p.onHit(enemy);
                        if (!p.active)
                            break;
                    }
                }
            } else if (p.canHit(player)) {
                if (p.hitbox.intersects(player.collisionbox)) {
                    int dmg = DamageCal.dmgCalFunc(p.owner, player) * p.dmgmulti / 100;
                    dmgtext.add(new DamageText(player.x, player.y - 100, dmg, DamageCal.lastHitCrit,
                            DamageCal.lastHitBlocked, gp));
                    player.takeDamage(dmg, p.owner, true, true);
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
            if (smg.currentstate != this)
                return;
        }
        for (int i = forevfx.size() - 1; i >= 0; i--) {
            if (forevfx.get(i).isfinished == true) {
                forevfx.remove(i);
            } else {
                forevfx.get(i).update();
            }
        }
        // update text dmg
        for (DamageText text : dmgtext) {
            text.update();
        }

        for (int i = 0; i < particlelist.size(); i++) {
            Particle p = particlelist.get(i);
            p.update();
        }
        particlelist.removeIf(p -> p.life <= 0);
        if (hitstopcounter == 0)
            player.update();
        else if (hitstopcounter > 0) {
            hitstopcounter--;
        }

    }

    public void draw(Graphics g) {
        currentmap.drawParralax(g);

        tmg.drawLayer(g, 0);
        tmg.drawLayer(g, 1);

        for (Entity enemy : enemyList) {
            enemy.draw(g);
        }

        // Vẽ lớp mặt đất chính
        tmg.drawLayer(g, 2);

        // Vẽ lớp trang trí phụ thêm
        tmg.drawLayer(g, 3);
        currentmap.drawDynamicLight(g);
        for (VFXDraw vfx : vfxlist) {
            vfx.draw(g);
        }
        player.draw(g);
        for (VFXDraw vfx : forevfx) {
            vfx.draw(g);
        }

        for (Projectile p : projectiles) {
            p.draw(g);
        }
        for (int i = 0; i < particlelist.size(); i++) {
            Particle p = particlelist.get(i);
            p.draw(g);
        }
        for (int i = 0; i < dmgtext.size(); i++) {
            DamageText text = dmgtext.get(i);
            text.draw(g);
        }
    }

}