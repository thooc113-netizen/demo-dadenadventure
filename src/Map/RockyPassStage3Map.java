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

public class RockyPassStage3Map extends Map {

    private static final int[][] GLOW_POINTS = {
        { 4448, 4568 },
        { 8352, 4184 },
        { 11232, 3992 },
        { 17248, 3416 },
        { 3104, 4568 },
        { 12832, 3800 },
        { 9120, 4184 },
        { 15648, 3608 },
        { 15072, 3608 },
        { 7200, 4376 },
        { 12192, 3992 },
        { 3680, 4120 },
        { 5728, 4376 },
        { 352, 920 },
        { 16544, 3608 },
        { 18400, 3416 },
        { 13856, 3800 },
        { 1440, 4760 },
    };

    public RockyPassStage3Map(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "RockyPassStage3Map";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 300;
        this.mapHeight = 100;
        this.spawnX = 1152;
        this.spawnY = 4736;

        this.beamOriginX = 9600;
        this.beamOriginY = 1280;
        this.useDarkness = true;

        this.tmxPath = "/Map/RockyPass/RockyPassStage3.tmx";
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

        this.dropItemPool = new int[] { 79, 80, 81, 82, 83, 84, 85, 86, 25, 26, 27, 28, 96, 97, 98, 99, 100, 44, 45, 50, 51, 53, 54, 55, 56, 57, 58, 62, 67, 72, 77, 204, 209, 214, 218, 223, 228 , 233 };
        this.dropQualityBonus = 1.70;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (4673 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (18048 - camX) / LIGHT_SCALE, (3329 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 4673 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(18048, 3329 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 75, 115) : new Color(255, 165, 95);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 4673, playstate.player, gp, () -> new RockyPassStage2Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 18048, 3329, playstate.player, gp, () -> new RockyPassBossMap(playstate, gp));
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
        spawnNormal(new CaveBat(gp, 2560, 4512, 68, 56, 13), 0.85);
        spawnNormal(new SkeletonShield(gp, 3712, 4480, 68, 128, 13), 0.85);
        spawnNormal(new TheEye(gp, 4864, 4320, 72, 76, 13), 0.85);
        spawnNormal(new OrcBrute(gp, 6016, 4288, 96, 175, 13), 0.85);
        spawnNormal(new CaveBat(gp, 7168, 4128, 68, 56, 13), 0.85);
        spawnNormal(new TheEye(gp, 8320, 3680, 72, 76, 13), 0.85);
        spawnNormal(new PoisonSkull(gp, 9472, 4096, 76, 86, 13), 0.85);
        spawnNormal(new CaveBat(gp, 10624, 3744, 68, 56, 13), 0.85);
        spawnNormal(new UndeadWarrior(gp, 11776, 3904, 74, 132, 14), 0.85);
        spawnNormal(new TheEye(gp, 11872, 3734, 72, 76, 14), 0.82);
        spawnNormal(new CaveBat(gp, 12800, 3296, 68, 56, 14), 0.85);
        spawnNormal(new SkeletonShield(gp, 12896, 3712, 68, 128, 14), 0.82);
        spawnNormal(new TheEye(gp, 13696, 3552, 72, 76, 14), 0.85);
        spawnNormal(new CaveBat(gp, 13792, 3542, 68, 56, 14), 0.82);
        spawnNormal(new OrcBrute(gp, 14464, 3712, 96, 175, 14), 0.85);
        spawnNormal(new PoisonSkull(gp, 14560, 3712, 76, 86, 14), 0.82);
        spawnNormal(new TheEye(gp, 15104, 3360, 72, 76, 14), 0.85);
        spawnNormal(new CaveBat(gp, 15072, 3350, 68, 56, 14), 0.82);
        spawnNormal(new UndeadWarrior(gp, 15744, 3520, 74, 132, 14), 0.85);
        spawnNormal(new TheEye(gp, 15840, 3350, 72, 76, 14), 0.82);
        spawnNormal(new CaveBat(gp, 15656, 3370, 68, 56, 15), 0.82);
        spawnNormal(new TheEye(gp, 16256, 3360, 72, 76, 14), 0.85);
        spawnNormal(new SkeletonShield(gp, 16352, 3520, 68, 128, 14), 0.82);
        spawnNormal(new OrcBrute(gp, 16168, 3520, 96, 175, 15), 0.82);
        spawnNormal(new CaveBat(gp, 16768, 3168, 68, 56, 14), 0.85);
        spawnNormal(new TheEye(gp, 16864, 3158, 72, 76, 14), 0.82);
        spawnNormal(new CaveBat(gp, 16680, 3178, 68, 56, 15), 0.82);
        spawnNormal(new PoisonSkull(gp, 17280, 3328, 76, 86, 14), 0.85);
        spawnNormal(new UndeadWarrior(gp, 17376, 3328, 74, 132, 14), 0.82);
        spawnNormal(new TheEye(gp, 17192, 3178, 72, 76, 15), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new Wraith(gp, 17408, 3172, 110, 160, 16));
    }
}
