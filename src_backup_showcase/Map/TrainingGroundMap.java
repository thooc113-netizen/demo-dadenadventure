package Map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.Door;
import NPC.JewelerDoor;
import NPC.FoxTraveler;
import NPC.TutorialNpc;
import NPC.PotionShopEntrance;
import NPC.Obelisk;
import entities.GetImageClass;
import entities.VFXDraw;
import main.gamepanel;

public class TrainingGroundMap extends Map {
    GetImageClass img = new GetImageClass();
    public VFXDraw flame;

    private static boolean introSpoken = false;
    private static final int CAMPFIRE_X = 2280;
    private static final int CAMPFIRE_Y = 13888;

    private static final int[][] CAVE_LIGHT_POINTS = {
        { 2581, 13546 },
        { 2276, 13719 },
        { 1687, 13784 },
        { 1637, 13785 },
        { 1383, 13848 },
        { 2018, 13399 },
        { 1558, 13401 },
        { 1944, 12947 },
        { 2388, 12183 }
    };

    private static final int[][] CAVE_OPENING_LIGHTS = {
        { 3424, 12032, 62, 260 },
        { 3168, 12064, 44, 190 },
        { 3680, 12064, 44, 190 },

        { 1984, 12256, 46, 200 },
        { 1888, 12256, 32, 145 },
        { 2080, 12256, 32, 145 },

        { 5152, 12672, 42, 185 },
        { 5152, 12864, 42, 185 },

        { 4416, 13728, 42, 185 },
        { 4544, 13728, 42, 185 }
    };

    private static final int[][] CRYSTAL_CYAN_LIGHTS = {
        { 3488, 12192 },
        { 2336, 12448 },
        { 4256, 12512 },
        { 5344, 13408 },
        { 1504, 13920 }
    };

    private static final int[][] CRYSTAL_RED_LIGHTS = {};

    private static final int[][] GLOWING_MUSHROOMS = {
        { 2560, 12520 },
        { 2496, 13928 },
        { 4160, 13928 }
    };

    private static final int[][] CANDLE_LIGHTS = {
        { 3360, 12192 }
    };

    private static final int[][] STATUE_BURST_LIGHTS = {
        { 3627, 12260 },
        { 3740, 12340 },
        { 3789, 12385 },
        { 3538, 11872 },
        { 3636, 12028 },
        { 3775, 12216 },
        { 3783, 11967 },
        { 3086, 11943 },
        { 3109, 12072 },
        { 3128, 12191 },
        { 3100, 12294 },
        { 2960, 12133 }
    };

    private static final int BEAM_DAIS_Y = 12224;

    private static final Color POINT_LIGHT_TINT   = new Color(255, 224, 165);
    private static final Color OPENING_LIGHT_TINT = new Color(145, 232, 192);
    private static final Color SUNBEAM_TINT       = new Color(255, 240, 190);
    private static final Color STATUE_BURST_TINT  = new Color(255, 242, 188);
    private static final Color CRYSTAL_CYAN_TINT  = new Color(95, 225, 255);
    private static final Color CRYSTAL_RED_TINT   = new Color(255, 85, 115);
    private static final Color CANDLE_TINT        = new Color(255, 205, 125);

    public TrainingGroundMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.bgmPath = "/Music/time_flows_ever_onward.mp3";
        this.name = "Hodos Prota";
        this.mapWidth = 112;
        this.mapHeight = 228;
        this.spawnX = 3434;
        this.spawnY = 12168;

        this.beamOriginX = 2820;
        this.beamOriginY = 11785;
        this.beamCacheW = 1200;
        this.beamCacheH = 1480;
        bakeLightBeamCache();

        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/TrainingGround/TrainingGround.tmx";
        this.groundTilesetPath = "/Map/TrainingGround/TX Tileset Ground_DarkForest.png";
        this.foreTilesetPath = "/Map/TrainingGround/fore_DarkForest.png";
        this.propsTilesetPath = "/Map/TrainingGround/TX Village Props.png";
        this.props2TilesetPath = "/Map/TrainingGround/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/TrainingGround/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/TrainingGround/TX Village Props_4.png";
        this.props5TilesetPath = "/Map/TrainingGround/Cave_Background_Tileset.png";
        this.props6TilesetPath = "/Map/TrainingGround/Cave_Bg_Bushes_Props.png";

        this.background = new BufferedImage[12];
        this.parallaxScale = 1.45;
        this.parallaxFactors = new double[] { 0.01, 0.03, 0.06, 0.09, 0.12, 0.15, 0.18, 0.21, 0.24, 0.28, 0.32, 0.36 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 1.0f, 1.0f, 0.85f, 1.0f, 1.0f, 0.85f, 1.0f, 1.0f, 1.0f, 1.0f };

        this.firefly = false;
        this.voidSpores = true;
        this.rain = false;
        this.embers = true;
        this.emberTick = 6;
        this.fallingLeaves = false;
        this.leafTick = 18;
        this.fireflytick = 24;
        this.dropItemPool = new int[] {
            1, 2, 3, 4, 5, 6, 7, 8, 87, 88, 89,
            9, 10, 11, 12,
            41, 42, 47, 48,
            53, 54,
            59, 64, 69, 70, 74, 75
        };
        loadBackGround();
    }

    @Override
    public void initLights() {
        super.initLights();
        if (baseDarkness == null) return;

        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(AlphaComposite.Src);
        LinearGradientPaint softCaveVeil = new LinearGradientPaint(
        0, 0, 0, lightMapH,
        new float[] { 0.0f, 0.55f, 1.0f },
        new Color[] {
            new Color(10, 22, 26, 95),
            new Color(7, 16, 22, 118),
            new Color(4, 10, 16, 138)
        });
        gBase.setPaint(softCaveVeil);
        gBase.fillRect(0, 0, lightMapW, lightMapH);

        gBase.setComposite(AlphaComposite.SrcOver);
        float[] vigDist = { 0.0f, 0.72f, 1.0f };
        Color[] vigColors = {
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, 12),
            new Color(0, 0, 0, 58)
        };
        gBase.setPaint(new RadialGradientPaint(
        lightMapW / 2f, lightMapH / 2f, Math.max(lightMapW, lightMapH) * 0.65f, vigDist, vigColors));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void onEnterMap() {
        flame = new VFXDraw(0, 0, CAMPFIRE_X, 13952, img.loadCampfireFx(), playstate.player, gp);
        flame.loop = true;
        flame.anchorBottom = true;
        flame.ignoreEntityScale = true;
        flame.drawScale = 2.0;
        flame.speed = 4;
        playstate.vfxlist.add(flame);

        Door blacksmithDoor = new Door(0, 0, 3209, 13890, playstate.player, gp, Door.DoorType.BLACKSMITH, () -> {
            BlacksmithHomeMap target = new BlacksmithHomeMap(playstate, gp);
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        JewelerDoor jewelerDoor = new JewelerDoor(0, 0, 3637, 13891, playstate.player, gp, () -> {
            JewelerHomeMap target = new JewelerHomeMap(playstate, gp);
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(blacksmithDoor);
        playstate.vfxlist.add(jewelerDoor);
        Obelisk obelisk = new Obelisk(0, 0, 3750, 13680 + 145, playstate.player, gp, () -> new TheBotaneMap(playstate, gp));
        playstate.vfxlist.add(obelisk);
        PotionShopEntrance potionEntrance = new PotionShopEntrance(2048, 13890, playstate.player, gp, () -> {
            PotionHomeMap target = new PotionHomeMap(playstate, gp);
            playstate.changeMapWithTransition(target, target.spawnX, target.spawnY);
        });
        playstate.vfxlist.add(potionEntrance);
        PotionShopEntrance arenaEntrance = new PotionShopEntrance(1536, 12485, playstate.player, gp, () -> {
            TrainingArenaMap arena = new TrainingArenaMap(playstate, gp);
            playstate.changeMapWithTransition(arena, arena.spawnX, arena.spawnY);
        });
        arenaEntrance.name = "Sunlit Highland Arena";
        playstate.vfxlist.add(arenaEntrance);
        FoxTraveler foxNpc = new FoxTraveler(0, 0, 4384, 13952, playstate.player, gp);
        playstate.vfxlist.add(foxNpc);
        TutorialNpc tutorialNpc = new TutorialNpc(0, 0, 3905, 12481 , playstate.player, gp);
        playstate.vfxlist.add(tutorialNpc);

        occludeBeamWithGround();
        spawnMob();
    }

    public static boolean isIntroSpoken() {
        return introSpoken;
    }

    public static void setIntroSpoken(boolean spoken) {
        introSpoken = spoken;
    }

    public void triggerStatueIntro() {
        if (!introSpoken && playstate != null && playstate.dialogueManager != null) {
            if (playstate.player != null && (Math.abs(playstate.player.x - spawnX) > 600 || Math.abs(playstate.player.y - spawnY) > 600)) {
                introSpoken = true;
                return;
            }
            introSpoken = true;
            dialogue.DialogueNode intro = new dialogue.DialogueNode(
            "Tượng Nữ Thần",
            "Lạ thật... màn sương đã nuốt chửng biết bao kẻ đi trước, vậy mà mắt ngươi vẫn sáng. Xuống trại chuẩn bị đi, rồi chạm vào Obelisk để mở lối vào vùng đất đầu tiên.",
            null
            ).withVoice(entities.SoundURL.VOICE_STATUE_SPAWN);
            playstate.dialogueManager.startDialogue(intro);
        }
    }

    @Override
    protected void updateEmbers() {
        spawnCampfireEmbers(CAMPFIRE_X, 13952 - 22);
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
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        punchLightHole(g, (CAMPFIRE_X - gp.cameraX) / LIGHT_SCALE, (13952 - 24 - gp.cameraY) / LIGHT_SCALE, 88);

        for (int[] pt : CAVE_LIGHT_POINTS) {
            punchLightHole(g, (pt[0] - gp.cameraX) / LIGHT_SCALE, (pt[1] - gp.cameraY) / LIGHT_SCALE, 18);
        }

        for (int[] op : CAVE_OPENING_LIGHTS) {
            punchLightHole(g, (op[0] - gp.cameraX) / LIGHT_SCALE, (op[1] - gp.cameraY) / LIGHT_SCALE, op[2]);
        }

        for (int[] ms : GLOWING_MUSHROOMS) {
            punchLightHole(g, (ms[0] - gp.cameraX) / LIGHT_SCALE, (ms[1] - gp.cameraY) / LIGHT_SCALE, 46);
        }
        for (int[] cr : CRYSTAL_CYAN_LIGHTS) {
            punchLightHole(g, (cr[0] - gp.cameraX) / LIGHT_SCALE, (cr[1] - gp.cameraY) / LIGHT_SCALE, 44);
        }
        for (int[] cr : CRYSTAL_RED_LIGHTS) {
            punchLightHole(g, (cr[0] - gp.cameraX) / LIGHT_SCALE, (cr[1] - gp.cameraY) / LIGHT_SCALE, 44);
        }
        for (int[] cd : CANDLE_LIGHTS) {
            punchLightHole(g, (cd[0] - gp.cameraX) / LIGHT_SCALE, (cd[1] - gp.cameraY) / LIGHT_SCALE, 42);
        }

        punchLightHole(g, (3340 - gp.cameraX) / LIGHT_SCALE, (BEAM_DAIS_Y - gp.cameraY) / LIGHT_SCALE, 34);
        punchLightHole(g, (3424 - gp.cameraX) / LIGHT_SCALE, (BEAM_DAIS_Y - gp.cameraY) / LIGHT_SCALE, 38);
        punchLightHole(g, (3510 - gp.cameraX) / LIGHT_SCALE, (BEAM_DAIS_Y - gp.cameraY) / LIGHT_SCALE, 34);

        punchLightHole(g, (3424 - gp.cameraX) / LIGHT_SCALE, (12100 - gp.cameraY) / LIGHT_SCALE, 88);
        for (int[] sp : STATUE_BURST_LIGHTS) {
            punchLightHole(g, (sp[0] - gp.cameraX) / LIGHT_SCALE, (sp[1] - gp.cameraY) / LIGHT_SCALE, 68);
        }
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float flicker = 0.95f + 0.05f * (float) Math.sin(atmosphereTick * 4.0);
        float openingPulse = 0.93f + 0.07f * (float) Math.sin(atmosphereTick * 1.3);
        float crystalPulse = 0.95f + 0.05f * (float) Math.sin(atmosphereTick * 1.8);

        addGlowWorld(CAMPFIRE_X, 13952 - 24, 260, Color.ORANGE, 0.78f * flicker);

        for (int[] pt : CAVE_LIGHT_POINTS) {
            addGlowWorld(pt[0], pt[1], 76, POINT_LIGHT_TINT, 0.28f);
        }

        for (int[] op : CAVE_OPENING_LIGHTS) {
            addGlowWorld(op[0], op[1], op[3], OPENING_LIGHT_TINT, 0.30f * openingPulse);
        }

        for (int[] ms : GLOWING_MUSHROOMS) {
            addBrightGlowWorld(ms[0], ms[1], 155, CRYSTAL_CYAN_TINT, 0.82f * crystalPulse);
        }
        for (int[] cr : CRYSTAL_CYAN_LIGHTS) {
            addBrightGlowWorld(cr[0], cr[1], 155, CRYSTAL_CYAN_TINT, 0.85f * crystalPulse);
        }
        for (int[] cr : CRYSTAL_RED_LIGHTS) {
            addBrightGlowWorld(cr[0], cr[1], 155, CRYSTAL_RED_TINT, 0.85f * crystalPulse);
        }
        for (int[] cd : CANDLE_LIGHTS) {
            addBrightGlowWorld(cd[0], cd[1], 145, CANDLE_TINT, 0.78f * flicker);
        }

        addGlowWorld(3350, BEAM_DAIS_Y - 4, 120, SUNBEAM_TINT, 0.38f);
        addGlowWorld(3424, BEAM_DAIS_Y - 4, 140, SUNBEAM_TINT, 0.42f);
        addGlowWorld(3500, BEAM_DAIS_Y - 4, 120, SUNBEAM_TINT, 0.38f);

        float sunPulse = 0.92f + 0.08f * (float) Math.sin(atmosphereTick * 1.6);
        addGlowWorld(3424, 12080, 340, STATUE_BURST_TINT, 0.48f * sunPulse);
        addGlowWorld(3424, 12125, 110, STATUE_BURST_TINT, 0.42f * sunPulse);
        addGlowWorld(3264, 12110, 180, Color.ORANGE, 0.65f * flicker);
        for (int[] sp : STATUE_BURST_LIGHTS) {
            addGlowWorld(sp[0], sp[1], 240, STATUE_BURST_TINT, 0.36f * sunPulse);
        }
    }

    @Override
    public void drawFantasyAtmosphere(Graphics2D gScreen) {
        super.drawFantasyAtmosphere(gScreen);
    }

    @Override
    protected void bakeLightBeamCache() {
        int w = (beamCacheW > 0) ? beamCacheW : 1200;
        int h = (beamCacheH > 0) ? beamCacheH : 1480;
        beamCache = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D gBeam = beamCache.createGraphics();
        gBeam.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float[] widthFactors = { 1.30f, 1.00f, 0.66f, 0.34f };
        int[] layerAlphas = { 18, 28, 36, 28 };
        int topCenterX = w / 2;
        int bottomCenterX = w / 2;

        for (int layer = 0; layer < widthFactors.length; layer++) {
            float wf = widthFactors[layer];
            int halfTop = (int) (200 * wf);
            int halfBot = (int) (450 * wf);

            int[] xPoints = {
                topCenterX - halfTop,
                topCenterX + halfTop,
                bottomCenterX + halfBot,
                bottomCenterX - halfBot
            };
            int[] yPoints = { 0, 0, h - 10, h - 10 };

            float[] fractions = { 0.0f, 0.14f, 0.80f, 1.0f };
            Color[] colors = {
                new Color(255, 245, 200, 0),
                new Color(255, 245, 200, layerAlphas[layer]),
                new Color(255, 235, 185, (int) (layerAlphas[layer] * 0.78)),
                new Color(255, 230, 175, 0)
            };
            gBeam.setPaint(new java.awt.LinearGradientPaint(
            topCenterX, 0, bottomCenterX, h - 10, fractions, colors));
            gBeam.fillPolygon(xPoints, yPoints, 4);
        }
        gBeam.dispose();
    }

    private boolean isGroundPixelOpaque(tiles.TileManager tm, int wx, int wy) {
        if (wx < 0 || wy < 0) return false;
        int ts = tm.tilesize;
        int col = wx / ts;
        int row = wy / ts;
        if (col < 0 || col >= tm.maxWorldCol || row < 0 || row >= tm.maxWorldRow) return false;
        int gid = tm.mapLayers[2][row][col];
        if (gid <= 0 || gid >= tm.tile.length || tm.tile[gid] == null) return false;

        BufferedImage img = tm.tile[gid].tileimage;
        if (img != null) {
            int localX = wx - col * ts;
            int localY = wy - row * ts;
            int imgX = Math.max(0, Math.min(img.getWidth() - 1, (localX * img.getWidth()) / ts));
            int imgY = Math.max(0, Math.min(img.getHeight() - 1, (localY * img.getHeight()) / ts));
            int alpha = (img.getRGB(imgX, imgY) >>> 24) & 0xFF;
            return alpha > 80;
        }
        return tm.tile[gid].collision;
    }

    @Override
    public void occludeBeamWithGround() {
        if (beamCache == null || playstate == null || playstate.tmg == null) return;
        tiles.TileManager tm = playstate.tmg;
        if (tm.mapLayers == null || tm.tile == null) return;
        int w = beamCache.getWidth();
        int h = beamCache.getHeight();
        int topCenterX = w / 2;

        double hVirt = (h - 10) * (200.0 / (450.0 - 200.0));
        int[] pixels = ((java.awt.image.DataBufferInt) beamCache.getRaster().getDataBuffer()).getData();

        for (int py = 0; py < h; py++) {
            double dy = py + hVirt;
            int rowOffset = py * w;
            for (int px = 0; px < w; px++) {
                int argb = pixels[rowOffset + px];
                if ((argb >>> 24) == 0) continue;

                double dx = px - topCenterX;
                boolean blocked = false;

                for (int sy = 0; sy <= py; sy += 4) {
                    int sx = (int) Math.round(topCenterX + dx * ((sy + hVirt) / dy));
                    if (isGroundPixelOpaque(tm, beamOriginX + sx, beamOriginY + sy)) {
                        blocked = true;
                        break;
                    }
                }
                if (!blocked && isGroundPixelOpaque(tm, beamOriginX + px, beamOriginY + py)) {
                    blocked = true;
                }
                if (blocked) {
                    pixels[rowOffset + px] = 0x00000000;
                }
            }
        }
    }

    @Override
    public void loadBackGround() {
        String[] paths = {
            "/Map/TheBotane/ForestBG/Layer_0011_0.png",
            "/Map/TheBotane/ForestBG/Layer_0010_1.png",
            "/Map/TheBotane/ForestBG/Layer_0009_2.png",
            "/Map/TheBotane/ForestBG/Layer_0008_3.png",
            "/Map/TheBotane/ForestBG/Layer_0007_Lights.png",
            "/Map/TheBotane/ForestBG/Layer_0006_4.png",
            "/Map/TheBotane/ForestBG/Layer_0005_5.png",
            "/Map/TheBotane/ForestBG/Layer_0004_Lights.png",
            "/Map/TheBotane/ForestBG/Layer_0003_6.png",
            "/Map/TheBotane/ForestBG/Layer_0002_7.png",
            "/Map/TheBotane/ForestBG/Layer_0001_8.png",
            "/Map/TheBotane/ForestBG/Layer_0000_9.png"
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
    }

    @Override
    public void update() {
        super.update();
    }
}
