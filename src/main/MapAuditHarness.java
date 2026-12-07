package main;

import GameStates.PlayState;
import Map.BlacksmithHomeMap;
import Map.JewelerHomeMap;
import Map.Map;
import Map.RockyPassMap;
import Map.SporewoodValleyMap;
import Map.TheBotaneMap;
import Map.TrainingGroundMap;
import entities.Entity;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.imageio.ImageIO;

public class MapAuditHarness {
    static class Probe {
        final String label;
        final int wx;
        final int wy;
        Probe(String label, int wx, int wy) {
            this.label = label;
            this.wx = wx;
            this.wy = wy;
        }
    }

    static class Cell {
        final String label;
        final BufferedImage img;
        Cell(String label, BufferedImage img) {
            this.label = label;
            this.img = img;
        }
    }

    public static void main(String[] args) throws Exception {
        Timer watchdog = new Timer(true);
        watchdog.schedule(new TimerTask() {
            @Override
            public void run() {
                System.err.println("Watchdog 15s timeout reached. Exiting.");
                System.exit(0);
            }
        }, 15000);

        String outDir = (args.length > 0) ? args[0] : ".";
        new File(outDir).mkdirs();

        gamepanel gp = new gamepanel();
        gp.setSize(gp.width, gp.height);
        gp.smg.currentstate = gp.smg.playstate;
        PlayState ps = (PlayState) gp.smg.playstate;

        List<Cell> cells = new ArrayList<>();

        auditMap(gp, ps, new BlacksmithHomeMap(ps, gp), new Probe[] {
            new Probe("Blacksmith | GAP Props_Mid (12,10)", 640, 768),
            new Probe("Blacksmith | GAP Props_Mid (12,19)", 1216, 768),
            new Probe("Blacksmith | FLOAT Back_3 (6,14)", 896, 384),
            new Probe("Blacksmith | FLOAT Back_3 (8,10)", 640, 512)
        }, cells);

        auditMap(gp, ps, new JewelerHomeMap(ps, gp), new Probe[] {
            new Probe("Jeweler | GAP Props_Mid (12,14)", 896, 768),
            new Probe("Jeweler | GAP Props_Mid_2 (12,16)", 1024, 768),
            new Probe("Jeweler | FLOAT Back_3 (6,14)", 896, 384),
            new Probe("Jeweler | FLOAT Back_3 (9,10)", 640, 576)
        }, cells);

        auditMap(gp, ps, new RockyPassMap(ps, gp), new Probe[] {
            new Probe("RockyPass | ShadowDemon (2400,4544)", 2400, 4544),
            new Probe("RockyPass | GAP Back (53,26)", 1664, 3392),
            new Probe("RockyPass | GAP Back_2 (56,95)", 6080, 3584),
            new Probe("RockyPass | FLOAT Back_2 (56,96)", 6144, 3584),
            new Probe("RockyPass | GAP Back_2 (71,34)", 2176, 4544)
        }, cells);

        auditMap(gp, ps, new SporewoodValleyMap(ps, gp), new Probe[] {
            new Probe("Sporewood | Slime STUCK (2550,4800)", 2550, 4800),
            new Probe("Sporewood | Mushroom FLOAT (3050,4800)", 3050, 4800),
            new Probe("Sporewood | Broco FLOAT (13200,3648)", 13200, 3648),
            new Probe("Sporewood | GAP Back (44,194)", 12416, 2816),
            new Probe("Sporewood | FLOAT Back_2 (65,106)", 6784, 4160)
        }, cells);

        auditMap(gp, ps, new TheBotaneMap(ps, gp), new Probe[] {
            new Probe("Botane | SilverWolf STUCK (6450,13550)", 6450, 13550),
            new Probe("Botane | Slime FLOAT (3300,14050)", 3300, 14050),
            new Probe("Botane | Golem FLOAT (7450,13550)", 7450, 13550),
            new Probe("Botane | GAP Ground (184,166)", 10624, 11776),
            new Probe("Botane | GAP Props_Mid (210,161)", 10304, 13440),
            new Probe("Botane | FLOAT Back (188,149)", 9536, 12032)
        }, cells);

        auditMap(gp, ps, new TrainingGroundMap(ps, gp), new Probe[] {
            new Probe("Training | Obelisk FLOAT (3750,13680)", 3750, 13680),
            new Probe("Training | GAP Back_2 (196,35)", 2240, 12544),
            new Probe("Training | GAP Back_2 (212,69)", 4416, 13568),
            new Probe("Training | FLOAT Back (188,58)", 3712, 12032),
            new Probe("Training | FLOAT Back (192,26)", 1664, 12288)
        }, cells);

        BufferedImage sheet = buildContactSheet(cells, 5, 340, 250);
        File outFile = new File(outDir, "map_audit_sheet.png");
        ImageIO.write(sheet, "PNG", outFile);
        System.out.println("Wrote: " + outFile.getAbsolutePath());
        System.exit(0);
    }

    private static void auditMap(gamepanel gp, PlayState ps, Map map, Probe[] probes, List<Cell> out) {
        ps.changeMap(map, map.spawnX, map.spawnY);
        map.useDarkness = false;

        for (Entity e : ps.enemyList) {
            e.showcollisionbox = true;
        }

        ps.player.x = -2000;
        ps.player.y = -2000;

        int cropW = 340;
        int cropH = 250;

        for (Probe p : probes) {
            gp.cameraX = p.wx - gp.width / 2 + 32;
            gp.cameraY = p.wy - gp.height / 2 + 32;

            BufferedImage full = new BufferedImage(gp.width, gp.height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = full.createGraphics();
            ps.draw(g);

            int sx = p.wx - gp.cameraX;
            int sy = p.wy - gp.cameraY;
            g.setColor(new Color(255, 230, 40, 220));
            g.setStroke(new BasicStroke(2f));
            g.drawRect(sx, sy, 64, 64);
            g.drawLine(sx - 8, sy, sx + 8, sy);
            g.drawLine(sx, sy - 8, sx, sy + 8);
            g.dispose();

            int cx = Math.max(0, Math.min(gp.width - cropW, gp.width / 2 - cropW / 2));
            int cy = Math.max(0, Math.min(gp.height - cropH, gp.height / 2 - cropH / 2));
            BufferedImage copy = new BufferedImage(cropW, cropH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D cg = copy.createGraphics();
            cg.drawImage(full.getSubimage(cx, cy, cropW, cropH), 0, 0, null);
            cg.dispose();

            out.add(new Cell(p.label, copy));
        }
    }

    private static BufferedImage buildContactSheet(List<Cell> cells, int cols, int cellW, int cellH) {
        int pad = 10;
        int labelH = 24;
        int rows = (int) Math.ceil(cells.size() / (double) cols);
        int totalW = pad + cols * (cellW + pad);
        int totalH = pad + rows * (cellH + labelH + pad);

        BufferedImage out = new BufferedImage(totalW, totalH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(20, 22, 28));
        g.fillRect(0, 0, totalW, totalH);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));

        for (int i = 0; i < cells.size(); i++) {
            int r = i / cols;
            int c = i % cols;
            int x = pad + c * (cellW + pad);
            int y = pad + r * (cellH + labelH + pad);
            Cell cell = cells.get(i);

            g.setColor(new Color(38, 42, 52));
            g.fillRect(x, y, cellW, labelH);
            g.setColor(Color.WHITE);
            g.drawString(cell.label, x + 6, y + 16);
            g.drawImage(cell.img, x, y + labelH, cellW, cellH, null);
            g.setColor(new Color(90, 96, 112));
            g.drawRect(x, y, cellW, cellH + labelH);
        }

        g.dispose();
        return out;
    }
}
