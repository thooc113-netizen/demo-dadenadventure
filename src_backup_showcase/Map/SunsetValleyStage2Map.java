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

public class SunsetValleyStage2Map extends Map {

    private static final int[][] GLOW_POINTS = {

    };

    public SunsetValleyStage2Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SunsetValleyStage2Map";
        this.bgmPath = "/Music/sunset_valley.mp3";

        this.mapWidth = 280;
        this.mapHeight = 88;
        this.spawnX = 1152;
        this.spawnY = 4096;

        this.beamOriginX = 8192;
        this.beamOriginY = 1536;
        this.useDarkness = true;

        this.tmxPath = "/Map/SunsetValley/SunsetValleyStage2.tmx";
        this.groundTilesetPath = "/Map/SunsetValley/TX Tileset Ground_DarkForest.png";
        this.foreTilesetPath = "/Map/SunsetValley/fore_DarkForest.png";
        this.propsTilesetPath = "/Map/SunsetValley/TX Village Props.png";
        this.props2TilesetPath = "/Map/SunsetValley/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/SunsetValley/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/SunsetValley/SunsetValley_BackWall_Mid.png";
        this.props5TilesetPath = "/Map/SunsetValley/SunsetValley_BackWall_Far.png";

        this.background = new BufferedImage[6];
        this.parallaxFactors = new double[] { 0.01, 0.04, 0.08, 0.14, 0.22, 0.32 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f };

        this.firefly = true;
        this.fireflytick = 16;
        this.voidSpores = false;
        this.rain = false;
        this.embers = false;
        this.fallingLeaves = true;

        this.dropItemPool = new int[] { 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 90, 91, 92, 93, 94, 95, 96, 42, 43, 48, 49, 53, 54, 55, 56, 60, 61, 65, 66, 70, 71, 75, 76, 202, 203, 207, 212, 216, 221, 227 , 232 };
        this.dropQualityBonus = 1.40;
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
                new Color[] { new Color(128, 52, 34, 24), new Color(68, 28, 42, 36), new Color(32, 14, 34, 54) });
        gBase.setPaint(veil);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.setComposite(java.awt.AlphaComposite.SrcOver);
        gBase.setPaint(new RadialGradientPaint(
                lightMapW * 0.5f, lightMapH * 0.5f, lightMapW * 0.65f,
                new float[] { 0.0f, 0.78f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), new Color(38, 16, 26, 14), new Color(22, 8, 22, 42) }));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        if (!useDarkness) return;
        int camX = gp.cameraX;
        int camY = gp.cameraY;
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (4033 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (16896 - camX) / LIGHT_SCALE, (3393 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 4033 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(16896, 3393 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 210, 120) : new Color(255, 160, 85);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4033, playstate.player, gp, () -> new SunsetValleyMap(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 16896, 3393, playstate.player, gp, () -> new SunsetValleyStage3Map(playstate, gp));
        playstate.vfxlist.add(nextObelisk);
    }

    @Override
    public void loadBackGround() {
        String[] paths = {
            "/Map/SunsetValley/sky.png",
            "/Map/SunsetValley/far-clouds.png",
            "/Map/SunsetValley/near-clouds.png",
            "/Map/SunsetValley/far-mountains.png",
            "/Map/SunsetValley/mountains.png",
            "/Map/SunsetValley/trees.png"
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
        spawnNormal(new ShadowCultist(gp, 2432, 4032, 56, 104, 8), 0.85);
        spawnNormal(new GoblinDagger(gp, 3264, 4090, 54, 92, 8), 0.85);
        spawnNormal(new ShadowCultist(gp, 4352, 3840, 56, 104, 8), 0.85);
        spawnNormal(new GoblinDagger(gp, 5504, 3840, 54, 92, 8), 0.85);
        spawnNormal(new BloodEye(gp, 6528, 3600, 64, 58, 8), 0.85);
        spawnNormal(new TheEye(gp, 7552, 3200, 72, 76, 8), 0.85);
        spawnNormal(new ShadowCultist(gp, 8704, 3648, 56, 104, 8), 0.85);
        spawnNormal(new GoblinDagger(gp, 9728, 3648, 54, 92, 8), 0.85);
        spawnNormal(new ShadowCultist(gp, 10752, 3520, 56, 104, 9), 0.85);
        spawnNormal(new Imp(gp, 10848, 3350, 56, 70, 9), 0.82);
        spawnNormal(new GoblinDagger(gp, 11776, 3520, 54, 92, 9), 0.85);
        spawnNormal(new BloodEye(gp, 11872, 3158, 64, 58, 9), 0.82);
        spawnNormal(new TheEye(gp, 12672, 3300, 72, 76, 9), 0.85);
        spawnNormal(new ShadowCultist(gp, 12768, 3520, 56, 104, 9), 0.82);
        spawnNormal(new Imp(gp, 13440, 3232, 56, 70, 9), 0.85);
        spawnNormal(new GoblinDagger(gp, 13536, 3392, 54, 92, 9), 0.82);
        spawnNormal(new ShadowCultist(gp, 14208, 3392, 56, 104, 9), 0.85);
        spawnNormal(new GoblinDagger(gp, 14304, 3392, 54, 92, 9), 0.82);
        spawnNormal(new BloodEye(gp, 14120, 3242, 64, 58, 10), 0.82);
        spawnNormal(new ShadowCultist(gp, 14848, 3392, 56, 104, 9), 0.85);
        spawnNormal(new GoblinDagger(gp, 14944, 3392, 54, 92, 9), 0.82);
        spawnNormal(new TheEye(gp, 14760, 2986, 72, 76, 10), 0.82);
        spawnNormal(new ShadowCultist(gp, 15488, 3392, 56, 104, 9), 0.85);
        spawnNormal(new Imp(gp, 15584, 3222, 56, 70, 9), 0.82);
        spawnNormal(new GoblinDagger(gp, 15400, 3392, 54, 92, 10), 0.82);
        spawnNormal(new ShadowCultist(gp, 16000, 3392, 56, 104, 9), 0.85);
        spawnNormal(new BloodEye(gp, 16096, 3222, 64, 58, 9), 0.82);
        spawnNormal(new GoblinDagger(gp, 15912, 3392, 54, 92, 10), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new SpearKnight(gp, 16256, 3360, 90, 156, 11));
    }
}
