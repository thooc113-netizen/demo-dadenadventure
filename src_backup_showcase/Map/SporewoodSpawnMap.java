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
import entities.*;
import main.gamepanel;

public class SporewoodSpawnMap extends Map {
    private final GetImageClass img = new GetImageClass();
    public VFXDraw flame;
    private static final int[][] GLOW_POINTS = {
        { 4480, 2304 },
        { 256, 896 },
        { 1856, 2304 },
        { 5824, 896 },
        { 4448, 2392 },
        { 224, 984 },
        { 2400, 2392 },
        { 1824, 2392 },
        { 5856, 984 },
        { 3744, 2392 },
        { 864, 2392 },
    };

    public SporewoodSpawnMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "SporewoodSpawnMap";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 96;
        this.mapHeight = 52;
        this.spawnX = 3072;
        this.spawnY = 2240;

        this.beamOriginX = 3072;
        this.beamOriginY = 896;
        this.useDarkness = true;

        this.tmxPath = "/Map/SporewoodValley/SporewoodSpawn.tmx";
        this.groundTilesetPath = "/Map/SporewoodValley/Sporewood_Ground.png";
        this.propsTilesetPath  = "/Map/SporewoodValley/Sporewood_ArchBack.png";
        this.foreTilesetPath   = "/Map/SporewoodValley/Sporewood_FloraProps.png";
        this.props2TilesetPath = "/Map/TrainingGround/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/TrainingGround/TX Village Props_3.png";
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

        this.dropItemPool = new int[] { 1004, 1006, 1007, 1010, 1011, 2004, 2006, 3004, 3006, 4004, 4006, 5004, 5006 };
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
        punchLightHole(g, (1152 - camX) / LIGHT_SCALE, (2305 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
        punchLightHole(g, (4992 - camX) / LIGHT_SCALE, (2305 + 40 - camY) / LIGHT_SCALE, 180 / LIGHT_SCALE);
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
        addGlowWorld(1152, 2305 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(4992, 2305 + 40, 175, new Color(145, 235, 215), 0.55f * pulse);
        addGlowWorld(3072, 2286, 220, new Color(255, 165, 65), 0.72f * pulse);
        for (int i = 0; i < GLOW_POINTS.length; i++) {
            Color c = (i % 2 == 0) ? new Color(255, 115, 205) : new Color(85, 225, 245);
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
        Obelisk backObelisk = new Obelisk(0, 0, 1152, 2305, playstate.player, gp, () -> new TrainingGroundMap(playstate, gp));
        playstate.vfxlist.add(backObelisk);

        Obelisk nextObelisk = new Obelisk(0, 0, 4992, 2305, playstate.player, gp, () -> new SporewoodValleyMap(playstate, gp));
        playstate.vfxlist.add(nextObelisk);

        Door blacksmithDoor = new Door(0, 0, 4297, 2370, playstate.player, gp, Door.DoorType.BLACKSMITH, () -> {
            BlacksmithHomeMap target = new BlacksmithHomeMap(playstate, gp, () -> new SporewoodSpawnMap(playstate, gp), 4297, 2360, "Exit to Sporewood");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(blacksmithDoor);

        JewelerDoor jewelerDoor = new JewelerDoor(0, 0, 757, 2371, playstate.player, gp, () -> {
            JewelerHomeMap target = new JewelerHomeMap(playstate, gp, () -> new SporewoodSpawnMap(playstate, gp), 757, 2360, "Exit to Sporewood");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(jewelerDoor);

        PotionShopEntrance potionEntrance = new PotionShopEntrance(1536, 2370, playstate.player, gp, () -> {
            PotionHomeMap target = new PotionHomeMap(playstate, gp, () -> new SporewoodSpawnMap(playstate, gp), 1536, 2360, "Exit to Sporewood");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(potionEntrance);

        FoxTraveler foxNpc = new FoxTraveler(0, 0, 2080, 2432, playstate.player, gp);
        playstate.vfxlist.add(foxNpc);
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
    }
}
