package Map;

import entities.*;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.Obelisk;
import entities.Broco;
import entities.Bush;
import entities.Golem;
import entities.Imp;
import entities.Mushroom;
import entities.PoisonSkull;
import entities.SilverWolf;
import entities.Slime;
import entities.TheEye;
import main.gamepanel;

public class TheBotaneMap extends Map {

    private static final int[][] TORCH_LIGHTS = {
        { 9568, 12112 },
        { 2464, 12304 },
        { 11616, 13072 },
        { 11936, 13072 },
        { 6432, 13200 },
        { 9120, 13328 },
        { 6880, 13584 },
        { 7264, 13584 },
        { 1056, 13776 },
        { 3552, 14096 },
        { 4768, 14096 }
    };

    private static final int[][] LANTERN_LIGHTS = {
        { 4960, 11804 },
        { 7776, 11804 },
        { 11296, 11932 },
        { 4256, 12188 },
        { 7776, 12572 },
        { 11296, 12700 },
        { 4960, 12764 },
        { 9888, 12892 },
        { 9184, 13084 },
        { 1440, 13532 },
        { 4960, 13596 },
        { 6368, 13596 },
        { 2848, 13916 }
    };

    private static final int[][] CRYSTAL_CYAN_LIGHTS = {
        { 1312, 12256 },
        { 10400, 12256 },
        { 11424, 13216 },
        { 7968, 13344 },
        { 10656, 13472 },
        { 6304, 13728 },
        { 2208, 13920 },
        { 4384, 14240 }
    };

    private static final int[][] CRYSTAL_RED_LIGHTS = {
        { 9312, 13472 },
        { 6496, 13728 },
        { 3680, 14240 }
    };

    private static final int[][] GLOWING_MUSHROOMS = {
        { 10656, 12136 },
        { 3360, 12200 },
        { 6688, 12264 },
        { 10272, 12264 },
        { 1824, 12712 },
        { 11680, 13224 },
        { 4896, 13352 },
        { 6304, 13352 },
        { 8736, 13480 },
        { 10912, 13480 },
        { 5152, 13736 },
        { 6560, 13736 },
        { 7968, 13736 },
        { 3616, 14248 }
    };

    // Các ô cửa vách hang mở ra bên ngoài: { worldX, worldY, punchRadius, glowRadius }
    private static final int[][] CAVE_OPENING_LIGHTS = {
        { 1856, 13760, 48, 210 },
        { 3968, 14080, 56, 240 },
        { 2496, 12032, 46, 200 },
        { 7040, 13380, 75, 300 },
        { 9536, 11968, 46, 200 },
        { 10112, 13056, 48, 210 }
    };

    private static final int STATUE_X = 7072;
    private static final int STATUE_Y = 13632;
    private static final int BEAM_DAIS_Y = 13760;

    private static final Color TORCH_TINT         = new Color(255, 190, 105);
    private static final Color LANTERN_TINT       = new Color(255, 210, 135);
    private static final Color CRYSTAL_CYAN_TINT  = new Color(95, 225, 255);
    private static final Color CRYSTAL_RED_TINT   = new Color(255, 85, 115);
    private static final Color OPENING_LIGHT_TINT = new Color(155, 232, 188);
    private static final Color SUNBEAM_TINT       = new Color(255, 238, 185);
    private static final Color OBELISK_TINT       = new Color(135, 235, 205);

    private static final java.util.Map<Integer, BufferedImage> BRIGHT_TINT_CACHE = new java.util.HashMap<>();

    public TheBotaneMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.bgmPath = "/Music/the_botane.mp3"; // [MỚI] Nhạc nền cố định của TheBotaneMap
        this.name = "The botane";
        this.mapWidth = 200;
        this.mapHeight = 250;
        this.spawnX = 1280;
        this.spawnY = 13880;

        this.beamOriginX = 6960;
        this.beamOriginY = 11400; // Open skylight air above Sanctuary
        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/TheBotane/TheBotane.tmx";
        this.groundTilesetPath = "/Map/TheBotane/TX Tileset Ground_DarkForest.png";
        this.foreTilesetPath = "/Map/TheBotane/fore_DarkForest.png";
        this.propsTilesetPath = "/Map/TheBotane/TX Village Props.png";
        this.props2TilesetPath = "/Map/TheBotane/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/TheBotane/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/TheBotane/TX Village Props_4.png";
        this.props5TilesetPath = "/Map/TheBotane/Cave_Background_Tileset.png";
        this.props6TilesetPath = "/Map/TheBotane/Cave_Bg_Bushes_Props.png";

        this.background = new BufferedImage[12];
        this.parallaxScale = 1.45;
        this.parallaxFactors = new double[] { 0.01, 0.03, 0.06, 0.09, 0.12, 0.15, 0.18, 0.21, 0.24, 0.28, 0.32, 0.36 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 1.0f, 1.0f, 0.85f, 1.0f, 1.0f, 0.85f, 1.0f, 1.0f, 1.0f, 1.0f };

        // Môi trường đom đóm ấm áp trong hang động thung lũng
        this.firefly = true;
        this.fireflytick = 8;
        this.voidSpores = false;
        this.rain = false;
        this.embers = false;
        this.fallingLeaves = false;

        this.dropQualityBonus = 1.10;
        this.dropItemPool = new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 87, 88, 89, 90, 91, 92, 41, 42, 47, 48, 53, 54, 55, 59, 60, 64, 65, 69, 70, 74, 75, 201, 202, 206, 211, 226 , 231 };
        loadBackGround();
    }

    @Override
    public void initLights() {
        super.initLights();
        if (baseDarkness == null) return;

        // Phủ lớp bóng tối trầm ấm (warm muted umber-moss veil) lên toàn bộ hang động
        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(AlphaComposite.Src);
        LinearGradientPaint warmCaveVeil = new LinearGradientPaint(
                0, 0, 0, lightMapH,
                new float[] { 0.0f, 0.55f, 1.0f },
                new Color[] {
                    new Color(14, 22, 30, 88),
                    new Color(10, 18, 26, 108),
                    new Color(8, 14, 22, 126)
                });
        gBase.setPaint(warmCaveVeil);
        gBase.fillRect(0, 0, lightMapW, lightMapH);

        gBase.setComposite(AlphaComposite.SrcOver);
        float[] vigDist = { 0.0f, 0.72f, 1.0f };
        Color[] vigColors = {
            new Color(0, 0, 0, 0),
            new Color(10, 6, 4, 16),
            new Color(8, 4, 4, 64)
        };
        gBase.setPaint(new RadialGradientPaint(
                lightMapW / 2f, lightMapH / 2f, Math.max(lightMapW, lightMapH) * 0.65f, vigDist, vigColors));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    private static BufferedImage getBrightLightTint(Color c) {
        int r = c.getRed(), g = c.getGreen(), b = c.getBlue();
        int rgbKey = ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
        BufferedImage cached = BRIGHT_TINT_CACHE.get(rgbKey);
        if (cached != null) return cached;
        int baseRadius = 64;
        int size = baseRadius * 2;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        int coreR = Math.min(255, r + 110);
        int coreG = Math.min(255, g + 110);
        int coreB = Math.min(255, b + 110);
        float[] dist = { 0.0f, 0.22f, 0.48f, 0.76f, 1.0f };
        Color[] colors = {
            new Color(coreR, coreG, coreB, 245),
            new Color(r, g, b, 195),
            new Color(r, g, b, 115),
            new Color(r, g, b, 42),
            new Color(r, g, b, 0)
        };
        g2.setPaint(new RadialGradientPaint(baseRadius, baseRadius, baseRadius, dist, colors));
        g2.fillOval(0, 0, size, size);
        g2.dispose();
        BRIGHT_TINT_CACHE.put(rgbKey, img);
        return img;
    }

    private void addBrightGlowWorld(int worldX, int worldY, int worldRadius, Color color, float intensity) {
        if (glowBuffer == null || color == null || worldRadius <= 0 || intensity <= 0f) return;
        int scale = USE_HALF_RES_WORLD_ADDITIVE ? LIGHT_SCALE : GLOW_SCALE;
        int bufW = USE_HALF_RES_WORLD_ADDITIVE ? lightMapW : glowW;
        int bufH = USE_HALF_RES_WORLD_ADDITIVE ? lightMapH : glowH;
        int cx = (worldX - gp.cameraX) / scale;
        int cy = (worldY - gp.cameraY) / scale;
        int r = Math.max(2, worldRadius / scale);
        if (cx + r < 0 || cx - r >= bufW || cy + r < 0 || cy - r >= bufH) return;
        addGlowToBuffer(glowBuffer, getBrightLightTint(color), cx, cy, r, intensity);
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        for (int[] t : TORCH_LIGHTS) {
            punchLightHole(g, (t[0] - gp.cameraX) / LIGHT_SCALE, (t[1] - gp.cameraY) / LIGHT_SCALE, 56);
        }
        for (int[] l : LANTERN_LIGHTS) {
            punchLightHole(g, (l[0] - gp.cameraX) / LIGHT_SCALE, (l[1] - gp.cameraY) / LIGHT_SCALE, 46);
        }
        for (int[] cr : CRYSTAL_CYAN_LIGHTS) {
            punchLightHole(g, (cr[0] - gp.cameraX) / LIGHT_SCALE, (cr[1] - gp.cameraY) / LIGHT_SCALE, 44);
        }
        for (int[] cr : CRYSTAL_RED_LIGHTS) {
            punchLightHole(g, (cr[0] - gp.cameraX) / LIGHT_SCALE, (cr[1] - gp.cameraY) / LIGHT_SCALE, 44);
        }
        for (int[] ms : GLOWING_MUSHROOMS) {
            punchLightHole(g, (ms[0] - gp.cameraX) / LIGHT_SCALE, (ms[1] - gp.cameraY) / LIGHT_SCALE, 38);
        }
        for (int[] op : CAVE_OPENING_LIGHTS) {
            punchLightHole(g, (op[0] - gp.cameraX) / LIGHT_SCALE, (op[1] - gp.cameraY) / LIGHT_SCALE, op[2]);
        }
        // Vùng thánh đường / Boss Arena trung tâm & giếng trời
        punchLightHole(g, (STATUE_X - gp.cameraX) / LIGHT_SCALE, (STATUE_Y - gp.cameraY) / LIGHT_SCALE, 105);
        punchLightHole(g, (STATUE_X - gp.cameraX) / LIGHT_SCALE, (BEAM_DAIS_Y - gp.cameraY) / LIGHT_SCALE, 65);
        // Obelisk
        punchLightHole(g, (1152 - gp.cameraX) / LIGHT_SCALE, (13888 - gp.cameraY) / LIGHT_SCALE, 52);
        punchLightHole(g, (11776 - gp.cameraX) / LIGHT_SCALE, (13184 - gp.cameraY) / LIGHT_SCALE, 52);
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float flicker = 0.94f + 0.06f * (float) Math.sin(atmosphereTick * 4.0);
        float crystalPulse = 0.95f + 0.05f * (float) Math.sin(atmosphereTick * 1.8);
        float openingPulse = 0.93f + 0.07f * (float) Math.sin(atmosphereTick * 1.3);
        float sunPulse = 0.92f + 0.08f * (float) Math.sin(atmosphereTick * 1.6);

        for (int[] t : TORCH_LIGHTS) {
            addBrightGlowWorld(t[0], t[1], 210, TORCH_TINT, 0.78f * flicker);
        }
        for (int[] l : LANTERN_LIGHTS) {
            addBrightGlowWorld(l[0], l[1], 175, LANTERN_TINT, 0.70f * flicker);
        }
        for (int[] cr : CRYSTAL_CYAN_LIGHTS) {
            addBrightGlowWorld(cr[0], cr[1], 165, CRYSTAL_CYAN_TINT, 0.84f * crystalPulse);
        }
        for (int[] cr : CRYSTAL_RED_LIGHTS) {
            addBrightGlowWorld(cr[0], cr[1], 165, CRYSTAL_RED_TINT, 0.84f * crystalPulse);
        }
        for (int[] ms : GLOWING_MUSHROOMS) {
            addBrightGlowWorld(ms[0], ms[1], 135, CRYSTAL_CYAN_TINT, 0.72f * crystalPulse);
        }
        for (int[] op : CAVE_OPENING_LIGHTS) {
            addGlowWorld(op[0], op[1], op[3], OPENING_LIGHT_TINT, 0.30f * openingPulse);
        }

        addGlowWorld(STATUE_X, STATUE_Y, 290, SUNBEAM_TINT, 0.44f * sunPulse);
        addGlowWorld(STATUE_X, BEAM_DAIS_Y - 4, 165, SUNBEAM_TINT, 0.40f * sunPulse);
        addGlowWorld(1152, 13888, 175, OBELISK_TINT, 0.45f * crystalPulse);
        addGlowWorld(11776, 13184, 175, OBELISK_TINT, 0.45f * crystalPulse);
    }

    @Override
    public void drawFantasyAtmosphere(Graphics2D gScreen) {
        int haloX = STATUE_X - gp.cameraX;
        int haloY = STATUE_Y - gp.cameraY;
        int haloR = 130;
        if (haloX + haloR >= 0 && haloX - haloR <= gp.width && haloY + haloR >= 0 && haloY - haloR <= gp.height) {
            Composite oldComp = gScreen.getComposite();
            float breathe = 0.88f + 0.12f * (float) Math.sin(atmosphereTick * 1.4);
            int hCore = Math.min(255, (int) (34 * breathe));
            gScreen.setPaint(new RadialGradientPaint(
                    haloX, haloY, haloR,
                    new float[] { 0.0f, 0.45f, 1.0f },
                    new Color[] {
                        new Color(255, 250, 215, hCore),
                        new Color(255, 235, 165, (int) (hCore * 0.45f)),
                        new Color(255, 235, 165, 0)
                    }));
            gScreen.fillOval(haloX - haloR, haloY - haloR, haloR * 2, haloR * 2);
            gScreen.setComposite(oldComp);
        }

        super.drawFantasyAtmosphere(gScreen);
    }

    @Override
    public void onEnterMap() {
        Obelisk backToTraining = new Obelisk(0, 0, 1152, 13952 - 127, playstate.player, gp, () -> new TrainingGroundMap(playstate, gp));
        playstate.vfxlist.add(backToTraining);

        Obelisk toSunsetValley = new Obelisk(0, 0, 11776, 13248 - 127, playstate.player, gp, () -> new TheBotaneStage2Map(playstate, gp));
        playstate.vfxlist.add(toSunsetValley);

        occludeBeamWithGround();
        super.onEnterMap();
    }

    @Override
    public void loadBackGround() {
        String[] paths = {
            "/Map/TheBotane/ForestBG/Layer_0011_0.png",
            "/Map/TheBotane/ForestBG/Layer_0010_1.png",
            "/Map/TheBotane/ForestBG/Layer_0009_2.png",
            "/Map/TheBotane/ForestBG/Layer_0008_3.png",
            "/Map/TheBotane/ForestBG/Layer_0007_Lights.png",
            "/Map/TheBotane/ForestBG/Layer_0006_4.png",
            "/Map/TheBotane/ForestBG/Layer_0005_5.png",
            "/Map/TheBotane/ForestBG/Layer_0004_Lights.png",
            "/Map/TheBotane/ForestBG/Layer_0003_6.png",
            "/Map/TheBotane/ForestBG/Layer_0002_7.png",
            "/Map/TheBotane/ForestBG/Layer_0001_8.png",
            "/Map/TheBotane/ForestBG/Layer_0000_9.png"
        };
        for (int i = 0; i < paths.length; i++) {
            try (var is = getClass().getResourceAsStream(paths[i])) {
                if (is != null) {
                    background[i] = ImageIO.read(is);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void spawnMob() {
        // Quai thuong (scale 0.85x), cang ve cuoi map cang day dac — KHONG spawn Boss
        spawnNormal(new Slime(gp, 2900, 14050, 200, 200, 2), 0.85);
        spawnNormal(new Bush(gp, 3514, 14202, 200, 200, 2), 0.85);
        spawnNormal(new Rat(gp, 4120, 14062, 110, 60, 3), 0.85);
        spawnNormal(new Bat(gp, 4700, 13920, 80, 55, 3), 0.85);
        spawnNormal(new SporeMushroom(gp, 5400, 14214, 64, 76, 3), 0.85);
        spawnNormal(new Mushroom(gp, 6150, 13550, 200, 200, 4), 0.85);
        spawnNormal(new Slime(gp, 6800, 13550, 200, 200, 4), 0.85);
        spawnNormal(new WillOWisp(gp, 7350, 13380, 56, 68, 4), 0.85);
        spawnNormal(new Bush(gp, 7950, 13294, 200, 200, 4), 0.85);
        // Mat do day dan ve cuoi hang
        spawnNormal(new Rat(gp, 8550, 13450, 110, 60, 5), 0.82);
        spawnNormal(new Bat(gp, 8850, 13320, 80, 55, 5), 0.82);
        spawnNormal(new SporeMushroom(gp, 9350, 13350, 64, 76, 5), 0.82);
        spawnNormal(new Mushroom(gp, 9650, 13300, 200, 200, 5), 0.82);
        spawnNormal(new WillOWisp(gp, 10100, 13120, 56, 68, 5), 0.82);
        spawnNormal(new Slime(gp, 10450, 13250, 200, 200, 5), 0.82);
        spawnNormal(new Bush(gp, 10850, 13250, 200, 200, 5), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new Golem(gp, 11320, 13084, 110, 170, 6));
    }
}
