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

public class RockyPassSpawnMap extends Map {
    private final GetImageClass img = new GetImageClass();
    public VFXDraw flame;
    private static final int[][] GLOW_POINTS = {
        { 2144, 2328 },
        { 4704, 2328 },
        { 224, 920 },
        { 3936, 2328 },
        { 5728, 920 },
        { 864, 2328 },
        { 2720, 2264 },
        { 1568, 2328 },
    };

    public RockyPassSpawnMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.name = "RockyPassSpawnMap";
        this.bgmPath = "/Music/the_botane.mp3";

        this.mapWidth = 96;
        this.mapHeight = 52;
        this.spawnX = 3072;
        this.spawnY = 2240;

        this.beamOriginX = 3072;
        this.beamOriginY = 896;
        this.useDarkness = true;

        this.tmxPath = "/Map/RockyPass/RockyPassSpawn.tmx";
        this.groundTilesetPath = "/Map/RockyPass/RockyPass_Ground.png";
        this.propsTilesetPath  = "/Map/RockyPass/RockyPass_BackWall_Mid.png";
        this.foreTilesetPath   = "/Map/RockyPass/RockyPass_BackWall_Far.png";
        this.props2TilesetPath = "/Map/RockyPass/RockyPass_FloraProps.png";
        this.props3TilesetPath = "/Map/TrainingGround/TX Village Props_2.png";
        this.props4TilesetPath = "/Map/TrainingGround/TX Village Props_3.png";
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

        this.dropItemPool = new int[] { 1003, 1005, 1006, 1009, 1010, 1012, 2003, 2005, 2006, 3003, 3005, 4003, 4005, 5003, 5005 };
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
            Color c = (i % 2 == 0) ? new Color(255, 75, 115) : new Color(255, 165, 95);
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

        Obelisk nextObelisk = new Obelisk(0, 0, 4992, 2241, playstate.player, gp, () -> new RockyPassMap(playstate, gp));
        playstate.vfxlist.add(nextObelisk);

        Door blacksmithDoor = new Door(0, 0, 4233, 2306, playstate.player, gp, Door.DoorType.BLACKSMITH, () -> {
            BlacksmithHomeMap target = new BlacksmithHomeMap(playstate, gp, () -> new RockyPassSpawnMap(playstate, gp), 4233, 2296, "Exit to Rocky Pass");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(blacksmithDoor);

        JewelerDoor jewelerDoor = new JewelerDoor(0, 0, 757, 2307, playstate.player, gp, () -> {
            JewelerHomeMap target = new JewelerHomeMap(playstate, gp, () -> new RockyPassSpawnMap(playstate, gp), 757, 2296, "Exit to Rocky Pass");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(jewelerDoor);

        PotionShopEntrance potionEntrance = new PotionShopEntrance(1536, 2306, playstate.player, gp, () -> {
            PotionHomeMap target = new PotionHomeMap(playstate, gp, () -> new RockyPassSpawnMap(playstate, gp), 1536, 2296, "Exit to Rocky Pass");
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(potionEntrance);

        FoxTraveler foxNpc = new FoxTraveler(0, 0, 2080, 2368, playstate.player, gp);
        playstate.vfxlist.add(foxNpc);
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
    }
}
