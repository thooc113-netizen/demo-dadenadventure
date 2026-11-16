package Map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;

import GameStates.PlayState;
import entities.Particle;
import entities.Particle.ThermalType;
import entities.Particle.particletype;
import entities.Projectile;
import entities.VFXDraw;
import main.gamepanel;

public class Map {
    BufferedImage[] background;
    public String layer1mapcsv;
    public String layer2mapcsv;
    public String layer0mapcsv;
    public String layer3mapcsv;

    public String layer1maptileset;
    public String layer2maptileset;
    public String layer0maptileset;
    public String layer3maptileset;
    public boolean firefly;
    public int currentfireflytick;
    public int fireflytick;
    public int[] dropItemPool = new int[0];
    public double dropQualityBonus = 1.0;
    protected PlayState playstate;
    protected gamepanel gp;
    double atmosphereTick;
    double[] parallaxFactors = { 0.0, 0.02, 0.05, 0.10, 0.18, 0.30 };
    public static final int LIGHT_SCALE = 4;
    protected final int lightMapW;
    protected final int lightMapH;

    BufferedImage Darkness;
    BufferedImage baseDarkness;
    BufferedImage lightMask;
    HashMap<Integer, BufferedImage> lightTintCache = new HashMap<>();

    private static final Color AMBIENT_DARK = new Color(5, 8, 22, 220);
    private static final Color MOON_COLOR = new Color(100, 100, 250);
    private static final Color PLAYER_LIGHT_COLOR = new Color(255, 50, 50);
    private static final Color BEAM_GROUND_TINT = new Color(185, 165, 255);
    private static final Color COIN_LIGHT_COLOR = new Color(255, 210, 80);
    private static final Color GEM_LIGHT_COLOR = new Color(100, 220, 255);
    int coinRadius = Math.max(2, 42 / LIGHT_SCALE);
    int gemRadius = Math.max(2, 52 / LIGHT_SCALE);

    // --- TỐI ƯU LIGHT BEAM: PRE-RENDER CACHE & BẢNG MÀU TĨNH (ZERO ALLOCATION) ---
    private static final int BEAM_ORIGIN_X = 160;
    private static final int BEAM_ORIGIN_Y = 500;
    private static final int BEAM_CACHE_W = 650;
    private static final int BEAM_CACHE_H = 850;
    private BufferedImage beamCache;

    private static final Color[] DUST_GLOW_LUT = new Color[200];
    private static final Color[] DUST_CORE_LUT = new Color[200];
    static {
        for (int a = 0; a < 200; a++) {
            DUST_GLOW_LUT[a] = new Color(225, 200, 255, a / 3);
            DUST_CORE_LUT[a] = new Color(255, 250, 255, a);
        }
    }

    private final double[][] dustMotes = new double[35][5];
    private boolean dustInitialized = false;

    private void initDustMotes() {
        for (int i = 0; i < dustMotes.length; i++) {
            dustMotes[i][0] = Math.random();
            dustMotes[i][1] = Math.random();
            dustMotes[i][2] = 0.0004 + Math.random() * 0.0008;
            dustMotes[i][3] = Math.random() * Math.PI * 2;
            dustMotes[i][4] = 1;
        }
        dustInitialized = true;
    }

    public Map(PlayState playstate, gamepanel gp) {
        this.playstate = playstate;
        this.gp = gp;
        lightMapW = gp.width / LIGHT_SCALE;
        lightMapH = gp.height / LIGHT_SCALE;
        Darkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
        baseDarkness = new BufferedImage(lightMapW, lightMapH, BufferedImage.TYPE_INT_ARGB);
        initLights();
    }

    public void loadBackGround() {
    }

    public void initLights() {
        int baseRadius = 64;
        int size = baseRadius * 2;
        lightMask = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = lightMask.createGraphics();
        float[] dist = { 0.0f, 0.25f, 0.5f, 0.75f, 1.0f };
        Color[] colors = {
                new Color(0, 0, 0, 160),
                new Color(0, 0, 0, 100),
                new Color(0, 0, 0, 70),
                new Color(0, 0, 0, 40),
                new Color(0, 0, 0, 0)
        };
        g2.setPaint(new java.awt.RadialGradientPaint(baseRadius, baseRadius, baseRadius, dist, colors));
        g2.fillOval(0, 0, size, size);
        g2.dispose();

        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(AlphaComposite.Src);
        java.awt.LinearGradientPaint nightGradient = new java.awt.LinearGradientPaint(
                0, 0, 0, lightMapH,
                new float[] { 0.0f, 0.55f, 1.0f },
                new Color[] {
                        new Color(24, 14, 42, 175),
                        new Color(10, 12, 28, 210),
                        new Color(3, 5, 15, 240)
                });
        gBase.setPaint(nightGradient);
        gBase.fillRect(0, 0, lightMapW, lightMapH);

        int moonX = (gp.width / 3 + 50) / LIGHT_SCALE;
        int moonY = 130 / LIGHT_SCALE;
        int moonRadius = 900 / LIGHT_SCALE;

        gBase.setComposite(AlphaComposite.DstOut);
        punchLightHole(gBase, moonX, moonY, moonRadius);

        gBase.setComposite(AlphaComposite.SrcOver);
        drawColorTint(gBase, moonX, moonY, moonRadius, MOON_COLOR);
        float[] vigDist = { 0.0f, 0.7f, 1.0f };
        Color[] vigColors = {
                new Color(0, 0, 0, 0),
                new Color(0, 0, 0, 25),
                new Color(0, 0, 0, 130)
        };
        gBase.setPaint(new java.awt.RadialGradientPaint(
                lightMapW / 2f, lightMapH / 2f, Math.max(lightMapW, lightMapH) * 0.65f, vigDist, vigColors));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();

        // Bake sẵn Light Beam 1 lần duy nhất khi nạp Map
        bakeLightBeamCache();
    }

    private void bakeLightBeamCache() {
        beamCache = new BufferedImage(BEAM_CACHE_W, BEAM_CACHE_H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gBeam = beamCache.createGraphics();
        gBeam.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int topX = 209;
        int beamW = 150;
        float[] widthFactors = { 1.30f, 1.00f, 0.68f, 0.35f };
        int[] layerAlphas = { 12, 18, 24, 20 };

        for (int layer = 0; layer < widthFactors.length; layer++) {
            float wf = widthFactors[layer];
            int topCenter = topX + beamW / 2;
            int halfTop = (int) ((beamW / 2.0f) * wf);

            int leftShift = (int) ((1.0f - wf) * 95);
            int rightShift = (int) ((1.0f - wf) * 135);

            int[] xPoints = {
                    topCenter + halfTop - BEAM_ORIGIN_X,
                    topCenter - halfTop - BEAM_ORIGIN_X,
                    368 + leftShift - BEAM_ORIGIN_X,
                    376 + leftShift - BEAM_ORIGIN_X,
                    379 + leftShift - BEAM_ORIGIN_X,
                    391 + leftShift - BEAM_ORIGIN_X,
                    403 + leftShift - BEAM_ORIGIN_X,
                    415 + leftShift - BEAM_ORIGIN_X,
                    420 + leftShift - BEAM_ORIGIN_X,
                    426 + leftShift - BEAM_ORIGIN_X,
                    428 + leftShift - BEAM_ORIGIN_X,
                    432 + leftShift - BEAM_ORIGIN_X,
                    500 + leftShift - BEAM_ORIGIN_X,
                    749 - rightShift - BEAM_ORIGIN_X
            };

            int[] yPoints = {
                    500 - BEAM_ORIGIN_Y,
                    500 - BEAM_ORIGIN_Y,
                    1057 - BEAM_ORIGIN_Y,
                    1060 - BEAM_ORIGIN_Y,
                    1064 - BEAM_ORIGIN_Y,
                    1076 - BEAM_ORIGIN_Y,
                    1085 - BEAM_ORIGIN_Y,
                    1089 - BEAM_ORIGIN_Y,
                    1092 - BEAM_ORIGIN_Y,
                    1111 - BEAM_ORIGIN_Y,
                    1120 - BEAM_ORIGIN_Y,
                    1126 - BEAM_ORIGIN_Y,
                    1344 - BEAM_ORIGIN_Y,
                    1343 - BEAM_ORIGIN_Y
            };

            float startX = topCenter - BEAM_ORIGIN_X;
            float startY = 580 - BEAM_ORIGIN_Y;
            float endX = 600 - BEAM_ORIGIN_X;
            float endY = 1344 - BEAM_ORIGIN_Y;
            int a = layerAlphas[layer];

            gBeam.setPaint(new java.awt.LinearGradientPaint(
                    startX, startY, endX, endY,
                    new float[] { 0.0f, 0.45f, 0.85f, 1.0f },
                    new Color[] {
                            new Color(245, 210, 255, a),
                            new Color(195, 185, 255, (int) (a * 0.8)),
                            new Color(145, 195, 255, (int) (a * 0.35)),
                            new Color(130, 170, 255, 0)
                    }));
            gBeam.fillPolygon(xPoints, yPoints, 14);
        }
        gBeam.dispose();
    }

    public BufferedImage getLightTint(int r, int g, int b) {
        int rgbKey = ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
        if (lightTintCache.containsKey(rgbKey)) {
            return lightTintCache.get(rgbKey);
        }

        int baseRadius = 64;
        int size = baseRadius * 2;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        int coreR = Math.min(255, r + 90);
        int coreG = Math.min(255, g + 90);
        int coreB = Math.min(255, b + 90);

        float[] dist = { 0.0f, 0.18f, 0.45f, 0.75f, 1.0f };
        Color[] colors = {
                new Color(coreR, coreG, coreB, 115),
                new Color(r, g, b, 75),
                new Color(r, g, b, 35),
                new Color(r, g, b, 10),
                new Color(r, g, b, 0)
        };
        g2.setPaint(new java.awt.RadialGradientPaint(baseRadius, baseRadius, baseRadius, dist, colors));
        g2.fillOval(0, 0, size, size);
        g2.dispose();

        lightTintCache.put(rgbKey, img);
        return img;
    }

    public BufferedImage getLightTint(Color c) {
        return getLightTint(c.getRed(), c.getGreen(), c.getBlue());
    }

    public void punchLightHole(Graphics2D g2, int x, int y, int radius) {
        g2.drawImage(lightMask, x - radius, y - radius, radius * 2, radius * 2, null);
    }

    public void drawColorTint(Graphics2D g2, int x, int y, int radius, Color color) {
        BufferedImage tintImg = getLightTint(color);
        g2.drawImage(tintImg, x - radius, y - radius, radius * 2, radius * 2, null);
    }

    public void drawDynamicLight(Graphics g) {
        Graphics2D g2 = Darkness.createGraphics();

        g2.setComposite(AlphaComposite.Src);
        g2.drawImage(baseDarkness, 0, 0, null);

        entities.Soul soul = playstate.player.soul;
        int lightCenterX = ((soul != null ? (int) soul.x : playstate.player.centerX) - gp.cameraX) / LIGHT_SCALE;
        int lightCenterY = ((soul != null ? (int) soul.y : playstate.player.centerY) - gp.cameraY) / LIGHT_SCALE;
        int rawRadius = (soul != null)
                ? soul.getCurrentRawLightRadius()
                : (250 + (int) (25 * Math.sin(playstate.player.lightTick * playstate.player.lightspeed)));
        int playerRadius = Math.max(2, rawRadius / LIGHT_SCALE);
        Color activeSoulColor = (soul != null && soul.color != null) ? soul.color : PLAYER_LIGHT_COLOR;

        g2.setComposite(AlphaComposite.DstOut);
        punchLightHole(g2, lightCenterX, lightCenterY, playerRadius);

        int pulse = (int) (Math.sin(atmosphereTick * 1.5) * 4);
        int ray1X = (415 - gp.cameraX) / LIGHT_SCALE;
        int ray1Y = (1085 - gp.cameraY) / LIGHT_SCALE;
        int ray2X = (615 - gp.cameraX) / LIGHT_SCALE;
        int ray2Y = (1330 - gp.cameraY) / LIGHT_SCALE;
        punchLightHole(g2, ray1X, ray1Y, 38 + pulse);
        punchLightHole(g2, ray2X, ray2Y, 55 + pulse);

        int defaultPRadius = Math.max(1, 2 / LIGHT_SCALE);
        for (int i = playstate.particlelist.size() - 1; i >= 0; i--) {
            Particle p = playstate.particlelist.get(i);
            int pRadius = (p.lit && p.lightradius > 0) ? p.lightradius : defaultPRadius;
            int px = ((int) p.x - gp.cameraX) / LIGHT_SCALE;
            int py = ((int) p.y - gp.cameraY) / LIGHT_SCALE;
            if (px >= -pRadius && px <= lightMapW + pRadius && py >= -pRadius && py <= lightMapH + pRadius) {
                punchLightHole(g2, px, py, pRadius);
            }
        }
        for (int i = playstate.enemyList.size() - 1; i >= 0; i--) {
            entities.Entity en = playstate.enemyList.get(i);
            if (!en.active || !(en instanceof entities.Currency))
                continue;

            int r = (en instanceof entities.Gem) ? gemRadius : coinRadius;
            int cx = (en.centerX - gp.cameraX) / LIGHT_SCALE;
            int cy = (en.centerY - gp.cameraY) / LIGHT_SCALE;
            if (cx >= -r && cx <= lightMapW + r && cy >= -r && cy <= lightMapH + r) {
                punchLightHole(g2, cx, cy, r);
            }
        }
        for (VFXDraw v : playstate.vfxlist) {
            int vRadius = v.lit && v.lightradius > 0 ? Math.max(1, v.lightradius / LIGHT_SCALE) : defaultPRadius;
            int px = ((int) v.drawx - gp.cameraX) / LIGHT_SCALE;
            int py = ((int) v.drawy - gp.cameraY) / LIGHT_SCALE;
            if (px >= -vRadius && px <= lightMapW + vRadius && py >= -vRadius && py <= lightMapH + vRadius) {
                punchLightHole(g2, px, py, vRadius);
            }
        }
        for (Projectile proj : playstate.projectiles) {
            if (!proj.active)
                continue;
            int projX = ((int) (proj.x + proj.width / 2) - gp.cameraX) / LIGHT_SCALE;
            int projY = ((int) (proj.y + proj.height / 2) - gp.cameraY) / LIGHT_SCALE;
            int projRadius = Math.max(1, proj.lightradius / LIGHT_SCALE);
            if (projX >= -projRadius && projX <= lightMapW + projRadius && projY >= -projRadius
                    && projY <= lightMapH + projRadius) {
                punchLightHole(g2, projX, projY, projRadius);
            }
        }
        punchLightHoleAddition(g2, Darkness);

        g2.setComposite(AlphaComposite.SrcOver);
        drawColorTint(g2, lightCenterX, lightCenterY, playerRadius, activeSoulColor);

        // Dùng hằng số BEAM_GROUND_TINT thay vì new Color mỗi frame
        drawColorTint(g2, ray1X, ray1Y, 42 + pulse, BEAM_GROUND_TINT);
        drawColorTint(g2, ray2X, ray2Y, 62 + pulse, BEAM_GROUND_TINT);

        for (int i = playstate.particlelist.size() - 1; i >= 0; i--) {
            Particle p = playstate.particlelist.get(i);
            if (p.color == null || !p.lit)
                continue;
            int px = ((int) p.x - gp.cameraX) / LIGHT_SCALE;
            int py = ((int) p.y - gp.cameraY) / LIGHT_SCALE;
            if (px >= -p.lightradius && px <= lightMapW + p.lightradius && py >= -p.lightradius
                    && py <= lightMapH + p.lightradius) {
                drawColorTint(g2, px + 1, py + 1, p.lightradius + (int) (Math.random() * 2), p.color);
            }
        }
        for (int i = playstate.enemyList.size() - 1; i >= 0; i--) {
            entities.Entity en = playstate.enemyList.get(i);
            if (!en.active || !(en instanceof entities.Currency))
                continue;

            boolean isGem = (en instanceof entities.Gem);
            int r = isGem ? gemRadius : coinRadius;
            int cx = (en.centerX - gp.cameraX) / LIGHT_SCALE;
            int cy = (en.centerY - gp.cameraY) / LIGHT_SCALE;
            if (cx >= -r && cx <= lightMapW + r && cy >= -r && cy <= lightMapH + r) {
                drawColorTint(g2, cx, cy, r, isGem ? GEM_LIGHT_COLOR : COIN_LIGHT_COLOR);
            }
        }
        for (VFXDraw v : playstate.vfxlist) {
            if (v.lit && v.color != null) {
                int vRadius = Math.max(1, v.lightradius / LIGHT_SCALE);
                int px = ((int) v.drawx - gp.cameraX) / LIGHT_SCALE;
                int py = ((int) v.drawy - gp.cameraY) / LIGHT_SCALE;
                if (px >= -vRadius && px <= lightMapW + vRadius && py >= -vRadius && py <= lightMapH + vRadius) {
                    drawColorTint(g2, px, py, vRadius, v.color);
                }
            }
        }
        for (Projectile proj : playstate.projectiles) {
            if (!proj.active || proj.color == null)
                continue;
            int projX = ((int) (proj.x + proj.width / 2) - gp.cameraX) / LIGHT_SCALE;
            int projY = ((int) (proj.y + proj.height / 2) - gp.cameraY) / LIGHT_SCALE;
            int projRadius = Math.max(1, proj.lightradius / LIGHT_SCALE);
            if (projX >= -projRadius && projX <= lightMapW + projRadius && projY >= -projRadius
                    && projY <= lightMapH + projRadius) {
                drawColorTint(g2, projX, projY, projRadius, proj.color);
            }
        }
        drawColorTintAddition(g2);
        g2.dispose();

        Graphics2D gScreen = (Graphics2D) g;
        gScreen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        gScreen.drawImage(Darkness, 0, 0, gp.width, gp.height, null);
        gScreen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        drawFantasyAtmosphere(gScreen);
    }

    public void drawFantasyAtmosphere(Graphics2D gScreen) {
        if (!dustInitialized) {
            initDustMotes();
        }

        int screenBeamX = BEAM_ORIGIN_X - gp.cameraX;
        int screenBeamY = BEAM_ORIGIN_Y - gp.cameraY;

        // Frustum Culling: Bỏ qua hoàn toàn nếu chùm sáng nằm ngoài khung hình Camera
        if (screenBeamX + BEAM_CACHE_W < 0 || screenBeamX > gp.width
                || screenBeamY + BEAM_CACHE_H < 0 || screenBeamY > gp.height) {
            return;
        }

        java.awt.Composite oldComp = gScreen.getComposite();

        // 1. Vẽ Light Beam từ ảnh đã Bake sẵn (0 byte cấp phát mới trên Heap)
        if (beamCache != null) {
            float breatheFactor = 0.82f + 0.18f * (float) Math.sin(atmosphereTick * 1.8);
            gScreen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, breatheFactor));
            gScreen.drawImage(beamCache, screenBeamX, screenBeamY, null);
            gScreen.setComposite(oldComp);
        }

        // 2. Vẽ hạt bụi tiên bằng bảng tra cứu màu tĩnh (0 lệnh new Color)
        for (int i = 0; i < dustMotes.length; i++) {
            dustMotes[i][1] -= dustMotes[i][2];
            if (dustMotes[i][1] < 0.05) {
                dustMotes[i][1] = 0.95;
            }

            double yRatio = dustMotes[i][1];
            double xRatio = dustMotes[i][0] + Math.sin(atmosphereTick * 1.2 + dustMotes[i][3]) * 0.04;

            double worldY = 580 + yRatio * (1330 - 580);
            double leftEdge = 215 + yRatio * (460 - 215);
            double rightEdge = 355 + yRatio * (735 - 355);
            double worldX = leftEdge + xRatio * (rightEdge - leftEdge);

            int screenX = (int) worldX - gp.cameraX;
            int screenY = (int) worldY - gp.cameraY;

            double edgeFade = Math.sin(yRatio * Math.PI);
            double twinkle = 0.5 + 0.5 * Math.sin(atmosphereTick * 3.0 + dustMotes[i][3]);
            int alpha = Math.min(199, (int) (190 * edgeFade * twinkle));

            if (alpha > 10) {
                int sz = (int) dustMotes[i][4];
                gScreen.setColor(DUST_GLOW_LUT[alpha]);
                gScreen.fillOval(screenX - sz, screenY - sz, sz * 3, sz * 3);
                gScreen.setColor(DUST_CORE_LUT[alpha]);
                gScreen.fillOval(screenX, screenY, sz, sz);
            }
        }
    }

    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
    }

    public void drawColorTintAddition(Graphics2D g) {
    }

    public void drawParralax(Graphics g) {
        int screenWidth = gp.getWidth();
        int screenHeight = gp.getHeight();

        for (int i = 0; i < background.length; i++) {
            if (background[i] == null)
                continue;

            double scale = (double) screenHeight / background[i].getHeight();
            int scaledWidth = (int) (background[i].getWidth() * scale);
            int scaledHeight = screenHeight;

            int bgX = (int) (-gp.cameraX * parallaxFactors[i]) % scaledWidth;
            if (bgX > 0) {
                bgX -= scaledWidth;
            }

            for (int x = bgX; x < screenWidth; x += scaledWidth) {
                g.drawImage(background[i], x, 0, scaledWidth, scaledHeight, null);
            }
        }
    }

    public void spawnMob() {
    }

    public void update() {
        atmosphereTick += 0.025;
        currentfireflytick++;
        if (this.firefly && currentfireflytick >= fireflytick) {
            double spawnx = gp.cameraX + (Math.random() * (gp.width + 400)) - 200;
            double spawny = gp.cameraY + (Math.random() * (gp.height + 200));

            Color fireflyColor = (Math.random() < 0.7) ? Color.YELLOW : Color.CYAN;

            int lifeTime = 160 + (int) (Math.random() * 120);
            double gentleVy = -4 * (0.25 + Math.random() * 0.55);
            double gentleVx = (Math.random() - 0.5) * 0.6;

            Particle p = new Particle(spawnx, spawny, gentleVx, gentleVy, lifeTime, fireflyColor, gp);
            p.gravity = false;
            p.lightradius = 4 + (int) (Math.random() * 2);
            p.lit = true;
            p.exception = false;
            p.type = particletype.SPARK;
            p.particlesize = 6;
            p.thermalType = ThermalType.FIREFLY;
            playstate.particlelist.add(p);
            currentfireflytick = 0;
        }
    }
}