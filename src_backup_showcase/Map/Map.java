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
import entities.GetImageClass;
import entities.Projectile;
import entities.VFXDraw;
import main.gamepanel;

public class Map {
    public String name = "";
    public String bgmPath = null;
    public int mapWidth = 1000;
    public int mapHeight = 250;
    public int spawnX = 1780;
    public int spawnY = 13880;
    public String tmxPath;
    public String groundTilesetPath;
    public String propsTilesetPath;
    public String foreTilesetPath;
    public String props2TilesetPath;
    public String props3TilesetPath;
    public String props4TilesetPath;
    public String props5TilesetPath;
    public String props6TilesetPath;
    BufferedImage[] background;
    public double parallaxScale = 1.0;
    public String layer1mapcsv;
    public String layer2mapcsv;
    public String layer0mapcsv;
    public String layer3mapcsv;

    public String layer1maptileset;
    public String layer2maptileset;
    public String layer0maptileset;
    public String layer3maptileset;

    public boolean useDarkness = true;
    public boolean firefly;
    public int currentfireflytick;
    public int fireflytick = 20;

    public boolean rain;
    public int rainDensity = 3;

    private static final int MAX_RAIN_SPLASH = 28;
    private static final double RAIN_SPLASH_CHANCE = 0.30;
    private final VFXDraw[] rainSplashPool = new VFXDraw[MAX_RAIN_SPLASH];
    private BufferedImage[] rainSplashFrames;

    public boolean fallingLeaves;
    public int leafTick = 14;
    private int currentLeafTick;

    public boolean embers;
    public int emberTick = 10;
    private int currentEmberTick;

    public boolean snow;
    public int snowTick = 6;
    private int currentSnowTick;

    public boolean voidSpores;
    public int sporeTick = 16;
    private int currentSporeTick;

    public int[] dropItemPool = new int[0];
    public double dropQualityBonus = 1.0;
    protected PlayState playstate;
    protected gamepanel gp;
    double atmosphereTick;
    double[] parallaxFactors = { 0.0, 0.02, 0.05, 0.10, 0.18, 0.30 };
    protected float[] parallaxAlphas = { 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f };
    public static final int LIGHT_SCALE = 4;
    protected final int lightMapW;
    protected final int lightMapH;

    public static boolean USE_HALF_RES_WORLD_ADDITIVE = false;
    public static final int WORLD_BUF_SCALE = 2;
    public static final int GLOW_SCALE = 2;
    BufferedImage Darkness;
    BufferedImage baseDarkness;
    BufferedImage glowBuffer;
    BufferedImage particleBuffer;
    BufferedImage worldBuffer;
    protected final int glowW;
    protected final int glowH;
    protected final int worldBufW;
    protected final int worldBufH;
    BufferedImage lightMask;
    HashMap<Integer, BufferedImage> lightTintCache = new HashMap<>();

    private static final Color AMBIENT_DARK = new Color(5, 8, 22, 220);
    private static final Color MOON_COLOR = new Color(100, 100, 250);
    private static final Color PLAYER_LIGHT_COLOR = new Color(255, 50, 50);
    private static final Color BEAM_GROUND_TINT = new Color(185, 165, 255);
    private static final Color COIN_LIGHT_COLOR = new Color(255, 210, 80);
    private static final Color GEM_LIGHT_COLOR = new Color(100, 220, 255);
    private static final Color RAIN_COLOR = new Color(185, 205, 235, 130);
    private static final Color[] LEAF_COLORS = {
        new Color(95, 165, 85),
        new Color(185, 145, 65),
        new Color(175, 85, 60)
    };
    int coinRadius = Math.max(2, 42 / LIGHT_SCALE);
    int gemRadius = Math.max(2, 52 / LIGHT_SCALE);

    protected int beamOriginX = 1400;
    protected int beamOriginY = 12360;
    protected static final int BEAM_CACHE_W = 800;
    protected static final int BEAM_CACHE_H = 1480;
    protected int beamCacheW = BEAM_CACHE_W;
    protected int beamCacheH = BEAM_CACHE_H;
    protected BufferedImage beamCache;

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
        glowW = Math.max(1, gp.width / GLOW_SCALE);
        glowH = Math.max(1, gp.height / GLOW_SCALE);
        glowBuffer = new BufferedImage(glowW, glowH, BufferedImage.TYPE_INT_ARGB);
        particleBuffer = new BufferedImage(glowW, glowH, BufferedImage.TYPE_INT_ARGB);
        worldBufW = Math.max(1, gp.width / WORLD_BUF_SCALE);
        worldBufH = Math.max(1, gp.height / WORLD_BUF_SCALE);
        worldBuffer = new BufferedImage(worldBufW, worldBufH, BufferedImage.TYPE_INT_RGB);
        rainSplashFrames = new GetImageClass().loadRainSplash();
        for (int i = 0; i < MAX_RAIN_SPLASH; i++) {
            VFXDraw v = new VFXDraw(0, 0, 0, 0, rainSplashFrames, playstate.player, gp);
            v.speed = 1;
            v.vfxscale = 1.5;
            v.isfinished = true;
            rainSplashPool[i] = v;
        }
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
        useDarkness
        ? new Color[] {
            new Color(24, 14, 42, 175),
            new Color(10, 12, 28, 210),
            new Color(3, 5, 15, 240)
        }
        : new Color[] {
            new Color(255, 250, 235, 0),
            new Color(220, 235, 255, 12),
            new Color(20, 30, 45, 32)
        });
        gBase.setPaint(nightGradient);
        gBase.fillRect(0, 0, lightMapW, lightMapH);

        float[] vigDist = { 0.0f, 0.7f, 1.0f };
        Color[] vigColors = useDarkness
        ? new Color[] {
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, 25),
            new Color(0, 0, 0, 130)
        }
        : new Color[] {
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, 25)
        };
        gBase.setPaint(new java.awt.RadialGradientPaint(
        lightMapW / 2f, lightMapH / 2f, Math.max(lightMapW, lightMapH) * 0.65f, vigDist, vigColors));
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();

        bakeLightBeamCache();
    }

    protected void bakeLightBeamCache() {
        beamCache = new BufferedImage(BEAM_CACHE_W, BEAM_CACHE_H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gBeam = beamCache.createGraphics();
        gBeam.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float[] widthFactors = { 1.32f, 1.00f, 0.66f, 0.34f };
        int[] layerAlphas = { 14, 20, 26, 22 };

        for (int layer = 0; layer < widthFactors.length; layer++) {
            float wf = widthFactors[layer];
            int topCenterX = 160;
            int bottomCenterX = 520;
            int halfTop = (int) (75 * wf);
            int halfBot = (int) (185 * wf);

            int[] xPoints = {
                topCenterX - halfTop,
                topCenterX + halfTop,
                bottomCenterX + halfBot,
                bottomCenterX - halfBot
            };
            int[] yPoints = { 0, 0, BEAM_CACHE_H - 10, BEAM_CACHE_H - 10 };

            float[] fractions = { 0.0f, 0.18f, 0.72f, 1.0f };
            Color[] colors = {
                new Color(255, 245, 200, 0),
                new Color(255, 245, 200, layerAlphas[layer]),
                new Color(255, 235, 185, (int) (layerAlphas[layer] * 0.65)),
                new Color(255, 230, 175, 0)
            };
            gBeam.setPaint(new java.awt.LinearGradientPaint(
            topCenterX, 0, bottomCenterX, BEAM_CACHE_H - 10, fractions, colors));
            gBeam.fillPolygon(xPoints, yPoints, 4);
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

        int selfCenterX = (playstate.player.centerX - gp.cameraX) / LIGHT_SCALE;
        int selfCenterY = (playstate.player.centerY - gp.cameraY) / LIGHT_SCALE;
        int selfRadius = Math.max(2, 160 / LIGHT_SCALE);
        punchLightHole(g2, selfCenterX, selfCenterY, selfRadius);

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
        for (int i = playstate.envParticlelist.size() - 1; i >= 0; i--) {
            Particle p = playstate.envParticlelist.get(i);
            int pRadius = (p.lit && p.lightradius > 0) ? p.lightradius : defaultPRadius;
            int px = ((int) p.x - gp.cameraX) / LIGHT_SCALE;
            int py = ((int) p.y - gp.cameraY) / LIGHT_SCALE;
            if (px >= -pRadius && px <= lightMapW + pRadius && py >= -pRadius && py <= lightMapH + pRadius) {
                punchLightHole(g2, px, py, pRadius);
            }
        }
        for (int i = playstate.enemyList.size() - 1; i >= 0; i--) {
            entities.Entity en = playstate.enemyList.get(i);
            if (!en.active)
            continue;

            if (en instanceof entities.Currency) {
                int r = (en instanceof entities.Gem) ? gemRadius : coinRadius;
                int cx = (en.centerX - gp.cameraX) / LIGHT_SCALE;
                int cy = (en.centerY - gp.cameraY) / LIGHT_SCALE;
                if (cx >= -r && cx <= lightMapW + r && cy >= -r && cy <= lightMapH + r) {
                    punchLightHole(g2, cx, cy, r);
                }
            } else if (en instanceof entities.ItemDrop drop) {
                int r = Math.max(2, drop.getLightGlowRadius() / LIGHT_SCALE);
                int cx = (drop.getVisualCenterX() - gp.cameraX) / LIGHT_SCALE;
                int cy = (drop.getVisualCenterY() - gp.cameraY) / LIGHT_SCALE;
                if (cx >= -r && cx <= lightMapW + r && cy >= -r && cy <= lightMapH + r) {
                    punchLightHole(g2, cx, cy, r);
                }
            }
        }
        for (VFXDraw v : playstate.bgvfx) {
            int vRadius = v.lit && v.lightradius > 0 ? Math.max(1, v.lightradius / LIGHT_SCALE) : defaultPRadius;
            int px = ((int) v.drawx - gp.cameraX) / LIGHT_SCALE;
            int py = ((int) v.drawy - gp.cameraY) / LIGHT_SCALE;
            if (px >= -vRadius && px <= lightMapW + vRadius && py >= -vRadius && py <= lightMapH + vRadius) {
                punchLightHole(g2, px, py, vRadius);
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
        for (VFXDraw v : playstate.forevfx) {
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

        int screenBeamX = beamOriginX - gp.cameraX;
        int screenBeamY = beamOriginY - gp.cameraY;

        int cw = (beamCache != null) ? beamCache.getWidth() : beamCacheW;
        int ch = (beamCache != null) ? beamCache.getHeight() : beamCacheH;
        if (screenBeamX + cw < 0 || screenBeamX > gp.width
        || screenBeamY + ch < 0 || screenBeamY > gp.height) {
            return;
        }

        java.awt.Composite oldComp = gScreen.getComposite();

        if (beamCache != null) {
            float breatheFactor = 0.82f + 0.18f * (float) Math.sin(atmosphereTick * 1.8);
            gScreen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, breatheFactor));
            gScreen.drawImage(beamCache, screenBeamX, screenBeamY, null);
            gScreen.setComposite(oldComp);
        }

        for (int i = 0; i < dustMotes.length; i++) {
            dustMotes[i][1] -= dustMotes[i][2];
            if (dustMotes[i][1] < 0.05) {
                dustMotes[i][1] = 0.95;
            }

            double yRatio = dustMotes[i][1];
            double xRatio = dustMotes[i][0] + Math.sin(atmosphereTick * 1.2 + dustMotes[i][3]) * 0.04;

            double worldY = (beamOriginY + 250) + yRatio * (BEAM_CACHE_H - 300);
            double leftEdge = (beamOriginX + 130) + yRatio * 260;
            double rightEdge = (beamOriginX + 260) + yRatio * 420;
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

    public void drawAdditiveGlowAddition() {
    }

    public Graphics2D beginPixelParticles() {
        if (particleBuffer == null) return null;
        int[] pPx = ((java.awt.image.DataBufferInt) particleBuffer.getRaster().getDataBuffer()).getData();
        java.util.Arrays.fill(pPx, 0);
        Graphics2D gp2 = particleBuffer.createGraphics();
        gp2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        gp2.scale(1.0 / GLOW_SCALE, 1.0 / GLOW_SCALE);
        return gp2;
    }

    public void endPixelParticles(Graphics gScreenTarget, Graphics2D gp2) {
        if (gp2 != null) gp2.dispose();
        if (particleBuffer == null) return;
        Graphics2D gScreen = (Graphics2D) gScreenTarget;
        gScreen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        gScreen.drawImage(particleBuffer, 0, 0, gp.width, gp.height, null);
    }

    public Graphics2D beginHalfResWorld() {
        if (!USE_HALF_RES_WORLD_ADDITIVE || worldBuffer == null) return null;
        Graphics2D gw = worldBuffer.createGraphics();
        gw.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        gw.setColor(Color.black);
        gw.fillRect(0, 0, worldBufW, worldBufH);
        gw.scale(1.0 / WORLD_BUF_SCALE, 1.0 / WORLD_BUF_SCALE);
        return gw;
    }

    public void addGlowWorld(int worldX, int worldY, int worldRadius, Color color, float intensity) {
        if (glowBuffer == null || color == null || worldRadius <= 0 || intensity <= 0f) return;
        int scale = USE_HALF_RES_WORLD_ADDITIVE ? LIGHT_SCALE : GLOW_SCALE;
        int bufW = USE_HALF_RES_WORLD_ADDITIVE ? lightMapW : glowW;
        int bufH = USE_HALF_RES_WORLD_ADDITIVE ? lightMapH : glowH;
        int cx = (worldX - gp.cameraX) / scale;
        int cy = (worldY - gp.cameraY) / scale;
        int r = Math.max(2, worldRadius / scale);
        if (cx + r < 0 || cx - r >= bufW || cy + r < 0 || cy - r >= bufH) return;
        addGlowToBuffer(glowBuffer, getLightTint(color), cx, cy, r, intensity);
    }

    public static void addGlowToBuffer(BufferedImage dst, BufferedImage src, int cx, int cy, int radius, float intensity) {
        int dstW = dst.getWidth(), dstH = dst.getHeight();
        int srcW = src.getWidth(), srcH = src.getHeight();
        int[] dstPx = ((java.awt.image.DataBufferInt) dst.getRaster().getDataBuffer()).getData();
        int[] srcPx = ((java.awt.image.DataBufferInt) src.getRaster().getDataBuffer()).getData();

        int dx = cx - radius, dy = cy - radius;
        int dw = radius * 2, dh = radius * 2;
        int x0 = Math.max(0, dx), y0 = Math.max(0, dy);
        int x1 = Math.min(dstW, dx + dw), y1 = Math.min(dstH, dy + dh);
        int mul = Math.min(384, Math.max(0, (int) (intensity * 256f)));

        final int LIGHT_SOFT_CAP = 205;

        for (int y = y0; y < y1; y++) {
            int sy = ((y - dy) * srcH) / dh;
            int dstRow = y * dstW;
            int srcRow = sy * srcW;
            for (int x = x0; x < x1; x++) {
                int sx = ((x - dx) * srcW) / dw;
                int sp = srcPx[srcRow + sx];
                int sa = (sp >>> 24);
                if (sa == 0) continue;

                int k = (sa * mul) >> 8;
                if (k > 255) k = 255;
                int sr = (((sp >> 16) & 0xFF) * k) >> 8;
                int sg = (((sp >> 8) & 0xFF) * k) >> 8;
                int sb = ((sp & 0xFF) * k) >> 8;

                int dp = dstPx[dstRow + x];
                int curR = (dp >> 16) & 0xFF;
                int curG = (dp >> 8) & 0xFF;
                int curB = dp & 0xFF;

                int r = curR + ((sr * Math.max(0, LIGHT_SOFT_CAP - curR)) >> 8);
                int g = curG + ((sg * Math.max(0, LIGHT_SOFT_CAP - curG)) >> 8);
                int b = curB + ((sb * Math.max(0, LIGHT_SOFT_CAP - curB)) >> 8);
                int maxC = r > g ? (r > b ? r : b) : (g > b ? g : b);
                int a = Math.min(185, (maxC * 2) / 3);
                dstPx[dstRow + x] = (a << 24) | (r << 16) | (g << 8) | b;
            }
        }
    }

    public void drawAdditiveGlow(Graphics gScreenTarget) {
        if (glowBuffer == null || gp == null) return;
        int[] glowPx = ((java.awt.image.DataBufferInt) glowBuffer.getRaster().getDataBuffer()).getData();
        java.util.Arrays.fill(glowPx, 0);

        entities.Soul soul = playstate.player.soul;
        int sx = (soul != null) ? (int) soul.x : playstate.player.centerX;
        int sy = (soul != null) ? (int) soul.y : playstate.player.centerY;
        int rawRadius = (soul != null)
        ? soul.getCurrentRawLightRadius()
        : (220 + (int) (20 * Math.sin(playstate.player.lightTick * playstate.player.lightspeed)));
        Color activeSoulColor = (soul != null && soul.color != null) ? soul.color : PLAYER_LIGHT_COLOR;
        addGlowWorld(sx, sy, rawRadius, activeSoulColor, 1.15f);

        addGlowWorld(playstate.player.centerX, playstate.player.centerY, 130, new Color(245, 248, 255), 0.45f);

        for (int i = playstate.particlelist.size() - 1; i >= 0; i--) {
            Particle p = playstate.particlelist.get(i);
            if (p.lit && p.color != null) {
                addGlowWorld((int) p.x, (int) p.y, Math.max(34, (p.lightradius * LIGHT_SCALE * 5) / 4), p.color, 0.85f);
            }
        }
        for (int i = playstate.envParticlelist.size() - 1; i >= 0; i--) {
            Particle p = playstate.envParticlelist.get(i);
            if (p.lit && p.color != null) {
                addGlowWorld((int) p.x, (int) p.y, Math.max(34, (p.lightradius * LIGHT_SCALE * 5) / 4), p.color, 0.85f);
            }
        }

        for (int i = playstate.enemyList.size() - 1; i >= 0; i--) {
            entities.Entity en = playstate.enemyList.get(i);
            if (!en.active) continue;
            if (en instanceof entities.Currency) {
                boolean isGem = (en instanceof entities.Gem);
                addGlowWorld(en.centerX, en.centerY, isGem ? 56 : 44, isGem ? GEM_LIGHT_COLOR : COIN_LIGHT_COLOR, 0.75f);
            } else if (en instanceof entities.ItemDrop drop) {
                addGlowWorld(drop.getVisualCenterX(), drop.getVisualCenterY(),
                drop.getLightGlowRadius(), drop.getRarityColor(), drop.getGlowIntensity());
            }
        }

        for (VFXDraw v : playstate.bgvfx) {
            if (v.lit && v.color != null && v.lightradius > 0) {
                addGlowWorld((int) v.drawx, (int) v.drawy, v.lightradius, v.color, 0.80f);
            }
        }
        for (VFXDraw v : playstate.vfxlist) {
            if (v.lit && v.color != null && v.lightradius > 0) {
                addGlowWorld((int) v.drawx, (int) v.drawy, v.lightradius, v.color, 0.80f);
            }
        }
        for (VFXDraw v : playstate.forevfx) {
            if (v.lit && v.color != null && v.lightradius > 0) {
                addGlowWorld((int) v.drawx, (int) v.drawy, v.lightradius, v.color, 0.80f);
            }
        }
        for (Projectile proj : playstate.projectiles) {
            if (proj.active && proj.color != null && proj.lightradius > 0) {
                addGlowWorld((int) (proj.x + proj.width / 2), (int) (proj.y + proj.height / 2), proj.lightradius, proj.color, 0.85f);
            }
        }

        drawAdditiveGlowAddition();

        Graphics2D gScreen = (Graphics2D) gScreenTarget;

        if (USE_HALF_RES_WORLD_ADDITIVE && worldBuffer != null) {
            int[] wPx = ((java.awt.image.DataBufferInt) worldBuffer.getRaster().getDataBuffer()).getData();
            final int WORLD_SOFT_CAP = 238;

            for (int gy = 0; gy < lightMapH; gy++) {
                int gRow = gy * lightMapW;
                int wy0 = gy * 2;
                for (int gx = 0; gx < lightMapW; gx++) {
                    int gpVal = glowPx[gRow + gx];
                    if ((gpVal & 0x00FFFFFF) == 0) continue;

                    int gr = (gpVal >> 16) & 0xFF;
                    int gg = (gpVal >> 8) & 0xFF;
                    int gb = gpVal & 0xFF;

                    int wx0 = gx * 2;
                    for (int dy = 0; dy < 2 && wy0 + dy < worldBufH; dy++) {
                        int wRow = (wy0 + dy) * worldBufW + wx0;
                        for (int dx = 0; dx < 2 && wx0 + dx < worldBufW; dx++) {
                            int dp = wPx[wRow + dx];
                            int wr = (dp >> 16) & 0xFF;
                            int wg = (dp >> 8) & 0xFF;
                            int wb = dp & 0xFF;
                            int r = wr + ((gr * Math.max(0, WORLD_SOFT_CAP - wr)) >> 8);
                            int g = wg + ((gg * Math.max(0, WORLD_SOFT_CAP - wg)) >> 8);
                            int b = wb + ((gb * Math.max(0, WORLD_SOFT_CAP - wb)) >> 8);
                            wPx[wRow + dx] = (r << 16) | (g << 8) | b;
                        }
                    }
                }
            }
            gScreen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            gScreen.drawImage(worldBuffer, 0, 0, gp.width, gp.height, null);
        } else {
            gScreen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            gScreen.drawImage(glowBuffer, 0, 0, gp.width, gp.height, null);
        }
    }

    public void drawParralax(Graphics g) {
        int screenWidth = gp.getWidth();
        int screenHeight = gp.getHeight();

        if (background == null) return;
        Graphics2D g2 = (Graphics2D) g;
        java.awt.Composite oldComp = g2.getComposite();
        for (int i = 0; i < background.length && i < parallaxFactors.length; i++) {
            if (background[i] == null)
            continue;

            float alpha = (parallaxAlphas != null && i < parallaxAlphas.length) ? parallaxAlphas[i] : 1.0f;
            if (alpha < 1.0f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            } else {
                g2.setComposite(oldComp);
            }

            double scale = ((double) screenHeight / background[i].getHeight()) * parallaxScale;
            int scaledWidth = Math.max(1, (int) Math.round(background[i].getWidth() * scale));
            int scaledHeight = Math.max(1, (int) Math.round(background[i].getHeight() * scale));
            int drawY = screenHeight - scaledHeight;

            int bgX = (int) (-gp.cameraX * parallaxFactors[i]) % scaledWidth;
            if (bgX > 0) {
                bgX -= scaledWidth;
            }

            for (int x = bgX; x < screenWidth; x += scaledWidth) {
                g2.drawImage(background[i], x, drawY, scaledWidth, scaledHeight, null);
            }
        }
        g2.setComposite(oldComp);
    }

    public void occludeBeamWithGround() {
        if (beamCache == null || playstate == null || playstate.tmg == null) return;
        tiles.TileManager tm = playstate.tmg;
        if (tm.mapLayers == null || tm.tile == null) return;
        int ts = tm.tilesize;
        double slope = (520.0 - 160.0) / (double) (BEAM_CACHE_H - 10);

        for (int sx = 0; sx < BEAM_CACHE_W; sx++) {
            boolean blocked = false;
            for (int sy = 0; sy < BEAM_CACHE_H; sy++) {
                int rayX = (int) Math.round(sx + sy * slope);
                if (rayX < 0 || rayX >= BEAM_CACHE_W) continue;
                if (!blocked) {
                    int wx = beamOriginX + rayX;
                    int wy = beamOriginY + sy;
                    int col = wx / ts;
                    int row = wy / ts;
                    if (col >= 0 && col < tm.maxWorldCol && row >= 0 && row < tm.maxWorldRow) {
                        int gid = tm.mapLayers[2][row][col];
                        if (gid > 0 && gid < tm.tile.length && tm.tile[gid] != null && tm.tile[gid].collision) {
                            blocked = true;
                        }
                    }
                }
                if (blocked) {
                    beamCache.setRGB(rayX, sy, 0x00000000);
                }
            }
        }
    }

    public void onEnterMap() {
        occludeBeamWithGround();
        //spawnMob();
    }

    protected void spawnCampfireEmbers(int fireWorldX, int fireWorldY) {
        if (Math.random() > 0.35) return;
        double sx = fireWorldX + (Math.random() - 0.5) * 28;
        double sy = fireWorldY + (Math.random() - 0.5) * 10;
        double vx = (Math.random() - 0.5) * 0.8;
        double vy = -(1.4 + Math.random() * 1.8);

        Particle ember = new Particle(sx, sy, vx, vy, 55 + (int) (Math.random() * 45), Color.ORANGE, gp);
        ember.gravity = false;
        ember.collision = false;
        ember.exception = false;
        ember.lit = true;
        ember.lightradius = 4;
        ember.type = particletype.SPARK;
        ember.particlesize = 3;
        ember.trailLength = 4;
        ember.thermalType = ThermalType.FIRE_SPARK;
        playstate.envParticlelist.add(ember);
    }

    public void spawnMob() {
    }

    public void update() {
        atmosphereTick += 0.025;
        updateEnvironment();
    }

    public void updateEnvironment() {
        if (firefly) updateFireflies();
        if (rain) updateRain();
        if (fallingLeaves) updateFallingLeaves();
        if (embers) updateEmbers();
        if (snow) updateSnow();
        if (voidSpores) updateVoidSpores();
    }

    protected void updateFireflies() {
        currentfireflytick++;
        if (currentfireflytick < fireflytick) return;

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
        playstate.envParticlelist.add(p);
        currentfireflytick = 0;
    }

    protected void updateRain() {
        for (int i = 0; i < rainDensity; i++) {
            double spawnX = gp.cameraX + (Math.random() * (gp.width + 450)) - 100;
            double spawnY = gp.cameraY - 20 - (Math.random() * 40);
            double vx = -2.2 - Math.random() * 1.2;
            double vy = 13.5 + Math.random() * 4.5;

            Particle drop = new Particle(spawnX, spawnY, vx, vy, 90, RAIN_COLOR, gp);
            drop.gravity = false;
            drop.collision = false;
            drop.raindrop = true;
            drop.exception = true;
            drop.lit = false;
            drop.type = particletype.SPARK;
            drop.particlesize = 2;
            drop.trailLength = 2;
            playstate.particlelist.add(drop);
        }
    }

    protected void updateFallingLeaves() {
        currentLeafTick++;
        if (currentLeafTick < leafTick) return;
        currentLeafTick = 0;

        double spawnX = gp.cameraX + (Math.random() * (gp.width + 350));
        double spawnY = gp.cameraY - 15;
        double vx = -1.1 - Math.random() * 0.9;
        double vy = 1.1 + Math.random() * 0.8;
        Color leafColor = LEAF_COLORS[(int) (Math.random() * LEAF_COLORS.length)];

        Particle leaf = new Particle(spawnX, spawnY, vx, vy, 260 + (int) (Math.random() * 100), leafColor, gp);
        leaf.gravity = false;
        leaf.collision = true;
        leaf.exception = true;
        leaf.lit = false;
        leaf.type = particletype.BLOCK;
        leaf.particlesize = 4 + (int) (Math.random() * 2);
        playstate.particlelist.add(leaf);
    }

    protected void updateEmbers() {
        currentEmberTick++;
        if (currentEmberTick < emberTick) return;
        currentEmberTick = 0;

        double spawnX = gp.cameraX + (Math.random() * (gp.width + 200)) - 100;
        double spawnY = gp.cameraY + gp.height + 10;
        double vx = (Math.random() - 0.5) * 1.0;
        double vy = -(1.5 + Math.random() * 1.8);

        Particle ember = new Particle(spawnX, spawnY, vx, vy, 90 + (int) (Math.random() * 60), Color.ORANGE, gp);
        ember.gravity = false;
        ember.collision = false;
        ember.exception = true;
        ember.lit = true;
        ember.lightradius = 3;
        ember.type = particletype.SPARK;
        ember.particlesize = 3;
        ember.trailLength = 4;
        ember.thermalType = ThermalType.FIRE_SPARK;
        playstate.envParticlelist.add(ember);
    }

    protected void updateSnow() {
        currentSnowTick++;
        if (currentSnowTick < snowTick) return;
        currentSnowTick = 0;

        double spawnX = gp.cameraX + (Math.random() * (gp.width + 300)) - 100;
        double spawnY = gp.cameraY - 12;
        double vx = -0.5 + (Math.random() - 0.5) * 0.7;
        double vy = 1.2 + Math.random() * 1.1;

        Particle flake = new Particle(spawnX, spawnY, vx, vy, 280 + (int) (Math.random() * 80), Color.WHITE, gp);
        flake.gravity = false;
        flake.collision = true;
        flake.exception = true;
        flake.lit = false;
        flake.type = particletype.OVAL;
        flake.particlesize = 3 + (int) (Math.random() * 2);
        playstate.particlelist.add(flake);
    }

    protected void updateVoidSpores() {
        currentSporeTick++;
        if (currentSporeTick < sporeTick) return;
        currentSporeTick = 0;

        double spawnX = gp.cameraX + (Math.random() * (gp.width + 200)) - 100;
        double spawnY = gp.cameraY + (Math.random() * gp.height);
        double vx = (Math.random() - 0.5) * 0.4;
        double vy = -0.3 - Math.random() * 0.5;

        Particle spore = new Particle(spawnX, spawnY, vx, vy, 150 + (int) (Math.random() * 90),
        new Color(175, 95, 255), gp);
        spore.gravity = false;
        spore.collision = false;
        spore.exception = true;
        spore.lit = true;
        spore.lightradius = 6;
        spore.type = particletype.SPARK;
        spore.particlesize = 6;
        spore.trailLength = 6;
        spore.thermalType = ThermalType.DARK_NECRO;
        playstate.envParticlelist.add(spore);
    }

    public void spawnRainSplashVFX(int worldX, int worldY) {
        if (rainSplashFrames == null || rainSplashFrames.length == 0 || rainSplashFrames[0] == null) return;
        if (worldX < gp.cameraX - 48 || worldX > gp.cameraX + gp.width + 48
        || worldY < gp.cameraY - 48 || worldY > gp.cameraY + gp.height + 48) {
            return;
        }
        if (Math.random() > RAIN_SPLASH_CHANCE) return;

        for (int i = 0; i < MAX_RAIN_SPLASH; i++) {
            VFXDraw v = rainSplashPool[i];
            if (v != null && v.isfinished) {
                int drawW = (int) (rainSplashFrames[0].getWidth() * playstate.player.scale / v.vfxscale);
                int drawH = (int) (rainSplashFrames[0].getHeight() * playstate.player.scale / v.vfxscale);
                v.reset(worldX - drawW / 2, worldY - drawH + 12);
                playstate.vfxlist.add(v);
                return;
            }
        }
    }

    /**
     * Spawn quai thuong (NORMAL) voi ti le scale nho gon hon mot chut de danh da tay.
     */
    protected <T extends entities.Enemy> T spawnNormal(T mob, double scaleFactor) {
        if (mob != null) {
            mob.scale *= scaleFactor;
            mob.width = Math.max(24, (int) Math.round(mob.width * scaleFactor));
            mob.height = Math.max(24, (int) Math.round(mob.height * scaleFactor));
            playstate.enemyList.add(mob);
        }
        return mob;
    }

    /**
     * Spawn Boss trong phong Boss Arena (nang tier len BOSS neu can va scale uy luc).
     */
    protected <T extends entities.Enemy> T spawnArenaBoss(T mob, double scaleFactor) {
        if (mob != null) {
            mob.tier = entities.Enemy.EnemyTier.BOSS;
            if (scaleFactor != 1.0) {
                mob.scale *= scaleFactor;
                mob.width = Math.max(48, (int) Math.round(mob.width * scaleFactor));
                mob.height = Math.max(48, (int) Math.round(mob.height * scaleFactor));
            }
            playstate.enemyList.add(mob);
        }
        return mob;
    }
}
