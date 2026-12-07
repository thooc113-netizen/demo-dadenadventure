package Map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.Jeweler;
import NPC.JewelerDoor;
import java.util.function.Supplier;
import main.gamepanel;

public class JewelerHomeMap extends Map {
    private final Supplier<Map> returnMapSupplier;
    private final int returnX;
    private final int returnY;
    private final String exitDoorLabel;

    public JewelerHomeMap(PlayState playstate, gamepanel gp) {
        this(playstate, gp, () -> new TrainingGroundMap(playstate, gp), 3637, 13880, "Exit to Cavern");
    }

    public JewelerHomeMap(PlayState playstate, gamepanel gp, Supplier<Map> returnMapSupplier, int returnX, int returnY, String exitDoorLabel) {
        super(playstate, gp);
        this.returnMapSupplier = returnMapSupplier;
        this.returnX = returnX;
        this.returnY = returnY;
        this.exitDoorLabel = (exitDoorLabel != null && !exitDoorLabel.isEmpty()) ? exitDoorLabel : "Exit to Cavern";
        this.bgmPath = "/Music/town.mp3";
        this.name = "Elara's Atelier";
        this.mapWidth = 32;
        this.mapHeight = 20;
        this.spawnX = 544;
        this.spawnY = 768;

        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/JewelerHome/JewelerHome.tmx";
        this.groundTilesetPath = "/Map/JewelerHome/TX Tileset Ground_Wood_Interior.png";
        this.foreTilesetPath = "/Map/JewelerHome/fore_DarkForest.png";
        this.propsTilesetPath = "/Map/JewelerHome/TX Village Props.png";
        this.props2TilesetPath = "/Map/JewelerHome/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/JewelerHome/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/JewelerHome/TX Village Props_4.png";
        this.props5TilesetPath = "/Map/JewelerHome/Cave_Background_Tileset.png";
        this.props6TilesetPath = "/Map/JewelerHome/Interior_Props.png";

        this.background = new BufferedImage[4];
        this.parallaxFactors = new double[] { 0.05, 0.12, 0.25, 0.25 };
        this.parallaxAlphas = new float[] { 1.0f, 1.0f, 0.25f, 1.0f };

        this.voidSpores = true;
        this.embers = false;
        this.firefly = false;
        this.rain = false;
        this.fallingLeaves = false;
        loadBackGround();
    }

    @Override
    public void initLights() {
        super.initLights();
        if (baseDarkness == null) return;
        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(AlphaComposite.Src);
        LinearGradientPaint coolAtelier = new LinearGradientPaint(
        0, 0, 0, lightMapH,
        new float[] { 0.0f, 1.0f },
        new Color[] { new Color(6, 14, 18, 152), new Color(3, 8, 14, 178) });
        gBase.setPaint(coolAtelier);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void onEnterMap() {
        Jeweler jeweler = new Jeweler(0, 0, 1120, 832, playstate.player, gp);
        playstate.vfxlist.add(jeweler);

        JewelerDoor exitDoor = new JewelerDoor(0, 0, 512, 774, playstate.player, gp, () -> {
            Map dest;
            if (returnMapSupplier != null) {
                dest = returnMapSupplier.get();
            } else {
                dest = new TrainingGroundMap(playstate, gp);
            }
            playstate.changeMapWithTransition(dest, returnX, returnY);
        });
        exitDoor.name = exitDoorLabel;
        playstate.vfxlist.add(exitDoor);
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        punchLightHole(g, (704 - gp.cameraX) / LIGHT_SCALE, (576 - gp.cameraY) / LIGHT_SCALE, 72);
        punchLightHole(g, (1408 - gp.cameraX) / LIGHT_SCALE, (576 - gp.cameraY) / LIGHT_SCALE, 72);
        punchLightHole(g, (411 - gp.cameraX) / LIGHT_SCALE, (558 - gp.cameraY) / LIGHT_SCALE, 64);
        punchLightHole(g, (1563 - gp.cameraX) / LIGHT_SCALE, (558 - gp.cameraY) / LIGHT_SCALE, 64);
        punchLightHole(g, (990 - gp.cameraX) / LIGHT_SCALE, (362 - gp.cameraY) / LIGHT_SCALE, 76);

        punchLightHole(g, (992 - gp.cameraX) / LIGHT_SCALE, (800 - gp.cameraY) / LIGHT_SCALE, 46);
        punchLightHole(g, (1120 - gp.cameraX) / LIGHT_SCALE, (776 - gp.cameraY) / LIGHT_SCALE, 68);
        punchLightHole(g, (1184 - gp.cameraX) / LIGHT_SCALE, (800 - gp.cameraY) / LIGHT_SCALE, 46);
        punchLightHole(g, (1440 - gp.cameraX) / LIGHT_SCALE, (800 - gp.cameraY) / LIGHT_SCALE, 46);
        punchLightHole(g, (512 - gp.cameraX) / LIGHT_SCALE, (756 - gp.cameraY) / LIGHT_SCALE, 48);
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float pulse = 0.96f + 0.04f * (float) Math.sin(atmosphereTick * 1.8);
        Color cyanGlow = new Color(90, 220, 255);
        Color redGlow  = new Color(255, 85, 115);
        Color warmGlow = new Color(255, 210, 130);

        Color caveWindowGlow = new Color(145, 232, 192);
        addBrightGlowWorld(704, 576, 200, caveWindowGlow, 0.62f);
        addBrightGlowWorld(1408, 576, 200, caveWindowGlow, 0.62f);
        addBrightGlowWorld(411, 558, 185, warmGlow, 0.74f * pulse);
        addBrightGlowWorld(1563, 558, 185, warmGlow, 0.74f * pulse);
        addBrightGlowWorld(990, 362, 215, warmGlow, 0.76f * pulse);

        addBrightGlowWorld(992, 800, 155, cyanGlow, 0.80f * pulse);
        addBrightGlowWorld(1120, 796, 145, warmGlow, 0.72f * pulse);
        addBrightGlowWorld(1184, 800, 155, redGlow, 0.80f * pulse);
        addBrightGlowWorld(1440, 800, 155, cyanGlow, 0.80f * pulse);
    }

    private static final java.util.Map<Integer, BufferedImage> BRIGHT_TINT_CACHE = new java.util.HashMap<>();

    private static BufferedImage getBrightLightTint(Color c) {
        int r = c.getRed(), g = c.getGreen(), b = c.getBlue();
        int rgbKey = ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
        BufferedImage cached = BRIGHT_TINT_CACHE.get(rgbKey);
        if (cached != null) return cached;
        int baseRadius = 64;
        int size = baseRadius * 2;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        int coreR = Math.min(255, r + 110);
        int coreG = Math.min(255, g + 110);
        int coreB = Math.min(255, b + 110);
        float[] dist = { 0.0f, 0.22f, 0.48f, 0.76f, 1.0f };
        Color[] colors = {
            new Color(coreR, coreG, coreB, 245),
            new Color(r, g, b, 195),
            new Color(r, g, b, 115),
            new Color(r, g, b, 42),
            new Color(r, g, b, 0)
        };
        g2.setPaint(new java.awt.RadialGradientPaint(baseRadius, baseRadius, baseRadius, dist, colors));
        g2.fillOval(0, 0, size, size);
        g2.dispose();
        BRIGHT_TINT_CACHE.put(rgbKey, img);
        return img;
    }

    private void addBrightGlowWorld(int worldX, int worldY, int worldRadius, Color color, float intensity) {
        if (glowBuffer == null || color == null || worldRadius <= 0 || intensity <= 0f) return;
        int scale = USE_HALF_RES_WORLD_ADDITIVE ? LIGHT_SCALE : GLOW_SCALE;
        int bufW = USE_HALF_RES_WORLD_ADDITIVE ? lightMapW : glowW;
        int bufH = USE_HALF_RES_WORLD_ADDITIVE ? lightMapH : glowH;
        int cx = (worldX - gp.cameraX) / scale;
        int cy = (worldY - gp.cameraY) / scale;
        int r = Math.max(2, worldRadius / scale);
        if (cx + r < 0 || cx - r >= bufW || cy + r < 0 || cy - r >= bufH) return;
        addGlowToBuffer(glowBuffer, getBrightLightTint(color), cx, cy, r, intensity);
    }

    @Override
    public void loadBackGround() {
        String[] paths = {
            "/Map/JewelerHome/DarkForest_Background.png",
            "/Map/JewelerHome/DarkForest_Middleground.png",
            "/Map/JewelerHome/DarkForest_Shadow.png",
            "/Map/JewelerHome/DarkForest_Foreground.png"
        };
        for (int i = 0; i < paths.length; i++) {
            try (var is = getClass().getResourceAsStream(paths[i])) {
                if (is != null) background[i] = ImageIO.read(is);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void spawnMob() {}
}
