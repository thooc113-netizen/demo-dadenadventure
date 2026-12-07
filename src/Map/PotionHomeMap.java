package Map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.PotionSeller;
import NPC.PotionShopEntrance;
import java.util.function.Supplier;
import main.gamepanel;

public class PotionHomeMap extends Map {
    private final Supplier<Map> returnMapSupplier;
    private final int returnX;
    private final int returnY;
    private final String exitDoorLabel;

    public PotionHomeMap(PlayState playstate, gamepanel gp) {
        this(playstate, gp, () -> new TrainingGroundMap(playstate, gp), 2048, 13880, "Exit to Cavern");
    }

    public PotionHomeMap(PlayState playstate, gamepanel gp, Supplier<Map> returnMapSupplier, int returnX, int returnY, String exitDoorLabel) {
        super(playstate, gp);
        this.returnMapSupplier = returnMapSupplier;
        this.returnX = returnX;
        this.returnY = returnY;
        this.exitDoorLabel = (exitDoorLabel != null && !exitDoorLabel.isEmpty()) ? exitDoorLabel : "Exit to Cavern";
        this.bgmPath = "/Music/town.mp3";
        this.name = "Apothecary's Cottage";
        this.mapWidth = 32;
        this.mapHeight = 20;
        this.spawnX = 544;
        this.spawnY = 768;

        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/PotionHome/PotionHome.tmx";
        this.groundTilesetPath = "/Map/PotionHome/TX Tileset Ground_Wood_Interior.png";
        this.foreTilesetPath = "/Map/PotionHome/fore_DarkForest.png";
        this.propsTilesetPath = "/Map/PotionHome/TX Village Props.png";
        this.props2TilesetPath = "/Map/PotionHome/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/PotionHome/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/PotionHome/TX Village Props_4.png";
        this.props5TilesetPath = "/Map/PotionHome/Cave_Background_Tileset.png";
        this.props6TilesetPath = "/Map/PotionHome/Interior_Props.png";

        this.background = new BufferedImage[4];
        this.parallaxFactors = new double[] { 0.05, 0.12, 0.25, 0.25 };
        this.parallaxAlphas = new float[] { 1.0f, 1.0f, 0.25f, 1.0f };

        this.voidSpores = false;
        this.embers = false;
        this.firefly = true;
        this.fireflytick = 20;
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
        LinearGradientPaint cozyPotionRoom = new LinearGradientPaint(
        0, 0, 0, lightMapH,
        new float[] { 0.0f, 1.0f },
        new Color[] { new Color(8, 16, 18, 150), new Color(4, 9, 12, 176) });
        gBase.setPaint(cozyPotionRoom);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void onEnterMap() {
        PotionShopEntrance exitDoor = new PotionShopEntrance(512, 774, playstate.player, gp, () -> {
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

        PotionSeller alchemist = new PotionSeller(0, 0, 1152, 832, playstate.player, gp);
        playstate.vfxlist.add(alchemist);
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        punchLightHole(g, (704 - gp.cameraX) / LIGHT_SCALE, (576 - gp.cameraY) / LIGHT_SCALE, 72);
        punchLightHole(g, (1408 - gp.cameraX) / LIGHT_SCALE, (576 - gp.cameraY) / LIGHT_SCALE, 72);
        punchLightHole(g, (411 - gp.cameraX) / LIGHT_SCALE, (558 - gp.cameraY) / LIGHT_SCALE, 64);
        punchLightHole(g, (1563 - gp.cameraX) / LIGHT_SCALE, (558 - gp.cameraY) / LIGHT_SCALE, 64);
        punchLightHole(g, (990 - gp.cameraX) / LIGHT_SCALE, (362 - gp.cameraY) / LIGHT_SCALE, 76);

        punchLightHole(g, (672 - gp.cameraX) / LIGHT_SCALE, (832 - gp.cameraY) / LIGHT_SCALE, 56);
        punchLightHole(g, (1056 - gp.cameraX) / LIGHT_SCALE, (832 - gp.cameraY) / LIGHT_SCALE, 68);
        punchLightHole(g, (1376 - gp.cameraX) / LIGHT_SCALE, (832 - gp.cameraY) / LIGHT_SCALE, 58);
        punchLightHole(g, (512 - gp.cameraX) / LIGHT_SCALE, (756 - gp.cameraY) / LIGHT_SCALE, 48);
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float pulse = 0.95f + 0.05f * (float) Math.sin(atmosphereTick * 1.9);
        Color warmGlow       = new Color(255, 210, 130);
        Color caveWindowGlow = new Color(145, 232, 192);
        Color brewEmerald    = new Color(85, 245, 175);
        Color potionRuby     = new Color(255, 105, 135);
        Color potionCyan     = new Color(100, 225, 255);

        addBrightGlowWorld(704, 576, 200, caveWindowGlow, 0.60f);
        addBrightGlowWorld(1408, 576, 200, caveWindowGlow, 0.60f);
        addBrightGlowWorld(411, 558, 185, warmGlow, 0.74f * pulse);
        addBrightGlowWorld(1563, 558, 185, warmGlow, 0.74f * pulse);
        addBrightGlowWorld(990, 362, 215, warmGlow, 0.76f * pulse);

        addBrightGlowWorld(640, 780, 155, potionCyan, 0.60f * pulse);
        addBrightGlowWorld(1024, 800, 195, brewEmerald, 0.85f * pulse);
        addBrightGlowWorld(1180, 720, 155, potionCyan, 0.68f * pulse);
        addBrightGlowWorld(1440, 780, 165, potionRuby, 0.62f * pulse);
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
            "/Map/PotionHome/DarkForest_Background.png",
            "/Map/PotionHome/DarkForest_Middleground.png",
            "/Map/PotionHome/DarkForest_Shadow.png",
            "/Map/PotionHome/DarkForest_Foreground.png"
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
