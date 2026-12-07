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

public class SporewoodStage3Map extends Map {

    private static final int[][] GLOW_POINTS = {
        { 17216, 3520 },
        { 1792, 4864 },
        { 4608, 4672 },
        { 14080, 3904 },
        { 6336, 4480 },
        { 8320, 4288 },
        { 12608, 3456 },
        { 15296, 3712 },
        { 3584, 4672 },
        { 10368, 4096 },
        { 11584, 4096 },
        { 18944, 896 },
        { 704, 4864 },
        { 9344, 4288 },
        { 17184, 3608 },
        { 1760, 4952 },
        { 4576, 4760 },
        { 14048, 3992 },
    };

    public SporewoodStage3Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SporewoodStage3Map";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 300;
        this.mapHeight = 100;
        this.spawnX = 1152;
        this.spawnY = 4864;

        this.beamOriginX = 9600;
        this.beamOriginY = 1280;
        this.useDarkness = true;

        this.tmxPath = "/Map/SporewoodValley/SporewoodStage3.tmx";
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

        this.dropItemPool = new int[] { 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 99, 100, 101, 102, 103, 104, 45, 46, 51, 52, 53, 54, 55, 56, 57, 58, 62, 63, 67, 68, 72, 73, 77, 78, 205, 210, 215, 219, 224, 230 , 234 };
        this.dropQualityBonus = 2.00;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (4865 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (18048 - camX) / LIGHT_SCALE, (3521 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 4865 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(18048, 3521 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 115, 205) : new Color(85, 225, 245);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4865, playstate.player, gp, () -> new SporewoodStage2Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 18048, 3521, playstate.player, gp, () -> new SporewoodBossMap(playstate, gp));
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
        spawnNormal(new ToxicMushroom(gp, 2560, 4864, 60, 96, 17), 0.85);
        spawnNormal(new AshKnight(gp, 3712, 4672, 90, 175, 17), 0.85);
        spawnNormal(new Wraith(gp, 4864, 4672, 110, 160, 17), 0.85);
        spawnNormal(new IceGhost(gp, 6016, 4320, 64, 76, 17), 0.85);
        spawnNormal(new BloodEye(gp, 7168, 4320, 64, 58, 17), 0.85);
        spawnNormal(new IceGhost(gp, 8320, 4000, 64, 76, 17), 0.85);
        spawnNormal(new ToxicMushroom(gp, 9472, 4288, 60, 96, 17), 0.85);
        spawnNormal(new AshKnight(gp, 10624, 4096, 90, 175, 17), 0.85);
        spawnNormal(new Wraith(gp, 11776, 4096, 110, 160, 18), 0.85);
        spawnNormal(new BloodEye(gp, 11872, 3926, 64, 58, 18), 0.82);
        spawnNormal(new IceGhost(gp, 12800, 3488, 64, 76, 18), 0.85);
        spawnNormal(new BloodEye(gp, 12896, 3478, 64, 58, 18), 0.82);
        spawnNormal(new IceGhost(gp, 13696, 3744, 64, 76, 18), 0.85);
        spawnNormal(new ToxicMushroom(gp, 13792, 3904, 60, 96, 18), 0.82);
        spawnNormal(new BloodEye(gp, 14464, 3744, 64, 58, 18), 0.85);
        spawnNormal(new AshKnight(gp, 14560, 3904, 90, 175, 18), 0.82);
        spawnNormal(new Wraith(gp, 15104, 3712, 110, 160, 18), 0.85);
        spawnNormal(new ToxicMushroom(gp, 15200, 3712, 60, 96, 18), 0.82);
        spawnNormal(new AshKnight(gp, 15744, 3712, 90, 175, 18), 0.85);
        spawnNormal(new IceGhost(gp, 15840, 3542, 64, 76, 18), 0.82);
        spawnNormal(new BloodEye(gp, 15656, 3562, 64, 58, 19), 0.82);
        spawnNormal(new Wraith(gp, 16256, 3712, 110, 160, 18), 0.85);
        spawnNormal(new IceGhost(gp, 16352, 3542, 64, 76, 18), 0.82);
        spawnNormal(new ToxicMushroom(gp, 16168, 3712, 60, 96, 19), 0.82);
        spawnNormal(new BloodEye(gp, 16768, 3360, 64, 58, 18), 0.85);
        spawnNormal(new IceGhost(gp, 16864, 3350, 64, 76, 18), 0.82);
        spawnNormal(new AshKnight(gp, 16680, 3520, 90, 175, 19), 0.82);
        spawnNormal(new BloodEye(gp, 17280, 3360, 64, 58, 18), 0.85);
        spawnNormal(new Wraith(gp, 17376, 3520, 110, 160, 18), 0.82);
        spawnNormal(new ToxicMushroom(gp, 17192, 3520, 60, 96, 19), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new BringerOfDeath(gp, 17408, 3456, 92, 168, 20));
    }
}
