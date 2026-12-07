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

public class SporewoodBossMap extends Map {
    private static final int[][] GLOW_POINTS = {
        { 2368, 2304 },
        { 4096, 2304 },
        { 320, 768 },
        { 2336, 2392 },
        { 4064, 2392 },
        { 5216, 856 },
        { 288, 856 },
        { 1312, 2008 },
    };

    public SporewoodBossMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SporewoodBossMap";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 88;
        this.mapHeight = 48;
        this.spawnX = 1152;
        this.spawnY = 2304;

        this.beamOriginX = 2816;
        this.beamOriginY = 768;
        this.useDarkness = true;

        this.tmxPath = "/Map/SporewoodValley/SporewoodBoss.tmx";
        this.groundTilesetPath = "/Map/SporewoodValley/Sporewood_Ground.png";
        this.propsTilesetPath  = "/Map/SporewoodValley/Sporewood_ArchBack.png";
        this.foreTilesetPath   = "/Map/SporewoodValley/Sporewood_FloraProps.png";
        this.props2TilesetPath = null;
        this.props3TilesetPath = null;
        this.props4TilesetPath = null;
        this.props5TilesetPath = null;
        this.props6TilesetPath = null;

        this.background = new BufferedImage[4];
        this.parallaxFactors = new double[] { 0.04, 0.10, 0.22, 0.34 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 1.0f, 1.0f };

        this.firefly = true;
        this.fireflytick = 9;
        this.fallingLeaves = true;
        this.voidSpores = false;
        this.rain = false;
        this.embers = false;

        this.dropItemPool = new int[] { 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 100, 101, 102, 103, 104, 45, 46, 51, 52, 54, 55, 56, 57, 58, 63, 68, 73, 78, 205, 210, 215, 220, 225, 230 , 234 };
        this.dropQualityBonus = 2.35;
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
        new Color[] { new Color(44, 28, 72, 32), new Color(26, 18, 48, 46), new Color(14, 10, 30, 68) });
        gBase.setPaint(veil);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.setComposite(java.awt.AlphaComposite.SrcOver);
        gBase.setPaint(new RadialGradientPaint(
        lightMapW * 0.5f, lightMapH * 0.5f, lightMapW * 0.65f,
        new float[] { 0.0f, 0.78f, 1.0f },
        new Color[] { new Color(0, 0, 0, 0), new Color(18, 12, 36, 16), new Color(8, 6, 22, 48) }));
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
            Color c = (i % 2 == 0) ? new Color(255, 115, 205) : new Color(85, 225, 245);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 2305, playstate.player, gp, () -> new SporewoodStage3Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 4736, 2305, playstate.player, gp, () -> new TrainingGroundMap(playstate, gp));
        playstate.vfxlist.add(nextObelisk);
    }

    @Override
    public void loadBackGround() {
        String[] paths = {
            "/Map/SporewoodValley/Sporewood_BG0_Sky.png",
            "/Map/SporewoodValley/Sporewood_BG1_FarForest.png",
            "/Map/SporewoodValley/Sporewood_BG2_MidForest.png",
            "/Map/SporewoodValley/Sporewood_BG3_NearForest.png"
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
        spawnArenaBoss(new Djuac2(gp, 3328, 2240, 120, 190, 23), 1.25);
    }
}
