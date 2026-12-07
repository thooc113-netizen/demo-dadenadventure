package Map;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.Door;
import NPC.FoxTraveler;
import NPC.JewelerDoor;
import NPC.Obelisk;
import NPC.PotionShopEntrance;
import NPC.SlaveMerchant;
import entities.*;
import main.gamepanel;

public class SunsetValleySpawnMap extends Map {
    private final GetImageClass img = new GetImageClass();
    public VFXDraw flame;
    private static final int[][] GLOW_POINTS = {
    };

    public SunsetValleySpawnMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SunsetValleySpawnMap";
        this.bgmPath = "/Music/sunset_valley.mp3";

        this.mapWidth = 96;
        this.mapHeight = 52;
        this.spawnX = 3072;
        this.spawnY = 2240;

        this.beamOriginX = 3072;
        this.beamOriginY = 1024;
        this.useDarkness = true;

        this.tmxPath = "/Map/SunsetValley/SunsetValleySpawn.tmx";
        this.groundTilesetPath = "/Map/SunsetValley/TX Tileset Ground_DarkForest.png";
        this.foreTilesetPath = "/Map/SunsetValley/fore_DarkForest.png";
        this.propsTilesetPath = "/Map/SunsetValley/TX Village Props.png";
        this.props2TilesetPath = "/Map/SunsetValley/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/SunsetValley/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/SunsetValley/SunsetValley_BackWall_Mid.png";
        this.props5TilesetPath = "/Map/SunsetValley/SunsetValley_BackWall_Far.png";
        this.props6TilesetPath = "/Map/TrainingGround/TX Village Props_2.png";

        this.background = new BufferedImage[6];
        this.parallaxFactors = new double[] { 0.01, 0.04, 0.08, 0.14, 0.22, 0.32 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f };

        this.firefly = true;
        this.fireflytick = 16;
        this.voidSpores = false;
        this.rain = false;
        this.embers = false;
        this.fallingLeaves = true;

        this.dropItemPool = new int[] { 1002, 1003, 1005, 1009, 1012, 2002, 2003, 2006, 3002, 3005, 4002, 4005, 5002, 5005 };
        this.dropQualityBonus = 1.0;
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
        punchLightHole(g, (1152 - camX) / LIGHT_SCALE, (2241 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (4992 - camX) / LIGHT_SCALE, (2241 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(1152, 2241 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(4992, 2241 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(3072, 2286, 220, new Color(255, 165, 65), 0.72f * pulse);
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 210, 120) : new Color(255, 160, 85);
            addGlowWorld(GLOW_POINTS[i][0], GLOW_POINTS[i][1], 135, c, 0.42f * pulse);
        }
    }

    @Override
    public void onEnterMap() {
        super.onEnterMap();
        flame = new VFXDraw(0, 0, 3072, 2286, img.loadFlameFx(), playstate.player, gp);
        flame.vfxscale = 2;
        flame.speed = 6;
        playstate.vfxlist.add(flame);
        Obelisk backObelisk = new Obelisk(0, 0, 1152, 2241, playstate.player, gp, () -> new TrainingGroundMap(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 4992, 2241, playstate.player, gp, () -> new SunsetValleyMap(playstate, gp));
        playstate.vfxlist.add(nextObelisk);

        SlaveMerchant slaveMerchant = new SlaveMerchant(0, 0, 2496, 2304, playstate.player, gp);
        playstate.vfxlist.add(slaveMerchant);

        Door blacksmithDoor = new Door(0, 0, 4361, 2306, playstate.player, gp, Door.DoorType.BLACKSMITH, () -> {
            BlacksmithHomeMap target = new BlacksmithHomeMap(playstate, gp, () -> new SunsetValleySpawnMap(playstate, gp), 4361, 2296, "Exit to Sunset Valley");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(blacksmithDoor);

        JewelerDoor jewelerDoor = new JewelerDoor(0, 0, 757, 2307, playstate.player, gp, () -> {
            JewelerHomeMap target = new JewelerHomeMap(playstate, gp, () -> new SunsetValleySpawnMap(playstate, gp), 757, 2296, "Exit to Sunset Valley");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(jewelerDoor);

        PotionShopEntrance potionEntrance = new PotionShopEntrance(1536, 2306, playstate.player, gp, () -> {
            PotionHomeMap target = new PotionHomeMap(playstate, gp, () -> new SunsetValleySpawnMap(playstate, gp), 1536, 2296, "Exit to Sunset Valley");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(potionEntrance);

        FoxTraveler foxNpc = new FoxTraveler(0, 0, 2080, 2368, playstate.player, gp);
        playstate.vfxlist.add(foxNpc);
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
    }
}
