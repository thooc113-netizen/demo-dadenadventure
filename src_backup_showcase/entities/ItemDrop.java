package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import GameStates.PlayState;
import items.Item;
import items.Rarity;
import main.gamepanel;

public class ItemDrop extends DropItem {
    public Item itemData;
    public int pickupDelay = 25;
    private float auraPhase = (float) (Math.random() * Math.PI * 2.0);
    private BufferedImage auraSilhouette;

    public ItemDrop(gamepanel gp, int x, int y, Item item) {
        super(gp, x, y, 48, 48);
        this.itemData = item;
        this.startchasingdistant = 220;
        this.width = 48;
        this.height = 48;

        BufferedImage srcImg = (item != null && item.image != null)
        ? item.image
        : new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        BufferedImage[] frames = new BufferedImage[]{ srcImg };

        this.idlestate = new states.IdleState(this, frames);
        this.fallstate = new states.FallState(this, frames);
        this.scale = 2;
        this.showcollisionbox = false;
        this.changeState(fallstate);
        this.auraSilhouette = buildAuraSilhouette(srcImg, getRarityColor());
    }

    private BufferedImage buildAuraSilhouette(BufferedImage src, Color auraColor) {
        if (src == null || auraColor == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage sil = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int rgb = auraColor.getRGB() & 0x00FFFFFF;
        for (int py = 0; py < h; py++) {
            for (int px = 0; px < w; px++) {
                int argb = src.getRGB(px, py);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha > 20) {
                    sil.setRGB(px, py, (alpha << 24) | rgb);
                }
            }
        }
        return sil;
    }

    public Rarity.rarity getRarity() {
        if (itemData != null && itemData.rarestatus != null && itemData.rarestatus.rare != null) {
            return itemData.rarestatus.rare;
        }
        return Rarity.rarity.COMMON;
    }

    public Color getRarityColor() {
        return switch (getRarity()) {
            case COMMON -> new Color(215, 215, 215);
            case UNCOMMON -> new Color(85, 225, 105);
            case RARE -> new Color(75, 165, 255);
            case EPIC -> new Color(195, 95, 255);
            case LEGENDARY -> new Color(255, 180, 45);
            case MYTHIC -> new Color(255, 65, 95);
        };
    }

    public int getLightGlowRadius() {
        return switch (getRarity()) {
            case COMMON -> 50;
            case UNCOMMON -> 58;
            case RARE -> 68;
            case EPIC -> 80;
            case LEGENDARY -> 95;
            case MYTHIC -> 112;
        };
    }

    public float getGlowIntensity() {
        return switch (getRarity()) {
            case COMMON -> 0.55f;
            case UNCOMMON -> 0.65f;
            case RARE -> 0.75f;
            case EPIC -> 0.85f;
            case LEGENDARY -> 0.92f;
            case MYTHIC -> 1.0f;
        };
    }

    public int getVisualCenterX() {
        return this.x + 24;
    }

    public int getVisualCenterY() {
        int cbH = (this.collisionbox != null) ? this.collisionbox.height : 0;
        return this.y - cbH + 24;
    }

    @Override
    public void update() {
        super.update();
        auraPhase += 0.08f;
        if (pickupDelay > 0) {
            pickupDelay--;
            return;
        }
        if (gp.smg.currentstate instanceof PlayState ps && pickupDelay <= 0) {
            Playertest p = ps.player;

            if (p.inventory.shouldAutoCollect(itemData)) {
                this.chasePlayer(p);
                this.collectFuct(p);
            }
        }
    }

    @Override
    public void collectFuct(Playertest p) {
        if (this.collisionbox.intersects(p.collisionbox)) {
            if (p.inventory.addItem(itemData)) {
                gp.playSound(SoundURL.ITEM_PICKUP);
                remove();
            }
        }
    }

    public void remove() {
        if (gp.smg.currentstate instanceof PlayState ps) {
            ps.enemyList.remove(this);
        }
    }

    @Override
    public void draw(Graphics g) {
        int drawX = this.x - gp.cameraX;
        int drawY = this.y - gp.cameraY - this.collisionbox.height;
        int cx = drawX + 24;
        int cy = drawY + 24;

        Graphics2D g2d = (Graphics2D) g;
        Composite oldComp = g2d.getComposite();
        Object oldHint = g2d.getRenderingHint(RenderingHints.KEY_INTERPOLATION);

        Color auraColor = getRarityColor();
        Rarity.rarity r = getRarity();
        float pulse = 0.5f + 0.5f * (float) Math.sin(auraPhase);

        float glowRadius = switch (r) {
            case COMMON -> 24f + pulse * 3f;
            case UNCOMMON -> 27f + pulse * 4f;
            case RARE -> 30f + pulse * 5f;
            case EPIC -> 34f + pulse * 6f;
            case LEGENDARY -> 38f + pulse * 7f;
            case MYTHIC -> 42f + pulse * 8f;
        };
        float centerAlpha = (r == Rarity.rarity.COMMON ? 0.24f : 0.36f) + pulse * 0.14f;
        Color innerC = new Color(auraColor.getRed(), auraColor.getGreen(), auraColor.getBlue(),
        Math.min(255, (int) (centerAlpha * 255)));
        Color midC = new Color(auraColor.getRed(), auraColor.getGreen(), auraColor.getBlue(),
        Math.min(255, (int) (centerAlpha * 110)));
        Color outerC = new Color(auraColor.getRed(), auraColor.getGreen(), auraColor.getBlue(), 0);

        g2d.setPaint(new RadialGradientPaint(cx, cy, glowRadius,
        new float[]{ 0.0f, 0.5f, 1.0f },
        new Color[]{ innerC, midC, outerC }));
        g2d.fillOval((int) (cx - glowRadius), (int) (cy - glowRadius),
        (int) (glowRadius * 2), (int) (glowRadius * 2));

        if (auraSilhouette != null) {
            float silAlpha = (r == Rarity.rarity.COMMON ? 0.35f : 0.55f) + pulse * 0.22f;
            int expand = (r == Rarity.rarity.LEGENDARY || r == Rarity.rarity.MYTHIC) ? 6 : 4;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(0.85f, silAlpha)));
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int sx = drawX - expand / 2;
            int sy = drawY - expand / 2;
            int sw = 48 + expand;
            int sh = 48 + expand;
            g2d.drawImage(auraSilhouette, sx, sy, sw, sh, null);

            if (r.ordinal() >= Rarity.rarity.RARE.ordinal()) {
                int offset = (r.ordinal() >= Rarity.rarity.EPIC.ordinal()) ? 2 : 1;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f + pulse * 0.15f));
                g2d.drawImage(auraSilhouette, drawX - offset, drawY, 48, 48, null);
                g2d.drawImage(auraSilhouette, drawX + offset, drawY, 48, 48, null);
                g2d.drawImage(auraSilhouette, drawX, drawY - offset, 48, 48, null);
                g2d.drawImage(auraSilhouette, drawX, drawY + offset, 48, 48, null);
            }
        }

        if (r.ordinal() >= Rarity.rarity.EPIC.ordinal()) {
            int beamW = (r == Rarity.rarity.MYTHIC) ? 14 : 10;
            int beamH = (r == Rarity.rarity.MYTHIC) ? 46 : (r == Rarity.rarity.LEGENDARY ? 38 : 28);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f + pulse * 0.12f));
            g2d.setPaint(new java.awt.GradientPaint(
            cx, cy, new Color(auraColor.getRed(), auraColor.getGreen(), auraColor.getBlue(), 180),
            cx, cy - beamH, new Color(auraColor.getRed(), auraColor.getGreen(), auraColor.getBlue(), 0)));
            g2d.fillRect(cx - beamW / 2, cy - beamH, beamW, beamH);
        }

        g2d.setComposite(oldComp);
        if (oldHint != null) {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }

        g.drawImage(this.currentstate.getCurrentFrame(), drawX, drawY, 48, 48, null);
    }
}
