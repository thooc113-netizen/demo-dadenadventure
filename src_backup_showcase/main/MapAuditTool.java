package main;

import tiles.TileManager;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Offscreen visual audit tool: renders playable terrain strips for every map
 * using TileManager and PlayState's exact layer/tileset order, draws a 10-tile
 * (col, row) coordinate grid, and exits with System.exit(0).
 */
public class MapAuditTool {
    private static final int TILE_PX = 32;
    private static final int HEADER_H = 24;
    private static final int MARGIN_L = 36;
    private static final int MARGIN_R = 16;
    private static final int STRIP_GAP = 12;
    private static final int[] DRAW_ORDER = {0, 5, 6, 2, 1, 7, 8, 3, 4, 9};

    private static class MapSpec {
        final String name, tmx, ground, props, fore, props2, props3, props4, props5, props6;
        final int w, h;

        MapSpec(String name, int w, int h, String tmx,
        String ground, String props, String fore,
        String props2, String props3, String props4, String props5, String props6) {
            this.name = name;
            this.w = w;
            this.h = h;
            this.tmx = tmx;
            this.ground = ground;
            this.props = props;
            this.fore = fore;
            this.props2 = props2;
            this.props3 = props3;
            this.props4 = props4;
            this.props5 = props5;
            this.props6 = props6;
        }
    }

    public static void main(String[] args) throws Exception {
        long t0 = System.currentTimeMillis();
        System.setProperty("java.awt.headless", "true");

        MapSpec[] specs = {
            new MapSpec("TrainingGroundMap", 112, 228, "/Map/TrainingGround/TrainingGround.tmx",
            "/Map/TrainingGround/TX Tileset Ground_DarkForest.png",
            "/Map/TrainingGround/TX Village Props.png",
            "/Map/TrainingGround/fore_DarkForest.png",
            "/Map/TrainingGround/TX Village Props_2.png",
            "/Map/TrainingGround/TX Village Props_3.png",
            "/Map/TrainingGround/TX Village Props_4.png",
            "/Map/TrainingGround/Cave_Background_Tileset.png",
            "/Map/TrainingGround/Cave_Bg_Bushes_Props.png"),
            new MapSpec("SunsetValleyMap", 200, 250, "/Map/SunsetValley/TrainingGround.tmx",
            "/Map/SunsetValley/TX Tileset Ground_DarkForest.png",
            "/Map/SunsetValley/TX Village Props.png",
            "/Map/SunsetValley/fore_DarkForest.png",
            "/Map/SunsetValley/TX Village Props_2.png",
            "/Map/SunsetValley/TX Village Props_3.png",
            null, null, null),
            new MapSpec("TheBotaneMap", 200, 250, "/Map/TheBotane/TheBotane.tmx",
            "/Map/TheBotane/TX Tileset Ground_DarkForest.png",
            "/Map/TheBotane/TX Village Props.png",
            "/Map/TheBotane/fore_DarkForest.png",
            "/Map/TheBotane/TX Village Props_2.png",
            "/Map/TheBotane/TX Village Props_3.png",
            "/Map/TheBotane/TX Village Props_4.png",
            "/Map/TheBotane/Cave_Background_Tileset.png",
            "/Map/TheBotane/Cave_Bg_Bushes_Props.png"),
            new MapSpec("RockyPassMap", 240, 96, "/Map/RockyPass/RockyPass.tmx",
            "/Map/RockyPass/RockyPass_Ground.png",
            "/Map/RockyPass/RockyPass_BackWall_Mid.png",
            "/Map/RockyPass/RockyPass_BackWall_Far.png",
            "/Map/RockyPass/RockyPass_FloraProps.png",
            null, null, null, null),
            new MapSpec("SporewoodValleyMap", 260, 104, "/Map/SporewoodValley/SporewoodValley.tmx",
            "/Map/SporewoodValley/Sporewood_Ground.png",
            "/Map/SporewoodValley/Sporewood_ArchBack.png",
            "/Map/SporewoodValley/Sporewood_FloraProps.png",
            null, null, null, null, null),
            new MapSpec("BlacksmithHomeMap", 32, 20, "/Map/BlacksmithHome/BlacksmithHome.tmx",
            "/Map/BlacksmithHome/TX Tileset Ground_Interior.png",
            "/Map/BlacksmithHome/TX Village Props.png",
            "/Map/BlacksmithHome/fore_DarkForest.png",
            "/Map/BlacksmithHome/TX Village Props_2.png",
            "/Map/BlacksmithHome/TX Village Props_3.png",
            "/Map/BlacksmithHome/TX Village Props_4.png",
            "/Map/BlacksmithHome/Cave_Background_Tileset.png",
            "/Map/BlacksmithHome/Interior_Props.png"),
            new MapSpec("JewelerHomeMap", 32, 20, "/Map/JewelerHome/JewelerHome.tmx",
            "/Map/JewelerHome/TX Tileset Ground_Wood_Interior.png",
            "/Map/JewelerHome/TX Village Props.png",
            "/Map/JewelerHome/fore_DarkForest.png",
            "/Map/JewelerHome/TX Village Props_2.png",
            "/Map/JewelerHome/TX Village Props_3.png",
            "/Map/JewelerHome/TX Village Props_4.png",
            "/Map/JewelerHome/Cave_Background_Tileset.png",
            "/Map/JewelerHome/Interior_Props.png")
        };

        File outDir = new File("audit_maps");
        if (!outDir.exists()) outDir.mkdirs();

        for (MapSpec spec : specs) {
            exportMapAudit(spec, outDir);
        }

        long elapsed = System.currentTimeMillis() - t0;
        System.out.println("Done in " + elapsed + " ms.");
        System.exit(0);
    }

    private static void exportMapAudit(MapSpec spec, File outDir) throws Exception {
        TileManager tmg = new TileManager(null, spec.w, spec.h);
        int nextIndex = 0;
        nextIndex = tmg.loadTilesetImage(spec.ground, nextIndex, true);
        nextIndex = tmg.loadTilesetImage(spec.props, nextIndex, false);
        nextIndex = tmg.loadTilesetImage(spec.fore, nextIndex, false);
        nextIndex = tmg.loadTilesetImage(spec.props2, nextIndex, false);
        nextIndex = tmg.loadTilesetImage(spec.props3, nextIndex, false);
        nextIndex = tmg.loadTilesetImage(spec.props4, nextIndex, false);
        nextIndex = tmg.loadTilesetImage(spec.props5, nextIndex, false);
        nextIndex = tmg.loadTilesetImage(spec.props6, nextIndex, false);

        tmg.loadLayerFromTMX(spec.tmx, "Props_Back", 0);
        tmg.loadLayerFromTMX(spec.tmx, "Props_Back_2", 5);
        tmg.loadLayerFromTMX(spec.tmx, "Props_Back_3", 6);
        tmg.loadLayerFromTMX(spec.tmx, "Ground", 2);
        tmg.loadLayerFromTMX(spec.tmx, "Props_Mid", 1);
        tmg.loadLayerFromTMX(spec.tmx, "Props_Mid_2", 7);
        tmg.loadLayerFromTMX(spec.tmx, "Props_Mid_3", 8);
        tmg.loadLayerFromTMX(spec.tmx, "Fore_Plants", 3);
        tmg.loadLayerFromTMX(spec.tmx, "Fore_Overlay", 4);
        tmg.loadLayerFromTMX(spec.tmx, "Props_Fore", 9);

        int minRow = spec.h - 1;
        int maxRow = 0;
        boolean smallMap = (spec.h <= 30);
        int prevGroundCount = -1;

        for (int r = 0; r < spec.h; r++) {
            boolean anyFgOrMidProp = false;
            boolean anyTileAtAll = false;
            int groundCount = 0;
            for (int c = 0; c < spec.w; c++) {
                if (tmg.mapLayers[2][r][c] > 0) {
                    groundCount++;
                    anyTileAtAll = true;
                }
                for (int l : new int[]{1, 7, 8, 3, 4, 9}) {
                    if (tmg.mapLayers[l][r][c] > 0) {
                        anyFgOrMidProp = true;
                        anyTileAtAll = true;
                    }
                }
                if (smallMap) {
                    for (int l : new int[]{0, 5, 6}) {
                        if (tmg.mapLayers[l][r][c] > 0) anyTileAtAll = true;
                    }
                }
            }
            boolean terrainChanged = (prevGroundCount != -1 && groundCount != prevGroundCount);
            prevGroundCount = groundCount;
            boolean active = smallMap
            ? anyTileAtAll
            : (anyFgOrMidProp || terrainChanged);
            if (active) {
                if (r < minRow) minRow = r;
                if (r > maxRow) maxRow = r;
            }
        }

        if (maxRow < minRow) {
            minRow = 0;
            maxRow = spec.h - 1;
        }
        minRow = Math.max(0, minRow - (smallMap ? 2 : 6));
        maxRow = Math.min(spec.h - 1, maxRow + 4);
        int visibleRows = maxRow - minRow + 1;

        int numStrips = (spec.w <= 60) ? 1 : (spec.w <= 140 ? 3 : 4);
        int colsPerStrip = (int) Math.ceil((double) spec.w / numStrips);
        int stripH = HEADER_H + visibleRows * TILE_PX;

        int maxStripsPerFile = (numStrips * (stripH + STRIP_GAP) > 4500 && numStrips >= 2)
        ? (numStrips + 1) / 2
        : numStrips;

        int fileIdx = 1;
        for (int sStart = 0; sStart < numStrips; sStart += maxStripsPerFile) {
            int sEnd = Math.min(numStrips, sStart + maxStripsPerFile);
            int count = sEnd - sStart;
            int imgW = MARGIN_L + colsPerStrip * TILE_PX + MARGIN_R;
            int imgH = count * stripH + (count - 1) * STRIP_GAP + 16;

            BufferedImage out = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.setColor(new Color(18, 22, 30));
            g.fillRect(0, 0, imgW, imgH);
            g.setFont(new Font("Consolas", Font.BOLD, 12));

            for (int s = sStart; s < sEnd; s++) {
                int localIdx = s - sStart;
                int yOffset = localIdx * (stripH + STRIP_GAP) + 8;
                int colStart = s * colsPerStrip;
                int colEnd = Math.min(spec.w - 1, (s + 1) * colsPerStrip - 1);
                int stripCols = colEnd - colStart + 1;

                g.setColor(new Color(34, 42, 58));
                g.fillRect(MARGIN_L, yOffset, stripCols * TILE_PX, HEADER_H);
                g.setColor(new Color(230, 240, 255));
                g.drawString(String.format("%s | Strip %d/%d | col %d..%d | row %d..%d",
                spec.name, s + 1, numStrips, colStart, colEnd, minRow, maxRow),
                MARGIN_L + 8, yOffset + 16);

                int mapY0 = yOffset + HEADER_H;
                g.setColor(new Color(32, 40, 56));
                g.fillRect(MARGIN_L, mapY0, stripCols * TILE_PX, visibleRows * TILE_PX);

                for (int layer : DRAW_ORDER) {
                    for (int r = minRow; r <= maxRow; r++) {
                        int py = mapY0 + (r - minRow) * TILE_PX;
                        for (int c = colStart; c <= colEnd; c++) {
                            int tileNum = tmg.mapLayers[layer][r][c];
                            if (tileNum > 0 && tileNum < tmg.tile.length && tmg.tile[tileNum] != null
                            && tmg.tile[tileNum].tileimage != null) {
                                int px = MARGIN_L + (c - colStart) * TILE_PX;
                                g.drawImage(tmg.tile[tileNum].tileimage, px, py, TILE_PX, TILE_PX, null);
                            }
                        }
                    }
                }

                Stroke oldStroke = g.getStroke();
                g.setStroke(new BasicStroke(1f));
                for (int c = colStart; c <= colEnd + 1; c++) {
                    if (c % 10 == 0) {
                        int px = MARGIN_L + (c - colStart) * TILE_PX;
                        g.setColor(new Color(0, 220, 255, 75));
                        g.drawLine(px, mapY0, px, mapY0 + visibleRows * TILE_PX);
                        if (c <= colEnd) {
                            g.setColor(new Color(140, 240, 255, 220));
                            g.drawString("c" + c, px + 2, mapY0 + 13);
                        }
                    }
                }
                for (int r = minRow; r <= maxRow; r++) {
                    if (r % 10 == 0) {
                        int py = mapY0 + (r - minRow) * TILE_PX;
                        g.setColor(new Color(255, 215, 0, 75));
                        g.drawLine(MARGIN_L, py, MARGIN_L + stripCols * TILE_PX, py);
                        g.setColor(new Color(255, 225, 110, 230));
                        g.drawString("r" + r, 4, py + 12);
                    }
                }
                g.setStroke(oldStroke);
            }

            g.dispose();
            String suffix = (maxStripsPerFile < numStrips) ? ("_" + fileIdx) : "";
            File outFile = new File(outDir, "audit_" + spec.name + suffix + ".png");
            ImageIO.write(out, "png", outFile);
            System.out.println("Wrote " + outFile.getPath() + " (" + imgW + "x" + imgH + ", rows " + minRow + ".." + maxRow + ")");
            fileIdx++;
        }
    }
}
