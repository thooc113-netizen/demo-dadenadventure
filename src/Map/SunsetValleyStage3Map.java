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

public class SunsetValleyStage3Map extends Map {

    private static final int[][] GLOW_POINTS = {

    };

    public SunsetValleyStage3Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SunsetValleyStage3Map";
        this.bgmPath = "/Music/sunset_valley.mp3";

        this.mapWidth = 300;
        this.mapHeight = 92;
        this.spawnX = 1152;
        this.spawnY = 4480;

        this.beamOriginX = 9600;
        this.beamOriginY = 1280;
        this.useDarkness = true;

        this.tmxPath = "/Map/SunsetValley/SunsetValleyStage3.tmx";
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

        this.dropItemPool = new int[] { 17, 18, 19, 20, 21, 22, 23, 24, 79, 80, 81, 82, 93, 94, 95, 96, 97, 43, 44, 49, 50, 53, 54, 55, 56, 57, 61, 66, 71, 76, 203, 208, 213, 217, 222, 227 , 232 };
        this.dropQualityBonus = 1.50;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (4417 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (18048 - camX) / LIGHT_SCALE, (3073 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(18048, 3073 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 210, 120) : new Color(255, 160, 85);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4417, playstate.player, gp, () -> new SunsetValleyStage2Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 18048, 3073, playstate.player, gp, () -> new SunsetValleyBossMap(playstate, gp));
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
        spawnNormal(new ShadowCultist(gp, 2624, 4294, 56, 104, 9), 0.85);
        spawnNormal(new GoblinDagger(gp, 3584, 4224, 54, 92, 9), 0.85);
        spawnNormal(new UndeadWarrior(gp, 4736, 4224, 74, 132, 9), 0.85);
        spawnNormal(new ShadowCultist(gp, 5888, 4032, 56, 104, 9), 0.85);
        spawnNormal(new TheEye(gp, 7040, 3872, 72, 76, 9), 0.85);
        spawnNormal(new BloodEye(gp, 8192, 3424, 64, 58, 9), 0.85);
        spawnNormal(new GoblinDagger(gp, 9344, 3840, 54, 92, 9), 0.85);
        spawnNormal(new UndeadWarrior(gp, 10496, 3648, 74, 132, 9), 0.85);
        spawnNormal(new ShadowCultist(gp, 11648, 3648, 56, 104, 10), 0.85);
        spawnNormal(new Imp(gp, 11744, 3478, 56, 70, 10), 0.82);
        spawnNormal(new GoblinDagger(gp, 12672, 3456, 54, 92, 10), 0.85);
        spawnNormal(new TheEye(gp, 12896, 3286, 72, 76, 10), 0.82);
        spawnNormal(new BloodEye(gp, 13568, 3296, 64, 58, 10), 0.85);
        spawnNormal(new UndeadWarrior(gp, 13664, 3456, 74, 132, 10), 0.82);
        spawnNormal(new Imp(gp, 14336, 3296, 56, 70, 10), 0.85);
        spawnNormal(new ShadowCultist(gp, 14432, 3456, 56, 104, 10), 0.82);
        spawnNormal(new GoblinDagger(gp, 15104, 3264, 54, 92, 10), 0.85);
        spawnNormal(new UndeadWarrior(gp, 15200, 3264, 74, 132, 10), 0.82);
        spawnNormal(new ShadowCultist(gp, 15744, 3264, 56, 104, 10), 0.85);
        spawnNormal(new GoblinDagger(gp, 15840, 3264, 54, 92, 10), 0.82);
        spawnNormal(new TheEye(gp, 15784, 3114, 72, 76, 11), 0.82);
        spawnNormal(new UndeadWarrior(gp, 16256, 3264, 74, 132, 10), 0.85);
        spawnNormal(new BloodEye(gp, 16352, 3094, 64, 58, 10), 0.82);
        spawnNormal(new ShadowCultist(gp, 16168, 3264, 56, 104, 11), 0.82);
        spawnNormal(new GoblinDagger(gp, 16768, 3072, 54, 92, 10), 0.85);
        spawnNormal(new Imp(gp, 16864, 2902, 56, 70, 10), 0.82);
        spawnNormal(new UndeadWarrior(gp, 16680, 3072, 74, 132, 11), 0.82);
        spawnNormal(new TheEye(gp, 17280, 2912, 72, 76, 10), 0.85);
        spawnNormal(new ShadowCultist(gp, 17376, 3072, 56, 104, 10), 0.82);
        spawnNormal(new GoblinDagger(gp, 17192, 3072, 54, 92, 11), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new SpearKnight(gp, 17408, 3040, 90, 156, 12));
    }
}
