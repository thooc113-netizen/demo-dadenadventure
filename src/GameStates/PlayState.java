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
import Map.RockyPassBossMap;
import Map.TheBotaneMap;
import Map.TheBotaneStage2Map;
import Map.TrainingArenaMap;

import java.util.concurrent.CopyOnWriteArrayList;

import javax.imageio.ImageIO;

import Map.TrainingGroundMap;
import Map.RockyPassMap;
import Map.SporewoodBossMap;
import Map.SporewoodValleyMap;
import Map.SunsetValleyBossMap;
import Map.SunsetValleyMap;
import Map.SunsetValleySpawnMap;
import Map.TheBotaneBossMap;
import entities.*;
import entities.Currency.currencytype;
import main.gamepanel;
import save.SaveManager;
import dialogue.DialogueManager;

public class PlayState extends GameState {
    public ArrayList<Entity> enemyList = new ArrayList<>();
    public ArrayList<DamageText> dmgtext = new ArrayList<>();
    public ArrayList<Particle> particlelist = new ArrayList<>();
    public ArrayList<Particle> envParticlelist = new ArrayList<>();
    public ArrayList<Projectile> projectiles = new ArrayList<>();
    public ArrayList<VFXDraw> bgvfx = new ArrayList<>();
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
    public int MusicStartTick = 1;
    public int tick;

    BufferedImage Darkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
    BufferedImage baseDarkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
    BufferedImage lightMask;
    HashMap<Integer, BufferedImage> lightTintCache = new HashMap<>();
    public Map currentmap;
    public DialogueManager dialogueManager;
    private boolean initialized = false;
    private static final int AUTOSAVE_INTERVAL_TICKS = 1800; // Tự động lưu mỗi 30 giây (60 FPS)
    private int autosaveTick = 0;
    private int saveToastTick = 0;

    private static final Color AMBIENT_DARK = new Color(5, 8, 22, 160);
    private static final Color MOON_COLOR = new Color(245, 190, 130);
    private static final Color PLAYER_LIGHT_COLOR = new Color(255, 50, 50);

    
    PlayState(gamepanel gp, StateManager smg) {
        super(smg, gp);
        this.dialogueManager = new DialogueManager(gp);
        GetImageClass.preloadAll();
        Map initialMap = new TrainingGroundMap(this, gp);
        changeMap(initialMap, initialMap.spawnX, initialMap.spawnY);
        initialized = true;
    }

    public void notifySaved() {
        autosaveTick = 0;
        saveToastTick = 120;
    }

    @Override
    public void enter() {
        if (smg != null) {
            smg.hasActiveSession = true;
        }
        if (currentmap != null && currentmap.bgmPath != null) {
            tick = 0;
        }
        if (currentmap instanceof TrainingGroundMap tg) {
            tg.triggerStatueIntro();
        }
    }

    public void changeMapWithTransition(Map newMap, int spawnX, int spawnY) {
        if (smg != null) {
            smg.changeMapWithTransition(newMap, spawnX, spawnY);
        } else {
            changeMap(newMap, spawnX, spawnY);
        }
    }

    public void changeMapWithTransition(Map newMap, int spawnX, int spawnY, int fadeOutTicks, int fadeInTicks) {
        if (smg != null) {
            smg.changeMapWithTransition(newMap, spawnX, spawnY, fadeOutTicks, fadeInTicks);
        } else {
            changeMap(newMap, spawnX, spawnY);
        }
    }

    public void changeMap(Map newMap, int spawnX, int spawnY) {
        if (newMap == null) return;
        tick = 0;

        // 1. Xóa toàn bộ thực thể, hiệu ứng và hạt của map trước
        enemyList.clear();
        dmgtext.clear();
        particlelist.clear();
        envParticlelist.clear();
        projectiles.clear();
        bgvfx.clear();
        vfxlist.clear();
        forevfx.clear();

        // 2. Cập nhật currentmap & khởi tạo lại TileManager theo kích thước map mới
        
        this.currentmap = newMap;
        tmg.initForMap(newMap.mapWidth, newMap.mapHeight);

        // Thứ tự loadTilesetImage PHẢI khớp 100% thứ tự <tileset> (firstgid) trong file .tmx
        int nextIndex = 0;
        nextIndex = tmg.loadTilesetImage(newMap.groundTilesetPath, nextIndex, true);   // firstgid = 1
        nextIndex = tmg.loadTilesetImage(newMap.propsTilesetPath, nextIndex, false);   // firstgid = 257
        nextIndex = tmg.loadTilesetImage(newMap.foreTilesetPath, nextIndex, false);    // firstgid = 1281
        nextIndex = tmg.loadTilesetImage(newMap.props2TilesetPath, nextIndex, false);  // firstgid = 1537 (TX Village Props_2)
        nextIndex = tmg.loadTilesetImage(newMap.props3TilesetPath, nextIndex, false);  // firstgid = 2561 (TX Village Props_3)
        nextIndex = tmg.loadTilesetImage(newMap.props4TilesetPath, nextIndex, false);  // firstgid = 3585 (TX Village Props_4)
        nextIndex = tmg.loadTilesetImage(newMap.props5TilesetPath, nextIndex, false);  // firstgid = 4609 (Cave_Background_Tileset)
        nextIndex = tmg.loadTilesetImage(newMap.props6TilesetPath, nextIndex, false);  // firstgid = 4865 (Cave_Bg_Bushes_Props)

        // 3. Nạp 10 layer từ file .tmx (Ground BẮT BUỘC giữ ở index 2 để va chạm chuẩn)
        // -- 3 lớp BG sau Ground --
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Back", 0);     // BG lớp 1 (tường/mái/nhà nguyên khối)
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Back_4", 10);  // BG bụi cây/props chồng lớp 1 (không đè grid)
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Back_5", 11);  // BG bụi cây/props chồng lớp 2 (không đè grid)
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Back_2", 5);   // BG lớp 2 (cửa, cửa sổ, đèn, banner đè lên Props_Back)
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Back_3", 6);   // BG lớp 3 (chi tiết phụ đè lên Props_Back_2)
        // -- Lớp Ground chính (có va chạm) --
        tmg.loadLayerFromTMX(newMap.tmxPath, "Ground", 2);
        // -- 3 lớp Props trên Ground (sau nhân vật) --
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Mid", 1);      // Props mặt đất lớp 1 (bàn, ghế, giếng, đe, bụi cỏ)
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Mid_2", 7);    // Props mặt đất lớp 2 (đè lên Props_Mid)
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Mid_3", 8);    // Props mặt đất lớp 3 (đồ nhỏ trên bàn/kệ)
        // -- 3 lớp Tiền cảnh --
        tmg.loadLayerFromTMX(newMap.tmxPath, "Fore_Plants", 3);    // Tiền cảnh lớp 1
        tmg.loadLayerFromTMX(newMap.tmxPath, "Fore_Overlay", 4);   // Tiền cảnh lớp 2
        tmg.loadLayerFromTMX(newMap.tmxPath, "Props_Fore", 9);     // Props tiền cảnh bổ sung (đè lên Fore_Overlay)

        // 4. Đặt vị trí spawn người chơi & đồng bộ camera
        if (player != null) {
            player.x = spawnX;
            player.y = spawnY;
            player.verticalvelocity = 0;
            player.knockbackVelocity = 0;
            player.hitlist.clear();
            player.syncCollisionBox();
            player.centerX = player.collisionbox.x + player.collisionbox.width / 2;
            player.centerY = player.collisionbox.y + player.collisionbox.height / 2;

            int maxCamX = Math.max(0, newMap.mapWidth * tmg.tilesize - gp.width);
            int maxCamY = Math.max(0, newMap.mapHeight * tmg.tilesize - gp.height);
            gp.cameraX = Math.max(0, Math.min(maxCamX, player.x - gp.width / 2));
            gp.cameraY = Math.max(0, Math.min(maxCamY, player.y - gp.height / 2));
        }

        // 5. Khởi tạo NPC, lửa trại và quái cho map mới
        newMap.onEnterMap();

        // 6. Nếu vừa dịch chuyển qua Portal thì spawn Portal thoát ở tọa độ spawn và nhả người chơi ra
        if (player != null && player.teleported) {
            player.teleported = false;
            player.centerX = player.collisionbox.x + player.collisionbox.width / 2;
            player.centerY = player.collisionbox.y + player.collisionbox.height / 2;
            NPC.Portal exitPortal = new NPC.Portal(0, 0, player.centerX, player.centerY, player, gp, NPC.Portal.PortalType.EXIT_ONLY);
            vfxlist.add(exitPortal);
            player.portal = exitPortal;
            if (player.teleportoutstate != null) {
                player.changeState(player.teleportoutstate);
            }
        }

        // [MỚI] Đổi nhạc nền theo Map và tự động lưu khi qua cổng
        if (initialized) {
            gp.bgmPlayer.stop();
            if (!SaveManager.isLoading) SaveManager.save(this);
        }
    }

    public void triggerHitstop(int frames, boolean isPriority) {
        if (frames <= 0) return;
        if (isPriority || hitstopCooldown <= 0) {
            this.hitstopFrames = Math.max(this.hitstopFrames, frames);
            this.hitstopCooldown = isPriority ? 4 : 6;
        }
    }

    public void update() {
        if (saveToastTick > 0) {
            saveToastTick--;
        }
        boolean dialogueActive = (dialogueManager != null && dialogueManager.isActive());
        if (dialogueActive) {
            dialogueManager.update();
            if (gp != null && gp.keyHandler != null) {
                gp.keyHandler.moveleft = false;
                gp.keyHandler.moveright = false;
                gp.keyHandler.jump = false;
                gp.keyHandler.run = false;
                gp.keyHandler.dash = false;
                gp.keyHandler.backdodge = false;
                gp.keyHandler.airslam = false;
                gp.keyHandler.Skillno1 = false;
                gp.keyHandler.Skillno2 = false;
                gp.keyHandler.Skillno3 = false;
                gp.keyHandler.Skillno4 = false;
                gp.keyHandler.Skillno5 = false;
                gp.keyHandler.Skillno6 = false;
                gp.keyHandler.Skillno7 = false;
                gp.keyHandler.Skillno8 = false;
                gp.keyHandler.inventory = false;
            }
        }
        if (tick < MusicStartTick) {
            tick++;
            if (tick == MusicStartTick && currentmap != null) {
                gp.bgmPlayer.playLoop(currentmap.bgmPath);
            }
        }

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
            for (int i = 0; i < envParticlelist.size(); i++) {
                Particle p = envParticlelist.get(i);
                p.update();
            }

            return;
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
            if (!(enemy instanceof DropItem) && !inActiveZone(enemy)) {
                continue;
            }
            enemy.update();
            if (playerhitbox != null && enemy.collisionbox != null) {
                if (playerhitbox.intersects(enemy.collisionbox)) {
                    int totaldmg = DamageCal.dmgCalFunc(player, enemy);
                    if (enemy.currentstate != enemy.deadstate && !player.hitlist.contains(enemy)
                            && !(enemy instanceof DropItem)) {

                        player.psmng.notifyOnHitEnemy(enemy, Math.max(1, totaldmg), DamageCal.lastHitCrit);

                        player.hitlist.add(enemy);
                        if (player.currentstate != player.atkstate && player.currentstate.selfKnockback > 0) {
                            player.knockbackVelocity = player.facingleft
                                    ? player.currentstate.selfKnockback
                                    : -player.currentstate.selfKnockback;
                        }
                        dmgtext.add(new DamageText(enemy.x, enemy.y - 100, totaldmg, DamageCal.lastHitCrit,
                                DamageCal.lastHitBlocked, gp));
                        enemy.takeDamage(totaldmg, player, true, true);
                        if (DamageCal.lastHitCrit) gp.playSound(SoundURL.CRIT_HIT);
                        if (DamageCal.lastHitBlocked) gp.playSound(SoundURL.SHIELD_BLOCK);
                        hitstopcounter = 0;
                        boolean isKill = (enemy.stats.hp <= 0);
                        boolean isHeavyAtk = (player.currentstate == player.atkno3state
                                || player.currentstate == player.atkstate
                                || player.currentstate == player.dodgeatkno2state);
                        int hsFrames = isKill ? 3 : ((DamageCal.lastHitCrit || isHeavyAtk) ? 2 : 1);
                        triggerHitstop(hsFrames, DamageCal.lastHitCrit || isKill || isHeavyAtk);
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
                        int tx = (enemy.collisionbox != null) ? enemy.centerX : enemy.x;
                        int ty = (enemy.collisionbox != null) ? (enemy.collisionbox.y - 12) : (enemy.y - 100);
                        dmgtext.add(new DamageText(tx, ty, dmg, DamageCal.lastHitCrit,
                                DamageCal.lastHitBlocked, p.element, gp));
                        enemy.takeDamage(dmg, player, true, false);
                        boolean projKill = (enemy.stats.hp <= 0);
                        if (DamageCal.lastHitCrit || projKill) {
                            triggerHitstop(projKill ? 2 : 1, projKill);
                        }
                        p.onHit(enemy);
                        if (!p.active)
                            break;
                    }
                }
            } else if (p.canHit(player)) {
                if (p.hitbox.intersects(player.collisionbox)) {
                    int dmg = DamageCal.dmgCalFunc(p.owner, player) * p.dmgmulti / 100;
                    int tx = (player.collisionbox != null) ? player.centerX : player.x;
                    int ty = (player.collisionbox != null) ? (player.collisionbox.y - 12) : (player.y - 100);
                    dmgtext.add(new DamageText(tx, ty, dmg, DamageCal.lastHitCrit,
                            DamageCal.lastHitBlocked, p.element, gp));
                    player.takeDamage(dmg, p.owner, true, true);
                    p.onHit(player);
                }
            }

            if (!p.active)
                projectiles.remove(i);
        }
        // update and remove vfx (bgvfx -> vfxlist -> forevfx)
        for (int i = bgvfx.size() - 1; i >= 0; i--) {
            if (bgvfx.get(i).isfinished) {
                bgvfx.remove(i);
            } else {
                bgvfx.get(i).update();
            }
            if (smg.currentstate != this)
                return;
        }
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
        for (int i = 0; i < envParticlelist.size(); i++) {
            envParticlelist.get(i).update();
        }
        envParticlelist.removeIf(p -> p.life <= 0);
        if (hitstopcounter == 0)
            player.update();
        else if (hitstopcounter > 0) {
            hitstopcounter--;
        }
        if (gp.mouseHandler.mouseClicked) {
            System.out.println((gp.mouseHandler.mouseX + gp.cameraX) + " " + (gp.mouseHandler.mouseY + gp.cameraY));
            gp.mouseHandler.mouseClicked = false;
        }

        if (!dialogueActive && !SaveManager.isLoading && (smg == null || !smg.isTransitioning())
                && player != null && player.currentstate != player.deadstate) {
            autosaveTick++;
            if (autosaveTick >= AUTOSAVE_INTERVAL_TICKS) {
                autosaveTick = 0;
                SaveManager.save(this);
            }
        }
    }

    public void draw(Graphics g) {
        Graphics2D gHalf = currentmap.beginHalfResWorld();
        Graphics gw = (gHalf != null) ? gHalf : g;

        currentmap.drawParralax(gw);

        // 1. Vẽ 3 lớp BG nằm sau Ground (0 -> 5 -> 6)
        tmg.drawLayer(gw, 0);  // Props_Back
        tmg.drawLayer(gw, 10); // Props_Back_4 (bụi cây/props chồng lớp sau Props_Back_2)
        tmg.drawLayer(gw, 11); // Props_Back_5 (bụi cây/props chồng lớp sau Props_Back_2)
        tmg.drawLayer(gw, 5); // Props_Back_2
        tmg.drawLayer(gw, 6); // Props_Back_3

        // 2. Vẽ lớp mặt đất chính (index 2)
        tmg.drawLayer(gw, 2); // Ground

        // 3. Vẽ 3 lớp Props trên Ground, nằm sau nhân vật (1 -> 7 -> 8)
        tmg.drawLayer(gw, 1); // Props_Mid
        tmg.drawLayer(gw, 7); // Props_Mid_2
        tmg.drawLayer(gw, 8); // Props_Mid_3

        // 4. VFX lớp nền (sau nhân vật, quái và tiền cảnh)
        for (VFXDraw vfx : bgvfx) {
            vfx.draw(gw);
        }

        // 5. VFX lớp giữa (trước nhân vật & quái, vẫn chịu ánh sáng động)
        for (VFXDraw vfx : vfxlist) {
            vfx.draw(gw);
        }

        // 6. Thực thể động: Quái -> Nhân vật -> Đạn/Tia chiêu
        for (Entity enemy : enemyList) {
            if (inActiveZone(enemy)) {
                enemy.draw(gw);
            }
        }
        player.draw(gw);
        for (Projectile p : projectiles) {
            p.draw(gw);
        }

        // 7. Vẽ 3 lớp tiền cảnh che trước nhân vật/quái (3 -> 4 -> 9)
        tmg.drawLayer(gw, 3); // Fore_Plants
        tmg.drawLayer(gw, 4); // Fore_Overlay
        tmg.drawLayer(gw, 9); // Props_Fore

        // 8. Ánh sáng động & Bóng tối (phủ lên toàn bộ map, quái, nhân vật, tiền cảnh) + Cột nắng
        currentmap.drawDynamicLight(gw);

        // 9. VFX tiền cảnh & hạt tự phát sáng (vẽ SAU Darkness để chiêu thức & đom đóm rực rỡ tối đa)
        for (VFXDraw vfx : forevfx) {
            vfx.draw(gw);
        }
        for (int i = 0; i < particlelist.size(); i++) {
            particlelist.get(i).draw(gw);
        }
        if (!envParticlelist.isEmpty()) {
            Graphics2D gPart = currentmap.beginPixelParticles();
            Graphics gpTarget = (gPart != null) ? gPart : gw;
            for (int i = 0; i < envParticlelist.size(); i++) {
                envParticlelist.get(i).draw(gpTarget);
            }
            if (gPart != null) {
                currentmap.endPixelParticles(gw, gPart);
            }
        }
        if (gHalf != null) {
            gHalf.dispose();
        }

        // Cộng Additive THẬT vào pixel thế giới (640x360) rồi phóng lên màn hình g (1280x720)
        currentmap.drawAdditiveGlow(g);

        // Vẽ DamageText sắc nét ở độ phân giải gốc 1280x720
        for (int i = 0; i < dmgtext.size(); i++) {
            DamageText text = dmgtext.get(i);
            text.draw(g);
        }

        if (dialogueManager != null) {
            dialogueManager.draw((Graphics2D) g);
        }

        if (saveToastTick > 0) {
            Graphics2D g2 = (Graphics2D) g;
            float alpha = (saveToastTick < 30) ? (saveToastTick / 30f) : 1f;
            java.awt.Composite oldComp = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
            g2.setFont(font.Fonts.get(font.Fonts.font1, java.awt.Font.BOLD, 13f));
            String msg = "Game Saved";
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(msg);
            int bx = gp.width - tw - 36;
            int by = gp.height - 38;
            g2.setColor(new Color(10, 12, 20, 190));
            g2.fillRoundRect(bx - 10, by - 16, tw + 20, 24, 8, 8);
            g2.setColor(new Color(235, 205, 130));
            g2.drawString(msg, bx, by);
            g2.setComposite(oldComp);
        }
    }


    private boolean inActiveZone(Entity e) {
        if (e == null) return false;
        int camCenterX = gp.cameraX + gp.width / 2;
        int camCenterY = gp.cameraY + gp.height / 2;
        return Math.abs(e.x - camCenterX) <= gp.width * 0.75
            && Math.abs(e.y - camCenterY) <= gp.height * 0.75;
    }

}
