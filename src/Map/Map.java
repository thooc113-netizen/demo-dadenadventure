package Map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;

import javax.imageio.ImageIO;

import GameStates.PlayState;
import entities.Currency;
import entities.Currency.currencytype;
import entities.Particle.ThermalType;
import entities.Particle.particletype;
import entities.Dummy;
import entities.Particle;
import entities.Projectile;
import entities.Rat;
import entities.VFXDraw;
import main.gamepanel;
import java.awt.RenderingHints;

public class Map {
    BufferedImage[] background;
    public String layer1mapcsv;
    public String layer2mapcsv;
    public String layer0mapcsv;

    public String layer1maptileset;
    public String layer2maptileset;
    public String layer0maptileset;
    public boolean firefly;
    public int currentfireflytick;
    public int fireflytick;
    protected PlayState playstate;
    protected gamepanel gp;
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
        gBase.setColor(AMBIENT_DARK);
        gBase.fillRect(0, 0, lightMapW, lightMapH);

        int moonX = (gp.width / 3) / LIGHT_SCALE;
        int moonY = 150 / LIGHT_SCALE;
        int moonRadius = 900 / LIGHT_SCALE;

        gBase.setComposite(AlphaComposite.DstOut);
        punchLightHole(gBase, moonX, moonY, moonRadius);

        gBase.setComposite(AlphaComposite.SrcOver);
        drawColorTint(gBase, moonX, moonY, moonRadius, MOON_COLOR);
        gBase.dispose();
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
        float[] dist = { 0.0f, 0.25f, 0.5f, 0.75f, 1.0f };
        Color[] colors = {
                new Color(r, g, b, 50),
                new Color(r, g, b, 30),
                new Color(r, g, b, 15),
                new Color(r, g, b, 5),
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

        int defaultPRadius = Math.max(1, 2 / LIGHT_SCALE);
        for (Particle p : playstate.particlelist) {
            int pRadius = (p.lit && p.lightradius > 0) ? p.lightradius : defaultPRadius;
            int px = ((int) p.x - gp.cameraX) / LIGHT_SCALE;
            int py = ((int) p.y - gp.cameraY) / LIGHT_SCALE;
            if (px >= -pRadius && px <= lightMapW + pRadius && py >= -pRadius && py <= lightMapH + pRadius) {
                punchLightHole(g2, px, py, pRadius);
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

        for (Particle p : playstate.particlelist) {
            if (p.color == null || !p.lit)
                continue;
            int px = ((int) p.x - gp.cameraX) / LIGHT_SCALE;
            int py = ((int) p.y - gp.cameraY) / LIGHT_SCALE;
            if (px >= -p.lightradius && px <= lightMapW + p.lightradius && py >= -p.lightradius && py <= lightMapH + p.lightradius) {
                drawColorTint(g2, px + 1, py + 1, p.lightradius + (int) (Math.random() * 4), p.color);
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
        currentfireflytick++;
        if (this.firefly == true && currentfireflytick >= fireflytick) {
            double spawnx = gp.cameraX + (int) (Math.random() * (gp.width + 400)) - 200;
            double spawny = gp.cameraY + (int) (Math.random() * (gp.height + 400)) - 200;
            Particle p = new Particle(spawnx, spawny, 0, -Math.random() * 5, (int) Math.random() * 100 + 150,
                    Color.YELLOW, gp);
            p.gravity = false;
            p.lightradius = 3 + (int)(Math.random()*5);
            p.lit = true;
            p.type = particletype.SPARK;
            p.thermalType = ThermalType.FIREFLY;
            playstate.particlelist.add(p);
            currentfireflytick = 0;
        }
    }
}
