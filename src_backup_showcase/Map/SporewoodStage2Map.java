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

public class SporewoodStage2Map extends Map {

    private static final int[][] GLOW_POINTS = {
        { 5376, 4416 },
        { 3520, 4160 },
        { 8128, 3840 },
        { 16320, 3968 },
        { 9216, 4224 },
        { 14272, 3968 },
        { 13120, 4096 },
        { 2368, 4608 },
        { 6656, 4416 },
        { 12032, 3712 },
        { 10304, 4224 },
        { 15296, 3968 },
        { 320, 1024 },
        { 17600, 1024 },
        { 5344, 4504 },
        { 3488, 4248 },
        { 8096, 3928 },
        { 16288, 4056 },
    };

    public SporewoodStage2Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SporewoodStage2Map";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 280;
        this.mapHeight = 96;
        this.spawnX = 1152;
        this.spawnY = 4608;

        this.beamOriginX = 8704;
        this.beamOriginY = 1280;
        this.useDarkness = true;

        this.tmxPath = "/Map/SporewoodValley/SporewoodStage2.tmx";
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

        this.dropItemPool = new int[] { 79, 80, 81, 82, 83, 84, 85, 86, 25, 26, 27, 28, 29, 30, 31, 32, 97, 98, 99, 100, 101, 102, 44, 45, 50, 51, 53, 54, 55, 56, 57, 58, 62, 63, 67, 68, 72, 73, 77, 78, 204, 205, 209, 214, 218, 223, 229 , 234 };
        this.dropQualityBonus = 1.85;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (4609 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (16896 - camX) / LIGHT_SCALE, (3969 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 4609 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(16896, 3969 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 115, 205) : new Color(85, 225, 245);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4609, playstate.player, gp, () -> new SporewoodValleyMap(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 16896, 3969, playstate.player, gp, () -> new SporewoodStage3Map(playstate, gp));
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
        spawnNormal(new ToxicMushroom(gp, 2432, 4608, 60, 96, 16), 0.85);
        spawnNormal(new AshKnight(gp, 3456, 4608, 90, 175, 16), 0.85);
        spawnNormal(new UndeadWarrior(gp, 4480, 4416, 74, 132, 16), 0.85);
        spawnNormal(new IceGhost(gp, 5632, 4256, 64, 76, 16), 0.85);
        spawnNormal(new TheEye(gp, 6784, 4256, 72, 76, 16), 0.85);
        spawnNormal(new IceGhost(gp, 7808, 3872, 64, 76, 16), 0.85);
        spawnNormal(new ToxicMushroom(gp, 8960, 4224, 60, 96, 16), 0.85);
        spawnNormal(new AshKnight(gp, 10112, 4224, 90, 175, 16), 0.85);
        spawnNormal(new UndeadWarrior(gp, 11136, 4096, 74, 132, 17), 0.85);
        spawnNormal(new TheEye(gp, 11232, 3926, 72, 76, 17), 0.82);
        spawnNormal(new IceGhost(gp, 12160, 3744, 64, 76, 17), 0.85);
        spawnNormal(new TheEye(gp, 12256, 3734, 72, 76, 17), 0.82);
        spawnNormal(new IceGhost(gp, 13056, 3936, 64, 76, 17), 0.85);
        spawnNormal(new ToxicMushroom(gp, 13152, 4096, 60, 96, 17), 0.82);
        spawnNormal(new TheEye(gp, 13824, 3936, 72, 76, 17), 0.85);
        spawnNormal(new AshKnight(gp, 13920, 4096, 90, 175, 17), 0.82);
        spawnNormal(new UndeadWarrior(gp, 14464, 3968, 74, 132, 17), 0.85);
        spawnNormal(new ToxicMushroom(gp, 14560, 3968, 60, 96, 17), 0.82);
        spawnNormal(new IceGhost(gp, 14376, 3818, 64, 76, 18), 0.82);
        spawnNormal(new AshKnight(gp, 15104, 3968, 90, 175, 17), 0.85);
        spawnNormal(new TheEye(gp, 15200, 3542, 72, 76, 17), 0.82);
        spawnNormal(new IceGhost(gp, 14888, 3818, 64, 76, 18), 0.82);
        spawnNormal(new UndeadWarrior(gp, 15616, 3968, 74, 132, 17), 0.85);
        spawnNormal(new TheEye(gp, 15712, 3798, 72, 76, 17), 0.82);
        spawnNormal(new ToxicMushroom(gp, 15528, 3968, 60, 96, 18), 0.82);
        spawnNormal(new IceGhost(gp, 16000, 3808, 64, 76, 17), 0.85);
        spawnNormal(new TheEye(gp, 16096, 3798, 72, 76, 17), 0.82);
        spawnNormal(new AshKnight(gp, 15912, 3968, 90, 175, 18), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new Wraith(gp, 16256, 3904, 110, 160, 19));
    }
}
