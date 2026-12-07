package entities;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import javax.imageio.ImageIO;
import main.gamepanel;

public class Gem extends Currency {
    public enum GemTier {
        SMALL_GEM(1, "/ItemAndResources/gem_small.png"),
        LARGE_GEM(10, "/ItemAndResources/gem_large.png"),
        GEM_POUCH(50, "/ItemAndResources/gem_pouch.png"),
        GEM_CHEST(100, "/ItemAndResources/gem_chest.png");

        public final int value;
        public final String spritePath;

        GemTier(int value, String spritePath) {
            this.value = value;
            this.spritePath = spritePath;
        }
    }

    private static final EnumMap<GemTier, BufferedImage[]> gemTierCache = new EnumMap<>(GemTier.class);
    public GemTier gemTier;

    public static void preloadGemImages() {
        for (GemTier tier : GemTier.values()) {
            loadFramesForTier(tier);
        }
    }

    private static BufferedImage[] loadFramesForTier(GemTier tier) {
        if (gemTierCache.containsKey(tier)) {
            return gemTierCache.get(tier);
        }
        BufferedImage[] frames = new BufferedImage[6];
        try {
            BufferedImage sheet = ImageIO.read(Gem.class.getResourceAsStream(tier.spritePath));
            if (sheet != null) {
                int cols = 6;
                int fw = sheet.getWidth() / cols;
                int fh = sheet.getHeight();
                for (int i = 0; i < cols; i++) {
                    frames[i] = sheet.getSubimage(i * fw, 0, fw, fh);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        gemTierCache.put(tier, frames);
        return frames;
    }

    public Gem(gamepanel gp, int x, int y, int width, int height, GemTier gemTier) {
        super(gp, x, y, width, height, currencytype.gem);
        this.gemTier = (gemTier != null) ? gemTier : GemTier.SMALL_GEM;
        this.value = this.gemTier.value;

        BufferedImage[] frames = loadFramesForTier(this.gemTier);
        this.coinidle = frames;
        this.idlestate = new states.IdleState(this, frames);
        this.fallstate = new states.FallState(this, frames);
        this.width = 16;
        this.height = 16;
        this.scale = 1;
        this.changeState(fallstate);
    }

    @Override
    public BufferedImage[] loadIdle() {
        if (this.gemTier != null) {
            return loadFramesForTier(this.gemTier);
        }
        return super.loadIdle();
    }

    @Override
    public void collectFuct(Playertest p) {
        if (p == null) return;
        if (this.collisionbox.intersects(p.collisionbox)
        && (this.x < (p.collisionbox.x * 2 + p.collisionbox.width) / 2 + 10
        || this.x > (p.collisionbox.x * 2 + p.collisionbox.width) / 2 - 10)) {
            p.inventory.gem += this.gemTier.value;
            gp.playSound(SoundURL.GEM_PICKUP);

            boolean isBigTier = (this.gemTier == GemTier.GEM_POUCH || this.gemTier == GemTier.GEM_CHEST);
            Color primary = isBigTier ? new Color(110, 255, 225) : new Color(70, 235, 210);
            Color highlight = isBigTier ? new Color(255, 235, 130) : new Color(210, 255, 250);
            int sparks = isBigTier ? 16 : 10;
            spawnCollectEffect(primary, highlight, sparks);

            remove();
        }
    }
}
