package Map;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.Obelisk;
import entities.*;
import main.gamepanel;

public class TheBotaneStage3Map extends Map {

    private static final int[][] GLOW_POINTS = {
        { 12448, 3796 },
        { 15776, 3604 },
        { 10976, 3988 },
        { 18400, 3412 },
        { 14880, 3604 },
        { 7840, 4320 },
        { 17568, 3552 },
        { 13024, 3936 },
        { 3744, 4256 },
        { 11936, 4128 },
        { 6368, 4512 },
        { 8224, 4000 },
        { 5600, 4512 },
        { 15968, 3744 },
        { 11232, 4128 },
        { 16608, 3744 },
        { 14048, 3936 },
        { 13088, 3936 },
    };

    public TheBotaneStage3Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "TheBotaneStage3Map";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 300;
        this.mapHeight = 100;
        this.spawnX = 1152;
        this.spawnY = 4864;

        this.beamOriginX = 13056;
        this.beamOriginY = 2176;
        this.useDarkness = true;

        this.tmxPath = "/Map/TheBotane/TheBotaneStage3.tmx";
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

        this.firefly = true;
        this.fireflytick = 8;
        this.voidSpores = false;
        this.rain = false;
        this.embers = false;
        this.fallingLeaves = false;

        this.dropItemPool = new int[] { 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 89, 90, 91, 92, 93, 42, 43, 48, 49, 53, 54, 55, 56, 60, 65, 70, 75, 202, 207, 212, 216, 226 , 231 };
        this.dropQualityBonus = 1.30;
        loadBackGround();
    }

    @Override
    public void initLights() {
        super.initLights();
        if (!useDarkness || baseDarkness == null) return;
        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(java.awt.AlphaComposite.Src);
        LinearGradientPaint veil = new LinearGradientPaint(
                0f, 0f, 0f, lightMapH,
                new float[] { 0.0f, 0.55f, 1.0f },
                new Color[] { new Color(14, 34, 38, 42), new Color(10, 22, 30, 56), new Color(6, 14, 22, 76) });
        gBase.setPaint(veil);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.setComposite(java.awt.AlphaComposite.SrcOver);
        gBase.setPaint(new RadialGradientPaint(
                lightMapW * 0.5f, lightMapH * 0.5f, lightMapW * 0.65f,
                new float[] { 0.0f, 0.78f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), new Color(8, 18, 20, 16), new Color(4, 10, 14, 48) }));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        if (!useDarkness) return;
        int camX = gp.cameraX;
        int camY = gp.cameraY;
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (4801 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (18048 - camX) / LIGHT_SCALE, (3457 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        for (int[] pt : GLOW_POINTS) {
            int sx = (pt[0] - camX) / LIGHT_SCALE;
            int sy = (pt[1] - camY) / LIGHT_SCALE;
            if (sx > -90 && sx < lightMapW + 90 && sy > -90 && sy < lightMapH + 90) {
                punchLightHole(g, sx, sy, 130 / LIGHT_SCALE);
            }
        }
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float pulse = 0.88f + 0.12f * (float) Math.sin(atmosphereTick * 0.05);
        addGlowWorld(896, 4801 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(18048, 3457 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 200, 115) : new Color(95, 225, 255);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4801, playstate.player, gp, () -> new TheBotaneStage2Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 18048, 3457, playstate.player, gp, () -> new TheBotaneBossMap(playstate, gp));
        playstate.vfxlist.add(nextObelisk);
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
            try {
                background[i] = ImageIO.read(getClass().getResourceAsStream(paths[i]));
            } catch (IOException | IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void spawnMob() {
        spawnNormal(new SporeMushroom(gp, 2688, 4608, 64, 76, 5), 0.85);
        spawnNormal(new Golem(gp, 3712, 4608, 110, 170, 5), 0.85);
        spawnNormal(new Mushroom(gp, 4864, 4608, 200, 200, 5), 0.85);
        spawnNormal(new WillOWisp(gp, 6016, 4256, 56, 68, 5), 0.85);
        spawnNormal(new Bush(gp, 7168, 4416, 200, 200, 5), 0.85);
        spawnNormal(new Bat(gp, 8192, 3808, 80, 55, 5), 0.85);
        spawnNormal(new SporeMushroom(gp, 9344, 4224, 64, 76, 5), 0.85);
        spawnNormal(new Golem(gp, 10496, 4032, 110, 170, 5), 0.85);
        spawnNormal(new Mushroom(gp, 11648, 4032, 200, 200, 6), 0.85);
        spawnNormal(new Bush(gp, 11744, 4032, 200, 200, 6), 0.82);
        spawnNormal(new WillOWisp(gp, 12480, 3600, 56, 68, 6), 0.85);
        spawnNormal(new Bat(gp, 12768, 3414, 80, 55, 6), 0.82);
        spawnNormal(new SporeMushroom(gp, 13568, 3840, 64, 76, 6), 0.85);
        spawnNormal(new Golem(gp, 13664, 3840, 110, 170, 6), 0.82);
        spawnNormal(new WillOWisp(gp, 14336, 3680, 56, 68, 6), 0.85);
        spawnNormal(new Mushroom(gp, 14432, 3840, 200, 200, 6), 0.82);
        spawnNormal(new Bush(gp, 14976, 3648, 200, 200, 6), 0.85);
        spawnNormal(new SporeMushroom(gp, 15072, 3648, 64, 76, 6), 0.82);
        spawnNormal(new Golem(gp, 15616, 3648, 110, 170, 6), 0.85);
        spawnNormal(new Bat(gp, 15712, 3478, 80, 55, 6), 0.82);
        spawnNormal(new WillOWisp(gp, 15528, 3498, 56, 68, 7), 0.82);
        spawnNormal(new Mushroom(gp, 16128, 3648, 200, 200, 6), 0.85);
        spawnNormal(new Bush(gp, 16224, 3648, 200, 200, 6), 0.82);
        spawnNormal(new SporeMushroom(gp, 16040, 3648, 64, 76, 7), 0.82);
        spawnNormal(new Bat(gp, 16640, 3488, 80, 55, 6), 0.85);
        spawnNormal(new WillOWisp(gp, 16736, 3478, 56, 68, 6), 0.82);
        spawnNormal(new Golem(gp, 16552, 3648, 110, 170, 7), 0.82);
        spawnNormal(new Mushroom(gp, 17152, 3456, 200, 200, 6), 0.85);
        spawnNormal(new Bush(gp, 17248, 3456, 200, 200, 6), 0.82);
        spawnNormal(new SporeMushroom(gp, 17064, 3456, 64, 76, 7), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new Broco(gp, 17408, 3420, 110, 160, 8));
    }
}
