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
import NPC.Obelisk;
import entities.GetImageClass;
import entities.VFXDraw;
import main.gamepanel;

public class TrainingGroundMap extends Map {
    GetImageClass img = new GetImageClass();
    public VFXDraw flame;

    private static boolean introSpoken = false;
    private static final int CAMPFIRE_X = 2736;
    private static final int CAMPFIRE_Y = 13888;

    // 9 tọa độ chấm nguồn sáng nhẹ trong hang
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

    // Toàn bộ 5 ô cửa vách hang bị hở: { worldX, worldY, punchRadius, glowWorldRadius }
    // Phủ đa điểm theo chiều rộng/cao của từng vòm hở để đục lỗ sáng & cộng sáng đều khắp khoảng hở
    private static final int[][] CAVE_OPENING_LIGHTS = {
        // 1. Giếng trời trung tâm (bục tượng nữ thần: rows 184..191, cols 47..59)
        { 3424, 12032, 62, 260 },
        { 3168, 12064, 44, 190 },
        { 3680, 12064, 44, 190 },

        // 2. Ô cửa hang phía tây trên (rows 189..193, cols 28..33)
        { 1984, 12256, 46, 200 },
        { 1888, 12256, 32, 145 },
        { 2080, 12256, 32, 145 },


        // 4. Khe cửa hang dọc phía đông (rows 196..202, cols 78..82)
        { 5152, 12672, 42, 185 },
        { 5152, 12864, 42, 185 },

        // 5. Ô cửa hang phía đông tầng dưới (rows 212..216, cols 67..72)
        { 4416, 13728, 42, 185 },
        { 4544, 13728, 42, 185 }
    };

    // Các cụm tinh thể lam phát sáng mới trên map (Props_Mid_2)
    private static final int[][] CRYSTAL_CYAN_LIGHTS = {
        { 3488, 12192 }, // Bục tượng nữ thần (phải)
        { 2336, 12448 }, // Bậc đá tây trên
        { 4256, 12512 }, // Thềm cây hang đông trên
        { 5344, 13408 }, // Bậc thang leo đông
        { 1504, 13920 }  // Góc tây tầng dưới
    };

    // Tinh thể đỏ phát sáng tầng dưới
    private static final int[][] CRYSTAL_RED_LIGHTS = {};

    // 3 cụm nấm lam phát sáng trên map (Fore_Plants GID 1521/1522)
    private static final int[][] GLOWING_MUSHROOMS = {
        { 2560, 12520 },
        { 2496, 13928 },
        { 4160, 13928 }
    };

    // Cụm nến hang động (bục tượng & sảnh dưới)
    private static final int[][] CANDLE_LIGHTS = {
        { 3360, 12192 }  // Cạnh tượng nữ thần
    };

    // 12 tọa độ bùng sáng không gian quanh bục tượng nữ thần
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

    private static final int BEAM_DAIS_Y = 12224; // Row 191 * 64 (mat tren buc tuong)

    private static final Color POINT_LIGHT_TINT   = new Color(255, 224, 165);
    private static final Color OPENING_LIGHT_TINT = new Color(145, 232, 192);
    private static final Color SUNBEAM_TINT       = new Color(255, 240, 190);
    private static final Color STATUE_BURST_TINT  = new Color(255, 242, 188);
    private static final Color CRYSTAL_CYAN_TINT  = new Color(95, 225, 255);
    private static final Color CRYSTAL_RED_TINT   = new Color(255, 85, 115);
    private static final Color CANDLE_TINT        = new Color(255, 205, 125);

    public TrainingGroundMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.bgmPath = "/Music/time_flows_ever_onward.mp3"; // [MỚI] Nhạc nền cố định của TrainingGroundMap
        this.name = "Hodos Prota";
        this.mapWidth = 112;
        this.mapHeight = 228;
        this.spawnX = 3434;
        this.spawnY = 12168;

        // Đặt cột sáng đi qua giếng trời trung tâm và chiếu thẳng xuống bục tượng nữ thần (x ~ 3392, y = 12288)
        // Dùng chung cơ chế bakeLightBeamCache() + occludeBeamWithGround() ray-marching của Map.java
        this.beamOriginX = 2820;
        this.beamOriginY = 11785;
        this.beamCacheW = 1200;
        this.beamCacheH = 1480;
        bakeLightBeamCache();

        // Bật lớp bóng tối hang động nhẹ (đóng gói riêng trong TrainingGroundMap)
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

        // 4 lớp Parallax BG: Background -> Shadow -> Middleground -> Foreground
        this.background = new BufferedImage[4];
        this.parallaxFactors = new double[] { 0.05, 0.12, 0.25, 0.25 };
        this.parallaxAlphas = new float[] { 1.0f, 1.0f, 0.25f, 1.0f };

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

        // Lớp bóng tối hang động dịu nhẹ (không tối gắt)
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
        flame = new VFXDraw(0, 0, CAMPFIRE_X, CAMPFIRE_Y, img.loadFlameFx(), playstate.player, gp);
        flame.loop = true;
        flame.vfxscale = 0.5;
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
        FoxTraveler foxNpc = new FoxTraveler(0, 0, 4384, 13952, playstate.player, gp);
        playstate.vfxlist.add(foxNpc);

        // Ray-march cắt tia sáng ngay khi chạm Ground (không xuyên xuống dưới bục tượng)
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
            introSpoken = true;
            dialogue.DialogueNode intro = new dialogue.DialogueNode(
                "Tượng Nữ Thần",
                "Hãy tỉnh giấc từ tro tàn, kẻ lữ hành. Dù mặt trời đã lãng quên thung lũng này, sắt thép và ánh lửa vẫn đáp lời kẻ dũng cảm. Bước xuống đi—hãy để lưỡi kiếm viết tiếp những điều ngôn từ bất lực.",
                null
            ).withVoice(entities.SoundURL.VOICE_STATUE_SPAWN);
            playstate.dialogueManager.startDialogue(intro);
        }
    }

    @Override
    protected void updateEmbers() {
        spawnCampfireEmbers(CAMPFIRE_X + 16, CAMPFIRE_Y + 8);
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
        // 1. Lửa trại
        punchLightHole(g, (CAMPFIRE_X + 20 - gp.cameraX) / LIGHT_SCALE, (CAMPFIRE_Y - gp.cameraY) / LIGHT_SCALE, 88);

        // 2. Chấm đục sáng NHẸ tại 9 tọa độ hang động (bán kính nhỏ gọn, tự nhiên)
        for (int[] pt : CAVE_LIGHT_POINTS) {
            punchLightHole(g, (pt[0] - gp.cameraX) / LIGHT_SCALE, (pt[1] - gp.cameraY) / LIGHT_SCALE, 18);
        }

        // 3. Đục lỗ sáng toàn bộ 5 ô cửa vách hang bị hở (phủ đa điểm cho các vòm rộng/cao)
        for (int[] op : CAVE_OPENING_LIGHTS) {
            punchLightHole(g, (op[0] - gp.cameraX) / LIGHT_SCALE, (op[1] - gp.cameraY) / LIGHT_SCALE, op[2]);
        }

        // 4. Đục sáng nhẹ tại các cụm tinh thể lam/đỏ & nến hang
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

        // 5. Đục sáng dọc dải nền đất bục tượng nơi cột sáng chạm vào
        punchLightHole(g, (3340 - gp.cameraX) / LIGHT_SCALE, (BEAM_DAIS_Y - gp.cameraY) / LIGHT_SCALE, 34);
        punchLightHole(g, (3424 - gp.cameraX) / LIGHT_SCALE, (BEAM_DAIS_Y - gp.cameraY) / LIGHT_SCALE, 38);
        punchLightHole(g, (3510 - gp.cameraX) / LIGHT_SCALE, (BEAM_DAIS_Y - gp.cameraY) / LIGHT_SCALE, 34);

        // 6. Mở rộng vùng tẩy tối quanh vòm thánh đường tượng nữ thần (bán kính lớn 88..115)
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

        // 1. Lửa trại phát quang cam ấm (Additive Glow)
        addGlowWorld(CAMPFIRE_X + 20, CAMPFIRE_Y + 6, 260, Color.ORANGE, 0.72f * flicker);

        // 2. 9 tọa độ chấm nguồn sáng nhẹ trong hang (trong trẻo, không đục phấn)
        for (int[] pt : CAVE_LIGHT_POINTS) {
            addGlowWorld(pt[0], pt[1], 76, POINT_LIGHT_TINT, 0.28f);
        }

        // 3. Ánh sáng xanh ngọc dịu (Additive Light) cho toàn bộ 5 ô cửa vách hang bị hở
        for (int[] op : CAVE_OPENING_LIGHTS) {
            addGlowWorld(op[0], op[1], op[3], OPENING_LIGHT_TINT, 0.30f * openingPulse);
        }

        // 4. Phát quang tinh thể lam/đỏ & cụm nến hang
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

        // 5. Ánh nắng cộng sáng tại mặt nền bục tượng nơi cột sáng chạm vào
        addGlowWorld(3350, BEAM_DAIS_Y - 4, 120, SUNBEAM_TINT, 0.38f);
        addGlowWorld(3424, BEAM_DAIS_Y - 4, 140, SUNBEAM_TINT, 0.42f);
        addGlowWorld(3500, BEAM_DAIS_Y - 4, 120, SUNBEAM_TINT, 0.38f);

        // 6. Bùng sáng Holy Environment lan rộng toàn bộ không gian quanh cột nắng & tượng nữ thần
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
        // Cột nắng ray-tracing occludeBeamWithGround() + hạt bụi tiên của Map.java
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
                // Quét từng bước 4px (= 1 pixel gốc của tile) theo màu/alpha thực tế của tileimage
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
            "/Map/TrainingGround/DarkForest_Background.png",
            "/Map/TrainingGround/DarkForest_Middleground.png",
            "/Map/TrainingGround/DarkForest_Shadow.png",
            "/Map/TrainingGround/DarkForest_Foreground.png"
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
