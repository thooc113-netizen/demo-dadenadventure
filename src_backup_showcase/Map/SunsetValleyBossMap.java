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

public class SunsetValleyBossMap extends Map {
    private static final int[][] GLOW_POINTS = {
    };

    public SunsetValleyBossMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SunsetValleyBossMap";
        this.bgmPath = "/Music/sunset_valley.mp3";

        this.mapWidth = 88;
        this.mapHeight = 48;
        this.spawnX = 1152;
        this.spawnY = 2304;

        this.beamOriginX = 2816;
        this.beamOriginY = 896;
        this.useDarkness = true;

        this.tmxPath = "/Map/SunsetValley/SunsetValleyBoss.tmx";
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

        this.dropItemPool = new int[] { 17, 18, 19, 20, 21, 22, 23, 24, 79, 80, 81, 82, 83, 84, 85, 86, 94, 95, 96, 97, 98, 43, 44, 49, 50, 54, 55, 56, 57, 61, 62, 66, 67, 71, 72, 76, 77, 204, 208, 213, 228 , 232 };
        this.dropQualityBonus = 1.75;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (2241 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (4736 - camX) / LIGHT_SCALE, (2241 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 2241 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(4736, 2241 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);

        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 210, 120) : new Color(255, 160, 85);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 2241, playstate.player, gp, () -> new SunsetValleyStage3Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 4736, 2241, playstate.player, gp, () -> new RockyPassSpawnMap(playstate, gp));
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
        spawnArenaBoss(new SilverWolf(gp, 3328, 2124, 124, 240, 15), 1.0);
    }
}
