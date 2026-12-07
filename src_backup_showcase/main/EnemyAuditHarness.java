package main;

import GameStates.PlayState;
import entities.Broco;
import entities.Djuac2;
import entities.Enemy;
import entities.Entity;
import entities.Playertest;
import entities.ShadowDemon;
import entities.SpearKnight;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.imageio.ImageIO;
import states.State;

public class EnemyAuditHarness {
    static class Cell {
        final String label;
        final BufferedImage img;
        Cell(String label, BufferedImage img) {
            this.label = label;
            this.img = img;
        }
    }

    public static void main(String[] args) throws Exception {
        String outDir = (args.length > 0) ? args[0] : ".";
        new File(outDir).mkdirs();

        gamepanel gp = new gamepanel();
        gp.setSize(gp.width, gp.height);

        Timer watchdog = new Timer(true);
        watchdog.schedule(new TimerTask() {
            @Override
            public void run() {
                System.err.println("Watchdog 5s timeout reached. Exiting.");
                System.exit(0);
            }
        }, 5000);
        gp.smg.currentstate = gp.smg.playstate;
        PlayState ps = (PlayState) gp.smg.playstate;

        int tileSize = ps.tmg.tilesize;
        int startCol = Math.max(2, ps.currentmap.spawnX / tileSize);
        int groundY = findGroundY(ps, startCol, ps.currentmap.spawnY);
        int baseX = startCol * tileSize + 64;

        ps.enemyList.clear();
        ps.projectiles.clear();
        ps.vfxlist.clear();

        Playertest player = ps.player;
        player.x = baseX;
        player.y = groundY;
        player.verticalvelocity = 0;
        player.facingleft = false;
        player.showcollisionbox = true;
        player.showhitbox = true;

        Broco broco = new Broco(gp, baseX + 180, groundY, 110, 160, 1);
        ShadowDemon shadowDemon = new ShadowDemon(gp, baseX + 400, groundY, 100, 175, 1);
        SpearKnight spearKnight = new SpearKnight(gp, baseX + 620, groundY, 90, 156, 1);
        Djuac2 djuac2 = new Djuac2(gp, baseX + 840, groundY, 120, 190, 1);

        Enemy[] enemies = { broco, shadowDemon, spearKnight, djuac2 };
        for (Enemy e : enemies) {
            e.showcollisionbox = true;
            e.showhitbox = true;
            e.facingleft = true;
            e.finalfacing = true;
            ps.enemyList.add(e);
        }

        for (int i = 0; i < 8; i++) {
            for (Enemy e : enemies) {
                e.update();
            }
            player.update();
        }

        List<Cell> sheet1 = new ArrayList<>();

        sheet1.add(captureWide(gp, ps, baseX + 430, groundY - 90, 1120, 360,
        "Scale Lineup: Player | Broco | ShadowDemon | SpearKnight | Djuac2"));

        broco.changeState(broco.walkstate);
        stepEntity(broco, 12);
        sheet1.add(captureEntity(gp, ps, player, broco, "Broco - Walk"));

        broco.changeState(broco.enemyatkno2state);
        stepEntity(broco, 2);
        sheet1.add(captureEntity(gp, ps, player, broco, "Broco - Block"));

        broco.changeState(broco.enemyatkno1state);
        stepUntilFrame(broco, broco.enemyatkno1state, 39, 200);
        sheet1.add(captureEntity(gp, ps, player, broco, "Broco - Attack (f" + broco.currentstate.currentframe + ")"));

        broco.changeState(broco.enemyatkno2state);
        stepEntity(broco, 1);
        broco.takeDamage(50, player, true, true);
        stepUntilFrame(broco, broco.enemyatkno3state, 13, 120);
        sheet1.add(captureEntity(gp, ps, player, broco, "Broco - Counter (f" + broco.currentstate.currentframe + ")"));

        shadowDemon.changeState(shadowDemon.walkstate);
        stepEntity(shadowDemon, 10);
        sheet1.add(captureEntity(gp, ps, player, shadowDemon, "ShadowDemon - Walk"));

        shadowDemon.changeState(shadowDemon.enemyatkno1state);
        stepUntilFrame(shadowDemon, shadowDemon.enemyatkno1state, 3, 60);
        sheet1.add(captureEntity(gp, ps, player, shadowDemon, "ShadowDemon - Windup (f" + shadowDemon.currentstate.currentframe + ")"));

        stepUntilFrame(shadowDemon, shadowDemon.enemyatkno1state, 7, 60);
        sheet1.add(captureEntity(gp, ps, player, shadowDemon, "ShadowDemon - Attack1 (f" + shadowDemon.currentstate.currentframe + ")"));

        stepUntilFrame(shadowDemon, shadowDemon.enemyatkno1state, 19, 120);
        sheet1.add(captureEntity(gp, ps, player, shadowDemon, "ShadowDemon - Attack2 (f" + shadowDemon.currentstate.currentframe + ")"));

        List<Cell> sheet2 = new ArrayList<>();

        spearKnight.changeState(spearKnight.walkstate);
        stepEntity(spearKnight, 10);
        sheet2.add(captureEntity(gp, ps, player, spearKnight, "SpearKnight - Walk"));

        spearKnight.changeState(spearKnight.enemyatkno1state);
        stepUntilFrame(spearKnight, spearKnight.enemyatkno1state, 3, 60);
        sheet2.add(captureEntity(gp, ps, player, spearKnight, "SpearKnight - Windup (f" + spearKnight.currentstate.currentframe + ")"));

        stepUntilFrame(spearKnight, spearKnight.enemyatkno1state, 5, 60);
        sheet2.add(captureEntity(gp, ps, player, spearKnight, "SpearKnight - Thrust (f" + spearKnight.currentstate.currentframe + ")"));

        spearKnight.changeState(spearKnight.enemyatkno2state);
        stepUntilFrame(spearKnight, spearKnight.enemyatkno2state, 9, 80);
        sheet2.add(captureEntity(gp, ps, player, spearKnight, "SpearKnight - Sweep (f" + spearKnight.currentstate.currentframe + ")"));

        djuac2.changeState(djuac2.walkstate);
        stepEntity(djuac2, 10);
        sheet2.add(captureEntity(gp, ps, player, djuac2, "Djuac2 - Walk"));

        djuac2.takeDamage(30, player, true, true);
        stepEntity(djuac2, 4);
        sheet2.add(captureEntity(gp, ps, player, djuac2, "Djuac2 - Block (f" + djuac2.currentstate.currentframe + ")"));

        djuac2.changeState(djuac2.enemyatkno1state);
        stepUntilFrame(djuac2, djuac2.enemyatkno1state, 10, 80);
        sheet2.add(captureEntity(gp, ps, player, djuac2, "Djuac2 - Attack (f" + djuac2.currentstate.currentframe + ")"));

        djuac2.takeDamage(30, player, true, true);
        djuac2.takeDamage(30, player, true, true);
        stepUntilFrame(djuac2, djuac2.enemyatkno3state, 14, 100);
        sheet2.add(captureEntity(gp, ps, player, djuac2, "Djuac2 - Break (f" + djuac2.currentstate.currentframe + ")"));

        BufferedImage img1 = buildContactSheet(sheet1, 2);
        BufferedImage img2 = buildContactSheet(sheet2, 2);

        File f1 = new File(outDir, "enemy_audit_sheet1.png");
        File f2 = new File(outDir, "enemy_audit_sheet2.png");
        ImageIO.write(img1, "PNG", f1);
        ImageIO.write(img2, "PNG", f2);

        System.out.println("Wrote: " + f1.getAbsolutePath());
        System.out.println("Wrote: " + f2.getAbsolutePath());
        System.exit(0);
    }

    private static int findGroundY(PlayState ps, int col, int approxY) {
        int ts = ps.tmg.tilesize;
        int startRow = Math.max(0, approxY / ts);
        for (int r = startRow; r < ps.tmg.maxWorldRow; r++) {
            int tileId = ps.tmg.mapLayers[2][r][col];
            if (ps.tmg.tile[tileId].collision) {
                return r * ts;
            }
        }
        return approxY;
    }

    private static void stepEntity(Entity e, int ticks) {
        for (int i = 0; i < ticks; i++) {
            if (e.currentstate != null) {
                e.currentstate.update();
            }
        }
    }

    private static void stepUntilFrame(Entity e, State targetState, int targetFrame, int maxTicks) {
        for (int i = 0; i < maxTicks; i++) {
            if (e.currentstate == targetState && e.currentstate.currentframe >= targetFrame) {
                return;
            }
            if (e.currentstate != null) {
                e.currentstate.update();
            }
        }
    }

    private static Cell captureEntity(gamepanel gp, PlayState ps, Playertest player, Enemy e, String title) {
        player.x = e.centerX - 180;
        player.y = e.y;

        gp.cameraX = e.centerX - gp.width / 2;
        gp.cameraY = e.y - gp.height / 2 - 70;

        BufferedImage full = new BufferedImage(gp.width, gp.height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = full.createGraphics();
        ps.draw(g);
        g.dispose();

        int cropW = 460;
        int cropH = 340;
        int sx = Math.max(0, Math.min(gp.width - cropW, (e.centerX - gp.cameraX) - cropW / 2));
        int sy = Math.max(0, Math.min(gp.height - cropH, (e.y - gp.cameraY) - cropH + 70));
        BufferedImage cropped = full.getSubimage(sx, sy, cropW, cropH);

        BufferedImage copy = new BufferedImage(cropW, cropH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D cg = copy.createGraphics();
        cg.drawImage(cropped, 0, 0, null);
        cg.dispose();

        Rectangle hb = (e.currentstate != null) ? e.currentstate.hitbox : null;
        String hbInfo = (hb == null) ? "hitbox=null" : ("hitbox=" + hb.width + "x" + hb.height);
        return new Cell(title + " | " + hbInfo, copy);
    }

    private static Cell captureWide(gamepanel gp, PlayState ps, int centerX, int centerY, int cropW, int cropH, String title) {
        gp.cameraX = centerX - gp.width / 2;
        gp.cameraY = centerY - gp.height / 2;

        BufferedImage full = new BufferedImage(gp.width, gp.height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = full.createGraphics();
        ps.draw(g);
        g.dispose();

        int sx = Math.max(0, Math.min(gp.width - cropW, gp.width / 2 - cropW / 2));
        int sy = Math.max(0, Math.min(gp.height - cropH, gp.height / 2 - cropH / 2));
        BufferedImage copy = new BufferedImage(cropW, cropH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D cg = copy.createGraphics();
        cg.drawImage(full.getSubimage(sx, sy, cropW, cropH), 0, 0, null);
        cg.dispose();
        return new Cell(title, copy);
    }

    private static BufferedImage buildContactSheet(List<Cell> cells, int cols) {
        int pad = 12;
        int labelH = 26;
        int cellW = 460;
        int cellH = 340;

        boolean hasWideFirst = !cells.isEmpty() && cells.get(0).img.getWidth() > cellW;
        int startIdx = hasWideFirst ? 1 : 0;
        int gridCount = cells.size() - startIdx;
        int gridRows = (int) Math.ceil(gridCount / (double) cols);

        int totalW = Math.max(cols * cellW + (cols + 1) * pad,
        hasWideFirst ? cells.get(0).img.getWidth() + 2 * pad : 0);
        int topH = hasWideFirst ? (cells.get(0).img.getHeight() + labelH + pad) : 0;
        int totalH = pad + topH + gridRows * (cellH + labelH + pad);

        BufferedImage out = new BufferedImage(totalW, totalH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(22, 24, 30));
        g.fillRect(0, 0, totalW, totalH);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));

        int yCursor = pad;
        if (hasWideFirst) {
            Cell c = cells.get(0);
            drawCell(g, c, pad, yCursor, c.img.getWidth(), c.img.getHeight(), labelH);
            yCursor += c.img.getHeight() + labelH + pad;
        }

        for (int i = startIdx; i < cells.size(); i++) {
            int idx = i - startIdx;
            int r = idx / cols;
            int col = idx % cols;
            int x = pad + col * (cellW + pad);
            int y = yCursor + r * (cellH + labelH + pad);
            drawCell(g, cells.get(i), x, y, cellW, cellH, labelH);
        }

        g.dispose();
        return out;
    }

    private static void drawCell(Graphics2D g, Cell c, int x, int y, int w, int h, int labelH) {
        g.setColor(new Color(38, 42, 52));
        g.fillRect(x, y, w, labelH);
        g.setColor(Color.WHITE);
        g.drawString(c.label, x + 8, y + 18);
        g.drawImage(c.img, x, y + labelH, w, h, null);
        g.setColor(new Color(90, 96, 112));
        g.drawRect(x, y, w, h + labelH);
    }
}
