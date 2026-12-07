package Map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.BlackSmith;
import NPC.Door;
import java.util.function.Supplier;
import main.gamepanel;

public class BlacksmithHomeMap extends Map {
    private static final int FORGE_X = 961;
    private static final int FORGE_Y = 757;

    private final Supplier<Map> returnMapSupplier;
    private final int returnX;
    private final int returnY;
    private final String exitDoorLabel;

    public BlacksmithHomeMap(PlayState playstate, gamepanel gp) {
        this(playstate, gp, () -> new TrainingGroundMap(playstate, gp), 3209, 13880, "Exit to Cavern");
    }

    public BlacksmithHomeMap(PlayState playstate, gamepanel gp, Supplier<Map> returnMapSupplier, int returnX, int returnY, String exitDoorLabel) {
        super(playstate, gp);
        this.returnMapSupplier = returnMapSupplier;
        this.returnX = returnX;
        this.returnY = returnY;
        this.exitDoorLabel = (exitDoorLabel != null && !exitDoorLabel.isEmpty()) ? exitDoorLabel : "Exit to Cavern";
        this.bgmPath = "/Music/town.mp3";
        this.name = "Orik's Forge";
        this.mapWidth = 32;
        this.mapHeight = 20;

        this.spawnX = 544;
        this.spawnY = 768;

        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/BlacksmithHome/BlacksmithHome.tmx";
        this.groundTilesetPath = "/Map/BlacksmithHome/TX Tileset Ground_Interior.png";
        this.foreTilesetPath = "/Map/BlacksmithHome/fore_DarkForest.png";
        this.propsTilesetPath = "/Map/BlacksmithHome/TX Village Props.png";
        this.props2TilesetPath = "/Map/BlacksmithHome/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/BlacksmithHome/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/BlacksmithHome/TX Village Props_4.png";
        this.props5TilesetPath = "/Map/BlacksmithHome/Cave_Background_Tileset.png";
        this.props6TilesetPath = "/Map/BlacksmithHome/Interior_Props.png";

        this.background = new BufferedImage[4];
        this.parallaxFactors = new double[] { 0.05, 0.12, 0.25, 0.25 };
        this.parallaxAlphas = new float[] { 1.0f, 1.0f, 0.25f, 1.0f };

        this.embers = true;
        this.emberTick = 4;
        this.voidSpores = false;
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
        LinearGradientPaint warmCave = new LinearGradientPaint(
        0, 0, 0, lightMapH,
        new float[] { 0.0f, 1.0f },
        new Color[] { new Color(6, 14, 18, 152), new Color(3, 8, 14, 178) });
        gBase.setPaint(warmCave);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void onEnterMap() {
        BlackSmith blacksmith = new BlackSmith(0, 0, 1216, 832, playstate.player, gp);
        playstate.vfxlist.add(blacksmith);

        Door exitDoor = new Door(0, 0, 512, 774, playstate.player, gp, Door.DoorType.BLACKSMITH, () -> {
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
    protected void updateEmbers() {
        spawnCampfireEmbers(FORGE_X, FORGE_Y);
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        punchLightHole(g, (FORGE_X - gp.cameraX) / LIGHT_SCALE, (FORGE_Y - gp.cameraY) / LIGHT_SCALE, 118);
        punchLightHole(g, (410 - gp.cameraX) / LIGHT_SCALE, (602 - gp.cameraY) / LIGHT_SCALE, 64);
        punchLightHole(g, (1562 - gp.cameraX) / LIGHT_SCALE, (602 - gp.cameraY) / LIGHT_SCALE, 64);
        punchLightHole(g, (990 - gp.cameraX) / LIGHT_SCALE, (362 - gp.cameraY) / LIGHT_SCALE, 76);
        punchLightHole(g, (1216 - gp.cameraX) / LIGHT_SCALE, (776 - gp.cameraY) / LIGHT_SCALE, 56);
        punchLightHole(g, (512 - gp.cameraX) / LIGHT_SCALE, (756 - gp.cameraY) / LIGHT_SCALE, 48);
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float flicker = 0.95f + 0.05f * (float) Math.sin(atmosphereTick * 4.2);
        addBrightGlowWorld(FORGE_X, FORGE_Y, 290, new Color(255, 130, 35), 0.92f * flicker);
        addBrightGlowWorld(FORGE_X, FORGE_Y - 10, 165, new Color(255, 215, 95), 0.72f * flicker);
        addBrightGlowWorld(410, 602, 185, new Color(255, 155, 45), 0.78f * flicker);
        addBrightGlowWorld(1562, 602, 185, new Color(255, 155, 45), 0.78f * flicker);
        addBrightGlowWorld(990, 362, 215, new Color(255, 210, 120), 0.76f * flicker);
        addBrightGlowWorld(1216, 780, 165, new Color(255, 190, 105), 0.28f * flicker);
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
            "/Map/BlacksmithHome/DarkForest_Background.png",
            "/Map/BlacksmithHome/DarkForest_Middleground.png",
            "/Map/BlacksmithHome/DarkForest_Shadow.png",
            "/Map/BlacksmithHome/DarkForest_Foreground.png"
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
