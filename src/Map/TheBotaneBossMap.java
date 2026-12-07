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

public class TheBotaneBossMap extends Map {
    private static final int[][] GLOW_POINTS = {
        { 4192, 2260 },
        { 1696, 2400 },
        { 3488, 2400 },
    };

    public TheBotaneBossMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "TheBotaneBossMap";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 88;
        this.mapHeight = 48;
        this.spawnX = 1152;
        this.spawnY = 2304;

        this.beamOriginX = 2816;
        this.beamOriginY = 960;
        this.useDarkness = true;

        this.tmxPath = "/Map/TheBotane/TheBotaneBoss.tmx";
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

        this.dropItemPool = new int[] { 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 90, 91, 92, 93, 94, 42, 43, 48, 49, 54, 55, 56, 60, 61, 65, 66, 70, 71, 75, 76, 203, 207, 212, 227 , 231 };
        this.dropQualityBonus = 1.55;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (2305 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (4736 - camX) / LIGHT_SCALE, (2305 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 2305 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(4736, 2305 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);

        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 200, 115) : new Color(95, 225, 255);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 2305, playstate.player, gp, () -> new TheBotaneStage3Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 4736, 2305, playstate.player, gp, () -> new SunsetValleySpawnMap(playstate, gp));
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
        spawnArenaBoss(new Broco(gp, 3328, 2240, 110, 160, 11), 1.35);
    }
}
