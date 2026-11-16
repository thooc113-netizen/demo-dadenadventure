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
    private final ArrayList<Entity> completionTargets = new ArrayList<>();
    private String objective = "Defeat the Rat to clear the training grounds";

    /** Only explicitly registered enemies count; loot/dummies never block victory. */
    public void setCompletionTargets(String objective, java.util.Collection<? extends Entity> targets) {
        if (targets.isEmpty()) throw new IllegalArgumentException("At least one target required");
        completionTargets.clear();
        for (Entity target : targets) {
            if (!(target instanceof Enemy) && !(target instanceof FlyingEnemy))
                throw new IllegalArgumentException("Completion target must be an enemy");
            completionTargets.add(target);
        }
        this.objective = objective;
    }

    private boolean checkOutcome() {
        if (player.stats.hp <= 0 || !player.active || player.y > tmg.maxWorldRow * tmg.tilesize + 200) {
            smg.lose();
            return true;
        }
        if (!completionTargets.isEmpty() && completionTargets.stream().allMatch(e -> !e.active)) {
            smg.completeLevel();
            return true;
        }
        return false;
    }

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
        setCompletionTargets(objective, enemyList.stream().filter(e -> e instanceof Enemy || e instanceof FlyingEnemy).toList());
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
        if (checkOutcome()) return;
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
        State attackState = player.currentstate;
        Rectangle playerhitbox = attackState.hitbox;
        DamageCal.Attack meleeAttack = DamageCal.Attack.capture(player, attackState.dmgmulti);

        enemyList.removeIf(enemy -> !enemy.active);

        dmgtext.removeIf(text -> !text.active);

        for (int i = enemyList.size() - 1; i >= 0; i--) {
            Entity enemy = enemyList.get(i);
            enemy.update();
            if (playerhitbox != null && player.currentstate == attackState && player.isAlive() && enemy.collisionbox != null
                    && playerhitbox.intersects(enemy.collisionbox) && !player.hitlist.contains(enemy)) {
                if (Combat.strike(player, enemy, meleeAttack).accepted()) {
                    player.hitlist.add(enemy);
                    if (enemy instanceof Enemy || enemy instanceof FlyingEnemy) player.soul.restoreEnergy(4);
                }
            }
            if (checkOutcome()) return;
            if (enemy.currentstate != null && enemy.currentstate.hitbox != null
                    && enemy.currentstate.hitbox.intersects(player.collisionbox) && !enemy.hitlist.contains(player)) {
                if (Combat.strike(enemy, player, DamageCal.Attack.capture(enemy, enemy.currentstate.dmgmulti)).accepted())
                    enemy.hitlist.add(player);
            }
            if (checkOutcome()) return;
        }
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile p = projectiles.get(i);
            p.update();
            if (p.owner == player) {
                // Passives may spawn loot/entities; iterate over a stable view.
                for (Entity enemy : new ArrayList<>(enemyList)) {
                    if (p.canHit(enemy) && p.hitbox.intersects(enemy.collisionbox)
                            && Combat.strike(p.owner, enemy, p.attack()).accepted()) {
                        p.onHit(enemy);
                        if (!p.active) break;
                    }
                }
            } else if (p.canHit(player) && p.hitbox.intersects(player.collisionbox)
                    && Combat.strike(p.owner, player, p.attack()).accepted()) p.onHit(player);
            if (!p.active) projectiles.remove(i);
            if (checkOutcome()) return;
        }
        if (checkOutcome()) return;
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
        checkOutcome();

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
        player.drawCombatHUD((Graphics2D) g);
        g.setColor(new Color(8, 12, 24, 210));
        g.fillRect(15, gp.height - 77, gp.width - 30, 65);
        g.setColor(Color.WHITE);
        g.setFont(font.Fonts.bold(18));
        g.drawString(objective, 25, gp.height - 55);
        g.setFont(font.Fonts.body(14));
        g.drawString("A/D  Move    Space  Jump    J  Attack    Q  Dodge    U  Dark Blister    R  Soul    B  Inventory    E  Interact    Esc  Pause", 25, gp.height - 28);
    }

}
