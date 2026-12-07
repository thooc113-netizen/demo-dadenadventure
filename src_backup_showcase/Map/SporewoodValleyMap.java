package Map;

import entities.*;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.Obelisk;
import entities.Broco;
import entities.Bush;
import entities.Golem;
import entities.Imp;
import entities.Mushroom;
import entities.PoisonSkull;
import entities.SilverWolf;
import entities.Slime;
import entities.TheEye;
import main.gamepanel;

public class SporewoodValleyMap extends Map {

    private static final int[][] PINK_MUSHROOM_LIGHTS = {
        { 832, 4614 },
        { 1248, 4515 },
        { 2976, 4899 },
        { 4416, 5254 },
        { 6368, 4899 },
        { 8384, 4870 },
        { 10656, 4387 },
        { 12928, 3718 },
        { 14368, 3619 },
        { 3136, 4416 },
        { 6976, 4160 },
        { 8256, 4160 },
        { 672, 4643 },
        { 2336, 4899 },
        { 4256, 5283 },
        { 7328, 4899 },
        { 6816, 3747 },
        { 11104, 4195 },
        { 14304, 3619 },
        { 1568, 4643 },
        { 3680, 4899 },
        { 7968, 4899 },
        { 13728, 3747 },
        { 2560, 4870 },
        { 12736, 3718 }
    };

    private static final int[][] AMBER_MUSHROOM_LIGHTS = {
        { 2048, 4771 },
        { 3392, 4038 },
        { 4736, 5283 },
        { 7488, 4870 },
        { 6432, 3747 },
        { 8064, 3747 },
        { 11680, 4003 },
        { 15104, 3718 },
        { 16160, 3747 },
        { 7616, 4096 },
        { 11008, 3904 },
        { 1184, 4515 },
        { 3424, 4899 },
        { 8544, 4899 },
        { 8160, 3747 },
        { 13216, 3747 },
        { 15392, 3747 },
        { 2752, 4899 },
        { 6144, 4899 },
        { 7552, 3747 },
        { 14912, 3747 },
        { 6720, 4870 }
    };

    private static final int[][] CYAN_TREE_LIGHTS = {
        { 448, 4528 },
        { 1120, 4457 },
        { 2784, 4841 },
        { 5312, 4784 },
        { 7008, 4841 },
        { 8160, 4841 },
        { 9760, 4201 },
        { 10464, 4329 },
        { 12672, 3632 },
        { 14944, 3689 }
    };

    private static final int ARENA_CENTER_X = 14400; // Zone 5 Grand Sporewood Arena Altar Dais (col 225)
    private static final int ARENA_FLOOR_Y  = 3712;  // row 58

    private static final Color PINK_SPORE_TINT  = new Color(255, 115, 205);
    private static final Color AMBER_SPORE_TINT = new Color(255, 165, 95);
    private static final Color CYAN_CANOPY_TINT = new Color(85, 225, 245);
    private static final Color SUNBEAM_TINT     = new Color(255, 228, 190);
    private static final Color OBELISK_TINT     = new Color(145, 235, 220);

    public SporewoodValleyMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.bgmPath = "/Music/the_botane.mp3";
        this.name = "Sporewood Valley";
        this.mapWidth = 260;
        this.mapHeight = 104;

        // Zone 1 Twilight Trailhead spawn (col 8, standing on row 74)
        this.spawnX = 512;
        this.spawnY = 4544;

        // Open-sky twilight sunbeam streaming onto the Zone 5 Grand Sporewood Arena dais
        this.beamOriginX = ARENA_CENTER_X;
        this.beamOriginY = 1800;
        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/SporewoodValley/SporewoodValley.tmx";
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

        this.dropQualityBonus = 1.75;
        this.dropItemPool = new int[] { 79, 80, 81, 82, 83, 84, 85, 86, 25, 26, 27, 28, 29, 30, 31, 32, 97, 98, 99, 100, 101, 102, 44, 45, 50, 51, 53, 54, 55, 56, 57, 58, 62, 63, 67, 68, 72, 73, 77, 78, 204, 205, 209, 214, 218, 223, 229 , 234 };
        loadBackGround();
    }

    @Override
    public void initLights() {
        super.initLights();
        if (baseDarkness == null) return;

        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(AlphaComposite.Src);
        LinearGradientPaint twilightVeil = new LinearGradientPaint(
                0, 0, 0, lightMapH,
                new float[] { 0.0f, 0.55f, 1.0f },
                new Color[] {
                    new Color(34, 22, 36, 68),
                    new Color(26, 18, 30, 84),
                    new Color(18, 12, 24, 102)
                });
        gBase.setPaint(twilightVeil);
        gBase.fillRect(0, 0, lightMapW, lightMapH);

        gBase.setComposite(AlphaComposite.SrcOver);
        gBase.setPaint(new RadialGradientPaint(
                lightMapW / 2f, lightMapH / 2f, Math.max(lightMapW, lightMapH) * 0.72f,
                new float[] { 0.0f, 0.76f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), new Color(18, 12, 36, 16), new Color(8, 6, 22, 48) }));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        for (int[] m : PINK_MUSHROOM_LIGHTS) {
            punchLightHole(g, (m[0] - gp.cameraX) / LIGHT_SCALE, (m[1] - gp.cameraY) / LIGHT_SCALE, 38);
        }
        for (int[] m : AMBER_MUSHROOM_LIGHTS) {
            punchLightHole(g, (m[0] - gp.cameraX) / LIGHT_SCALE, (m[1] - gp.cameraY) / LIGHT_SCALE, 40);
        }
        for (int[] t : CYAN_TREE_LIGHTS) {
            punchLightHole(g, (t[0] - gp.cameraX) / LIGHT_SCALE, (t[1] - gp.cameraY) / LIGHT_SCALE, 56);
        }
        punchLightHole(g, (ARENA_CENTER_X - gp.cameraX) / LIGHT_SCALE, (ARENA_FLOOR_Y - 96 - gp.cameraY) / LIGHT_SCALE, 105);
        punchLightHole(g, (448 - gp.cameraX) / LIGHT_SCALE, (4608 - gp.cameraY) / LIGHT_SCALE, 52);
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float sporePulse = 0.90f + 0.10f * (float) Math.sin(atmosphereTick * 1.9);
        float treePulse  = 0.93f + 0.07f * (float) Math.sin(atmosphereTick * 1.2);
        float sunPulse   = 0.92f + 0.08f * (float) Math.sin(atmosphereTick * 1.5);

        for (int[] m : PINK_MUSHROOM_LIGHTS) {
            addGlowWorld(m[0], m[1], 140, PINK_SPORE_TINT, 0.56f * sporePulse);
        }
        for (int[] m : AMBER_MUSHROOM_LIGHTS) {
            addGlowWorld(m[0], m[1], 150, AMBER_SPORE_TINT, 0.58f * sporePulse);
        }
        for (int[] t : CYAN_TREE_LIGHTS) {
            addGlowWorld(t[0], t[1], 210, CYAN_CANOPY_TINT, 0.34f * treePulse);
        }

        addGlowWorld(ARENA_CENTER_X, ARENA_FLOOR_Y - 64, 300, SUNBEAM_TINT, 0.40f * sunPulse);
        addGlowWorld(448, 4608, 165, OBELISK_TINT, 0.44f * treePulse);
    }

    @Override
    public void onEnterMap() {
        Obelisk backToTraining = new Obelisk(0, 0, 448, 4736 - 127, playstate.player, gp, () -> new SporewoodSpawnMap(playstate, gp));
        playstate.vfxlist.add(backToTraining);
        Obelisk toStage2 = new Obelisk(0, 0, 15360, 3840 - 127, playstate.player, gp, () -> new SporewoodStage2Map(playstate, gp));
        playstate.vfxlist.add(toStage2);

        occludeBeamWithGround();
        super.onEnterMap();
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
            try (var is = getClass().getResourceAsStream(paths[i])) {
                if (is != null) {
                    background[i] = ImageIO.read(is);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void spawnMob() {
        // Quai thuong (scale 0.85x), cang ve cuoi rung bao tu cang day dac — KHONG spawn Boss o day
        spawnNormal(new ToxicMushroom(gp, 2550, 4800, 60, 96, 14), 0.85);
        spawnNormal(new ForestGoblin(gp, 3300, 4800, 58, 96, 14), 0.85);
        spawnNormal(new IceGhost(gp, 4200, 4560, 64, 76, 15), 0.85);
        spawnNormal(new PoisonSkull(gp, 5400, 4800, 76, 86, 15), 0.85);
        spawnNormal(new CaveBat(gp, 6500, 4580, 68, 56, 15), 0.85);
        spawnNormal(new ToxicMushroom(gp, 7500, 4800, 60, 96, 15), 0.85);
        spawnNormal(new ForestGoblin(gp, 8500, 4760, 58, 96, 16), 0.85);
        spawnNormal(new IceGhost(gp, 9408, 4320, 64, 76, 16), 0.85);
        // Mat do day dan ve cuoi rung bao tu
        spawnNormal(new PoisonSkull(gp, 10500, 4320, 76, 86, 16), 0.82);
        spawnNormal(new CaveBat(gp, 11100, 3920, 68, 56, 16), 0.82);
        spawnNormal(new ToxicMushroom(gp, 11700, 3950, 60, 96, 16), 0.82);
        spawnNormal(new ForestGoblin(gp, 12300, 3820, 58, 96, 17), 0.82);
        spawnNormal(new IceGhost(gp, 12772, 3620, 64, 76, 17), 0.82);
        spawnNormal(new PoisonSkull(gp, 13500, 3680, 76, 86, 17), 0.82);
        spawnNormal(new CaveBat(gp, 14100, 3520, 68, 56, 17), 0.82);
        spawnNormal(new ToxicMushroom(gp, 14550, 3572, 60, 96, 17), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new AshKnight(gp, 14960, 3646, 90, 175, 18));
    }
}
