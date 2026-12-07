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

public class RockyPassStage2Map extends Map {

    private static final int[][] GLOW_POINTS = {
        { 15712, 3864 },
        { 8480, 4120 },
        { 2144, 4504 },
        { 14752, 3864 },
        { 10784, 3992 },
        { 6176, 4312 },
        { 7840, 3736 },
        { 4000, 3608 },
        { 3424, 4504 },
        { 12896, 3992 },
        { 16544, 3864 },
        { 9696, 4120 },
        { 5600, 4312 },
        { 224, 1048 },
        { 14112, 3864 },
        { 11552, 3992 },
        { 12192, 3992 },
        { 13536, 3992 },
    };

    public RockyPassStage2Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "RockyPassStage2Map";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 280;
        this.mapHeight = 96;
        this.spawnX = 1152;
        this.spawnY = 4480;

        this.beamOriginX = 8704;
        this.beamOriginY = 1280;
        this.useDarkness = true;

        this.tmxPath = "/Map/RockyPass/RockyPassStage2.tmx";
        this.groundTilesetPath = "/Map/RockyPass/RockyPass_Ground.png";
        this.propsTilesetPath  = "/Map/RockyPass/RockyPass_BackWall_Mid.png";
        this.foreTilesetPath   = "/Map/RockyPass/RockyPass_BackWall_Far.png";
        this.props2TilesetPath = "/Map/RockyPass/RockyPass_FloraProps.png";
        this.props3TilesetPath = null;
        this.props4TilesetPath = null;
        this.props5TilesetPath = null;
        this.props6TilesetPath = null;

        this.background = new BufferedImage[3];
        this.parallaxFactors = new double[] { 0.04, 0.12, 0.24 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 1.0f };

        this.fallingLeaves = true;
        this.embers = true;
        this.firefly = false;
        this.voidSpores = false;
        this.rain = false;

        this.dropItemPool = new int[] { 17, 18, 19, 20, 21, 22, 23, 24, 79, 80, 81, 82, 83, 84, 85, 86, 93, 94, 95, 96, 97, 98, 99, 43, 44, 49, 50, 53, 54, 55, 56, 57, 58, 61, 62, 66, 67, 71, 72, 76, 77, 203, 204, 208, 213, 217, 222, 228 , 233 };
        this.dropQualityBonus = 1.60;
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
                new Color[] { new Color(98, 46, 28, 24), new Color(54, 24, 24, 36), new Color(28, 12, 16, 56) });
        gBase.setPaint(veil);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.setComposite(java.awt.AlphaComposite.SrcOver);
        gBase.setPaint(new RadialGradientPaint(
                lightMapW * 0.5f, lightMapH * 0.5f, lightMapW * 0.65f,
                new float[] { 0.0f, 0.78f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), new Color(32, 14, 16, 14), new Color(18, 8, 12, 44) }));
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
            Color c = (i % 2 == 0) ? new Color(255, 75, 115) : new Color(255, 165, 95);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4417, playstate.player, gp, () -> new RockyPassMap(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 16896, 3777, playstate.player, gp, () -> new RockyPassStage3Map(playstate, gp));
        playstate.vfxlist.add(nextObelisk);
    }

    @Override
    public void loadBackGround() {
        String[] paths = {
            "/Map/RockyPass/RockyPass_BG0_Sky.png",
            "/Map/RockyPass/RockyPass_BG1_Mid.png",
            "/Map/RockyPass/RockyPass_BG2_Near.png"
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
        spawnNormal(new CaveBat(gp, 2432, 4256, 68, 56, 12), 0.85);
        spawnNormal(new SkeletonShield(gp, 3456, 4416, 68, 128, 12), 0.85);
        spawnNormal(new BloodEye(gp, 4480, 4064, 64, 58, 12), 0.85);
        spawnNormal(new ForestGoblin(gp, 5632, 4224, 58, 96, 12), 0.85);
        spawnNormal(new CaveBat(gp, 6784, 4064, 68, 56, 12), 0.85);
        spawnNormal(new BloodEye(gp, 7808, 3680, 64, 58, 12), 0.85);
        spawnNormal(new PoisonSkull(gp, 8960, 4032, 76, 86, 12), 0.85);
        spawnNormal(new CaveBat(gp, 10112, 3872, 68, 56, 12), 0.85);
        spawnNormal(new SkeletonShield(gp, 11136, 3904, 68, 128, 13), 0.85);
        spawnNormal(new BloodEye(gp, 11232, 3734, 64, 58, 13), 0.82);
        spawnNormal(new CaveBat(gp, 12160, 3552, 68, 56, 13), 0.85);
        spawnNormal(new ForestGoblin(gp, 12256, 3904, 58, 96, 13), 0.82);
        spawnNormal(new BloodEye(gp, 13056, 3744, 64, 58, 13), 0.85);
        spawnNormal(new CaveBat(gp, 13152, 3734, 68, 56, 13), 0.82);
        spawnNormal(new PoisonSkull(gp, 13824, 3904, 76, 86, 13), 0.85);
        spawnNormal(new SkeletonShield(gp, 13920, 3904, 68, 128, 13), 0.82);
        spawnNormal(new BloodEye(gp, 14464, 3616, 64, 58, 13), 0.85);
        spawnNormal(new CaveBat(gp, 14560, 3606, 68, 56, 13), 0.82);
        spawnNormal(new ForestGoblin(gp, 14376, 3776, 58, 96, 14), 0.82);
        spawnNormal(new PoisonSkull(gp, 15104, 3776, 76, 86, 13), 0.85);
        spawnNormal(new BloodEye(gp, 15200, 3350, 64, 58, 13), 0.82);
        spawnNormal(new CaveBat(gp, 14824, 3626, 68, 56, 14), 0.82);
        spawnNormal(new BloodEye(gp, 15744, 3616, 64, 58, 13), 0.85);
        spawnNormal(new SkeletonShield(gp, 15712, 3776, 68, 128, 13), 0.82);
        spawnNormal(new ForestGoblin(gp, 15528, 3776, 58, 96, 14), 0.82);
        spawnNormal(new CaveBat(gp, 16000, 3616, 68, 56, 13), 0.85);
        spawnNormal(new BloodEye(gp, 16096, 3606, 64, 58, 13), 0.82);
        spawnNormal(new CaveBat(gp, 15912, 3626, 68, 56, 14), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new UndeadWarrior(gp, 16256, 3620, 74, 132, 15));
    }
}
