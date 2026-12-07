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
import entities.Djuac2;
import entities.Golem;
import entities.Imp;
import entities.Mushroom;
import entities.PoisonSkull;
import entities.ShadowDemon;
import entities.SilverWolf;
import entities.Slime;
import entities.TheEye;
import main.gamepanel;

public class RockyPassMap extends Map {

    private static final int[][] CRYSTAL_LIGHTS = {
        { 704, 4358 },
        { 1920, 4614 },
        { 3456, 4614 },
        { 4416, 4998 },
        { 5696, 4614 },
        { 7744, 4614 },
        { 6080, 3206 },
        { 9600, 4230 },
        { 10816, 3846 },
        { 12672, 3590 },
        { 13440, 3462 },
        { 14592, 3590 },
        { 1344, 4358 },
        { 5504, 4614 },
        { 12160, 3590 }
    };

    private static final int[][] MUSHROOM_LIGHTS = {
        { 2496, 4614 },
        { 4544, 5027 },
        { 6784, 4614 },
        { 7360, 3235 },
        { 13760, 3590 },
        { 2016, 4643 },
        { 6304, 4643 },
        { 13344, 3491 },
        { 2720, 4643 },
        { 8128, 4614 },
        { 14112, 3619 },
        { 3136, 3904 },
        { 6592, 3584 },
        { 7232, 3584 },
        { 10304, 3520 }
    };

    private static final int ARENA_CENTER_X = 13184; // Zone 5 Altar Dais (col 206)
    private static final int ARENA_FLOOR_Y  = 3584;  // row 56

    private static final Color CRYSTAL_TINT  = new Color(255, 75, 115);
    private static final Color MUSHROOM_TINT = new Color(255, 165, 95);
    private static final Color SUNBEAM_TINT  = new Color(255, 220, 185);
    private static final Color OBELISK_TINT  = new Color(155, 235, 215);

    public RockyPassMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.bgmPath = "/Music/the_botane.mp3";
        this.name = "Rocky Pass";
        this.mapWidth = 240;
        this.mapHeight = 96;

        // Zone 1 Canyon Trailhead spawn (col 8, standing on row 70)
        this.spawnX = 512;
        this.spawnY = 4288;

        this.beamOriginX = ARENA_CENTER_X;
        this.beamOriginY = 1600;
        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/RockyPass/RockyPass.tmx";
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

        this.dropQualityBonus = 1.50;
        this.dropItemPool = new int[] { 17, 18, 19, 20, 21, 22, 23, 24, 79, 80, 81, 82, 83, 84, 85, 86, 93, 94, 95, 96, 97, 98, 99, 43, 44, 49, 50, 53, 54, 55, 56, 57, 58, 61, 62, 66, 67, 71, 72, 76, 77, 203, 204, 208, 213, 217, 222, 228 , 233 };
        loadBackGround();
    }

    @Override
    public void initLights() {
        super.initLights();
        if (baseDarkness == null) return;

        // Lớp ánh sáng hẻm núi hoàng hôn ấm áp (sáng rõ cho map ngoài trời)
        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(AlphaComposite.Src);
        LinearGradientPaint canyonDusk = new LinearGradientPaint(
                0, 0, 0, lightMapH,
                new float[] { 0.0f, 0.55f, 1.0f },
                new Color[] {
                    new Color(44, 22, 28, 48),
                    new Color(34, 18, 22, 62),
                    new Color(24, 12, 16, 78)
                });
        gBase.setPaint(canyonDusk);
        gBase.fillRect(0, 0, lightMapW, lightMapH);

        gBase.setComposite(AlphaComposite.SrcOver);
        gBase.setPaint(new RadialGradientPaint(
                lightMapW / 2f, lightMapH / 2f, Math.max(lightMapW, lightMapH) * 0.75f,
                new float[] { 0.0f, 0.78f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), new Color(32, 14, 16, 14), new Color(18, 8, 12, 44) }));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        for (int[] c : CRYSTAL_LIGHTS) {
            punchLightHole(g, (c[0] - gp.cameraX) / LIGHT_SCALE, (c[1] - gp.cameraY) / LIGHT_SCALE, 42);
        }
        for (int[] m : MUSHROOM_LIGHTS) {
            punchLightHole(g, (m[0] - gp.cameraX) / LIGHT_SCALE, (m[1] - gp.cameraY) / LIGHT_SCALE, 36);
        }
        punchLightHole(g, (ARENA_CENTER_X - gp.cameraX) / LIGHT_SCALE, (ARENA_FLOOR_Y - 96 - gp.cameraY) / LIGHT_SCALE, 105);
        punchLightHole(g, (448 - gp.cameraX) / LIGHT_SCALE, (4352 - gp.cameraY) / LIGHT_SCALE, 52);
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float crystalPulse = 0.90f + 0.10f * (float) Math.sin(atmosphereTick * 2.1);
        float sunPulse     = 0.92f + 0.08f * (float) Math.sin(atmosphereTick * 1.5);

        for (int[] c : CRYSTAL_LIGHTS) {
            addGlowWorld(c[0], c[1], 145, CRYSTAL_TINT, 0.62f * crystalPulse);
        }
        for (int[] m : MUSHROOM_LIGHTS) {
            addGlowWorld(m[0], m[1], 135, MUSHROOM_TINT, 0.50f * crystalPulse);
        }

        addGlowWorld(ARENA_CENTER_X, ARENA_FLOOR_Y - 64, 300, SUNBEAM_TINT, 0.42f * sunPulse);
        addGlowWorld(448, 4352, 165, OBELISK_TINT, 0.44f * crystalPulse);
    }

    @Override
    public void onEnterMap() {
        Obelisk backToTraining = new Obelisk(0, 0, 448, 4480 - 127, playstate.player, gp, () -> new RockyPassSpawnMap(playstate, gp));
        playstate.vfxlist.add(backToTraining);
        Obelisk toStage2 = new Obelisk(0, 0, 14080, 3712 - 127, playstate.player, gp, () -> new RockyPassStage2Map(playstate, gp));
        playstate.vfxlist.add(toStage2);

        occludeBeamWithGround();
        super.onEnterMap();
    }

    @Override
    public void loadBackGround() {
        String[] paths = {
            "/Map/RockyPass/RockyPass_BG0_Sky.png",
            "/Map/RockyPass/RockyPass_BG1_Mid.png",
            "/Map/RockyPass/RockyPass_BG2_Near.png"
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
        // Quai thuong (scale 0.85x), cang ve cuoi hem nui cang day dac — KHONG spawn Boss o day
        spawnNormal(new ForestGoblin(gp, 2400, 4560, 58, 96, 10), 0.85);
        spawnNormal(new CaveBat(gp, 3300, 4632, 68, 56, 10), 0.85);
        spawnNormal(new PoisonSkull(gp, 4392, 4960, 76, 86, 11), 0.85);
        spawnNormal(new BloodEye(gp, 5200, 4520, 64, 58, 11), 0.85);
        spawnNormal(new SkeletonShield(gp, 6200, 4600, 68, 128, 11), 0.85);
        spawnNormal(new CaveBat(gp, 7200, 4480, 68, 56, 11), 0.85);
        spawnNormal(new ForestGoblin(gp, 8200, 4540, 58, 96, 12), 0.85);
        spawnNormal(new BloodEye(gp, 9100, 4280, 64, 58, 12), 0.85);
        // Mat do day dan ve cuoi hem nui
        spawnNormal(new PoisonSkull(gp, 10100, 4040, 76, 86, 12), 0.82);
        spawnNormal(new CaveBat(gp, 10600, 3860, 68, 56, 12), 0.82);
        spawnNormal(new SkeletonShield(gp, 11200, 3620, 68, 128, 12), 0.82);
        spawnNormal(new BloodEye(gp, 11700, 3480, 64, 58, 12), 0.82);
        spawnNormal(new CaveBat(gp, 12200, 3400, 68, 56, 13), 0.82);
        spawnNormal(new ForestGoblin(gp, 12700, 3480, 58, 96, 13), 0.82);
        spawnNormal(new PoisonSkull(gp, 13100, 3520, 76, 86, 13), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new OrcBrute(gp, 13680, 3428, 96, 175, 14));
    }
}
