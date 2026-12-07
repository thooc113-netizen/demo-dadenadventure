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

public class RockyPassBossMap extends Map {
    private static final int[][] GLOW_POINTS = {
        { 5280, 792 },
        { 1888, 2328 },
        { 3680, 2328 },
        { 160, 792 },
    };

    public RockyPassBossMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "RockyPassBossMap";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 88;
        this.mapHeight = 48;
        this.spawnX = 1152;
        this.spawnY = 2304;

        this.beamOriginX = 2816;
        this.beamOriginY = 768;
        this.useDarkness = true;

        this.tmxPath = "/Map/RockyPass/RockyPassBoss.tmx";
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

        this.dropItemPool = new int[] { 79, 80, 81, 82, 83, 84, 85, 86, 25, 26, 27, 28, 29, 30, 31, 32, 97, 98, 99, 100, 101, 44, 45, 50, 51, 54, 55, 56, 57, 58, 62, 63, 67, 68, 72, 73, 77, 78, 204, 205, 214, 229 , 233 };
        this.dropQualityBonus = 1.95;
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
        punchLightHole(g, (896 - camX) / LIGHT_SCALE, (2177 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (4736 - camX) / LIGHT_SCALE, (2177 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(896, 2177 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(4736, 2177 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);

        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 75, 115) : new Color(255, 165, 95);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        Obelisk backObelisk = new Obelisk(0, 0, 896, 2177, playstate.player, gp, () -> new RockyPassStage3Map(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 4736, 2177, playstate.player, gp, () -> new SporewoodSpawnMap(playstate, gp));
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
        spawnArenaBoss(new ShadowDemon(gp, 3328, 2189, 100, 175, 19), 1.05);
    }
}
