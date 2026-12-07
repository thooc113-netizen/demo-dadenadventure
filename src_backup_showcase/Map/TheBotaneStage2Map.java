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

public class TheBotaneStage2Map extends Map {

    private static final int[][] GLOW_POINTS = {
        { 10784, 4116 },
        { 13024, 3988 },
        { 17248, 3732 },
        { 14944, 4128 },
        { 13280, 4128 },
        { 10656, 4256 },
        { 5664, 4384 },
        { 15520, 3360 },
        { 2848, 4512 },
        { 4128, 4384 },
        { 11680, 3616 },
        { 3744, 4000 },
        { 16608, 3872 },
        { 3168, 4384 },
        { 7904, 3936 },
        { 7904, 4512 },
        { 11872, 4256 },
        { 12576, 4128 },
    };

    public TheBotaneStage2Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "TheBotaneStage2Map";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 280;
        this.mapHeight = 96;
        this.spawnX = 1152;
        this.spawnY = 4480;

        this.beamOriginX = 7808;
        this.beamOriginY = 2688;
        this.useDarkness = true;

        this.tmxPath = "/Map/TheBotane/TheBotaneStage2.tmx";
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

        this.dropItemPool = new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 87, 88, 89, 90, 91, 92, 41, 42, 47, 48, 53, 54, 55, 59, 60, 64, 65, 69, 70, 74, 75, 201, 202, 206, 211, 226 , 231 };
        this.dropQualityBonus = 1.20;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (4417 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (16896 - camX) / LIGHT_SCALE, (3777 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 4417 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(16896, 3777 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 200, 115) : new Color(95, 225, 255);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4417, playstate.player, gp, () -> new TheBotaneMap(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 16896, 3777, playstate.player, gp, () -> new TheBotaneStage3Map(playstate, gp));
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
        spawnNormal(new SporeMushroom(gp, 2688, 4416, 64, 76, 4), 0.85);
        spawnNormal(new Mushroom(gp, 3584, 4288, 200, 200, 4), 0.85);
        spawnNormal(new Slime(gp, 4352, 4288, 200, 200, 4), 0.85);
        spawnNormal(new WillOWisp(gp, 5504, 4128, 56, 68, 4), 0.85);
        spawnNormal(new Bush(gp, 6528, 4416, 200, 200, 4), 0.85);
        spawnNormal(new Bat(gp, 7360, 4256, 80, 55, 4), 0.85);
        spawnNormal(new SporeMushroom(gp, 8576, 4416, 64, 76, 4), 0.85);
        spawnNormal(new Mushroom(gp, 9728, 4160, 200, 200, 4), 0.85);
        spawnNormal(new Slime(gp, 10752, 4160, 200, 200, 5), 0.85);
        spawnNormal(new Bush(gp, 10848, 4160, 200, 200, 5), 0.82);
        spawnNormal(new WillOWisp(gp, 11648, 4000, 56, 68, 5), 0.85);
        spawnNormal(new Bat(gp, 11744, 3990, 80, 55, 5), 0.82);
        spawnNormal(new SporeMushroom(gp, 12544, 4032, 64, 76, 5), 0.85);
        spawnNormal(new Mushroom(gp, 12640, 4032, 200, 200, 5), 0.82);
        spawnNormal(new WillOWisp(gp, 13312, 3872, 56, 68, 5), 0.85);
        spawnNormal(new Slime(gp, 13408, 4032, 200, 200, 5), 0.82);
        spawnNormal(new Bush(gp, 13952, 4032, 200, 200, 5), 0.85);
        spawnNormal(new SporeMushroom(gp, 14048, 4032, 64, 76, 5), 0.82);
        spawnNormal(new Mushroom(gp, 13864, 4032, 200, 200, 6), 0.82);
        spawnNormal(new Slime(gp, 14592, 4032, 200, 200, 5), 0.85);
        spawnNormal(new Bat(gp, 14688, 3862, 80, 55, 5), 0.82);
        spawnNormal(new WillOWisp(gp, 14504, 3882, 56, 68, 6), 0.82);
        spawnNormal(new Bush(gp, 15232, 3776, 200, 200, 5), 0.85);
        spawnNormal(new SporeMushroom(gp, 15328, 3776, 64, 76, 5), 0.82);
        spawnNormal(new Mushroom(gp, 15144, 3776, 200, 200, 6), 0.82);
        spawnNormal(new Bat(gp, 15872, 3616, 80, 55, 5), 0.85);
        spawnNormal(new WillOWisp(gp, 15968, 3606, 56, 68, 5), 0.82);
        spawnNormal(new Slime(gp, 15784, 3776, 200, 200, 6), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new Golem(gp, 16256, 3740, 110, 170, 7));
    }
}
