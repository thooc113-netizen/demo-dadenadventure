package entities;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.image.BufferedImage;

import GameStates.PlayState;
import main.gamepanel;

public class Soul extends Particle {
    public Playertest owner;
    public boolean prereleasestatus;
    private boolean wasSoulReleased = false;
    private static final Color[] SOUL_LUT = {
        new Color (0 , 0 , 0),
        new Color(10 ,10 , 10),
        new Color(200, 20, 40),
        new Color(235, 40, 70),
        new Color(245, 90, 50),
        new Color(255, 140, 40),
        new Color(255, 170, 50),
        new Color(255, 200, 80),
        new Color(220, 235, 150),
        new Color(160, 235, 200),
        new Color(100, 235, 255),
        new Color(180, 245, 255)
    };
    public Color innerCoreColor = new Color(255, 255, 255);

    public double springStrength = 0.2;
    public double damping = 0.3;
    public double shoulderOffsetX = 42.0;
    public double shoulderOffsetY = -55.0;
    public double lissajousAmpX = 30.0;
    public double lissajousAmpY = 14.0;
    public double orbitSpeed = 0.045;
    private double orbitTick = 0.0;

    public int maxCoreSize = 24;
    public int minCoreSize = 8;
    public float outerAuraScale = 2.6f;
    public float midRingScale = 1.0f;
    public float innerCoreScale = 0.90f;

    public int trailLength = 15;
    public final double[] trailX;
    public final double[] trailY;

    public int maxLightRadius = 320;
    public int minLightRadius = 75;
    public double pulseRadius = 0.0;
    public double maxPulseRadius = 95.0;
    public double pulseDecay = 0.88;
    private double heartBeatPhase = 0.0;

    private int castTimer = 0;
    private Color castOverrideColor = null;
    private BufferedImage trailBuffer;
    SoulAtk soulatk;

    public enum State{
        NORMAL, LIGHTBARRET
    }
    public State state;

    public State getSoulState() {
        return this.state;
    }

    public void activateLightBarret() {
        this.state = State.LIGHTBARRET;
        if (this.soulatk != null) {
            this.soulatk.tickphase = 120;
        }
    }
    public Soul(Playertest owner, gamepanel gp) {
        super(owner.centerX, owner.centerY - 50, 0, 0, Integer.MAX_VALUE, new Color(100, 235, 255), gp);
        this.owner = owner;
        this.gravity = false;
        this.collision = false;
        this.lit = true;
        this.type = particletype.OVAL;
        this.state = State.NORMAL;
        this.absorbRadius = 30;
        soulatk = new SoulAtk(this , owner);

        this.trailX = new double[trailLength];
        this.trailY = new double[trailLength];
        for (int i = 0; i < trailLength; i++) {
            trailX[i] = this.x;
            trailY[i] = this.y;
        }
        this.trailBuffer = new BufferedImage(gp.width, gp.height, BufferedImage.TYPE_INT_ARGB);
    }

    public double getEnergyRatio() {
        if (owner == null || owner.stats.maxsoulEnergy <= 0)
        return 0.0;
        return Math.max(0.0, Math.min(1.0, owner.stats.soulEnergy / owner.stats.maxsoulEnergy));
    }

    public int getCurrentRawLightRadius() {
        double ratio = getEnergyRatio();
        double baseRadius = minLightRadius + (maxLightRadius - minLightRadius) * ratio;
        double breathAmp = (ratio < 0.25) ? 18.0 : 25.0;
        double breath = Math.sin(heartBeatPhase) * breathAmp;
        return Math.max(minLightRadius / 2, (int) Math.round(baseRadius + breath + pulseRadius));
    }

    @Override
    public void update() {
        if (owner == null || owner.smng == null || !owner.smng.isSoulReleaseUnlocked())
        return;
        updateCheckUsingSkill();
        if(this.state == State.LIGHTBARRET){
            soulatk.LightBarretUpdate();
            return;
        }
        boolean collapseTriggered = false;
        if (owner.SoulReleased && owner.stats.soulEnergy > 0 && owner.smng.equippedSlots != null) {
            for (int i = 0; i < owner.smng.equippedSlots.length; i++) {
                Skill.ActiveSkill sk = owner.smng.equippedSlots[i];
                if (sk != null && sk.id == 5 && owner.smng.isSlotKeyPressed(i)) {
                    owner.smng.clearSlotKey(i);
                    sk.cooldownTimer = Math.max
                    (sk.cooldownTimer, 20);
                    owner.SoulReleased = false;
                    soulCollapse();
                    collapseTriggered = true;
                    break;
                }
            }
        }
        prereleasestatus = collapseTriggered;

        if (owner.SoulReleased) {
            if (!wasSoulReleased && owner.Soulaccumulate <= 0) {
                owner.Soulaccumulate = owner.stats.maxsoulEnergy;
            }
            if (owner.Soulaccumulate > 0) {
                soulRelease();
            }
            owner.Soulaccumulate = 0;
            if (owner.stats.soulDecayRate > 0) {
                owner.stats.soulEnergy = Math.max(0.0, owner.stats.soulEnergy - owner.stats.soulDecayRate);
            }
        }
        else {
            owner.Soulaccumulate += owner.stats.soulEnergy;
            owner.stats.soulEnergy = 0;
        }
        wasSoulReleased = owner.SoulReleased;

        double ratio = getEnergyRatio();

        double beatSpeed = (ratio > 0.70) ? 0.08 : (ratio > 0.25 ? 0.16 : 0.42);
        heartBeatPhase += beatSpeed;
        if (heartBeatPhase > Math.PI * 2)
        heartBeatPhase -= Math.PI * 2;

        updateDynamicColor(ratio);

        double pulseBoost = (pulseRadius / maxPulseRadius) * 10.0;
        this.particlesize = (int) Math.round(minCoreSize + (maxCoreSize - minCoreSize) * ratio + pulseBoost);
        this.lightradius = Math.max(1, getCurrentRawLightRadius() / Map.Map.LIGHT_SCALE);

        double targetX, targetY;
        double currentSpring = springStrength;

        if (castTimer > 0) {
            castTimer--;
            targetX = owner.centerX + (owner.facingleft ? -75 : 75);
            targetY = owner.centerY - 25;
            currentSpring = 0.28;
        } else {
            castOverrideColor = null;
            orbitTick += orbitSpeed;

            double behindOffset = owner.facingleft ? shoulderOffsetX : -shoulderOffsetX;
            double orbitX = Math.cos(orbitTick) * lissajousAmpX;
            double orbitY = Math.sin(orbitTick * 2.0) * lissajousAmpY;

            targetX = owner.centerX + behindOffset + orbitX;
            targetY = owner.centerY + shoulderOffsetY + orbitY;

            if (ratio < 0.25) {
                targetX += (Math.random() - 0.5) * 6.0;
                targetY += (Math.random() - 0.5) * 6.0;
            }
        }

        this.vx = (this.vx + (targetX - this.x) * currentSpring) * damping;
        this.vy = (this.vy + (targetY - this.y) * currentSpring) * damping;
        this.x += this.vx;
        this.y += this.vy;

        if (pulseRadius > 0.5) {
            pulseRadius *= pulseDecay;
        } else {
            pulseRadius = 0.0;
        }

        if (ratio > 0.70 && Math.random() < 0.18 && gp.smg.currentstate instanceof PlayState ps) {
            double px = this.x + (Math.random() - 0.5) * this.particlesize;
            double py = this.y + (Math.random() - 0.5) * this.particlesize;
            Particle ember = new Particle(px, py, (Math.random() - 0.5) * 0.8 - vx/4, -Math.random() * 3 - 0.5 +- vy/4,
            55 + (int) (Math.random() * 15), this.color, gp);
            ember.gravity = false;
            ember.lit = true;
            ember.exception = true;
            ember.particlesize = 4;
            ember.type = particletype.SPARK;
            ps.particlelist.add(ember);
        }
        for (int i = trailLength - 1; i > 0; i--) {
            trailX[i] = trailX[i - 1];
            trailY[i] = trailY[i - 1];
        }
        trailX[0] = this.x;
        trailY[0] = this.y;
    }

    public void soulCollapse(){
        int fragmentCount = Math.max(100 + (int)(Math.random()*12),  60);
        gp.playSound(SoundURL.SOUL_COLLAPSE);

        for (int i = 0; i < fragmentCount; i++) {
            double angle = (Math.PI * 2 * i / fragmentCount) + (Math.random() - 0.5) * 0.4;
            double burstSpeed = 5.0 + Math.random() * 25.5;
            double vx = Math.cos(angle) * burstSpeed;
            double vy = -Math.abs(Math.sin(angle) * burstSpeed - 1.5) - 5;

            Particle frag = new Particle(this.x, this.y, vx, vy, 180+40, Color.WHITE, gp);
            frag.gravity = false;
            frag.collision = true;
            frag.lit = true;
            frag.collapse = true;
            frag.lightradius = 4 + (int) (Math.random() * 4);
            frag.particlesize = 2;
            frag.type = particletype.SPARK;
            ((PlayState)gp.smg.currentstate).particlelist.add(frag);
        }
    }
    public void updateCheckUsingSkill(){
        if(owner.gp.keyHandler.soulbarret){
            state = State.LIGHTBARRET;
            owner.gp.keyHandler.soulbarret = false;
        }
    }

    public void soulRelease(){
        if(gp.smg.currentstate instanceof PlayState)
        spawnSoulFragments(owner.centerX , owner.centerY , (PlayState)gp.smg.currentstate , owner.Soulaccumulate);
    }

    private void updateDynamicColor(double ratio) {
        if (castOverrideColor != null && castTimer > 0) {
            this.color = castOverrideColor;
            return;
        }

        int idx = (int) (ratio * (SOUL_LUT.length - 1));

        idx = Math.max(0, Math.min(SOUL_LUT.length - 1, idx));

        this.color = SOUL_LUT[idx];
    }

    public void onAbsorbFragment(double energyAmount) {
        if (owner != null) {
            owner.stats.soulEnergy = Math.min(owner.stats.maxsoulEnergy, owner.stats.soulEnergy + energyAmount);
            gp.playSound(SoundURL.ENERGY_COLLECT);
        }
        this.pulseRadius = Math.min(maxPulseRadius, this.pulseRadius + 18.0);

        if (gp.smg.currentstate instanceof PlayState ps) {
            for (int i = 0; i < 6; i++) {
                double angle = Math.random() * Math.PI * 2;
                double speed = 2.0 + Math.random() * 3.0;
                Particle burst = new Particle(this.x, this.y,
                Math.cos(angle) * speed, Math.sin(angle) * speed,
                12 + (int) (Math.random() * 8), innerCoreColor, gp);
                burst.gravity = false;
                burst.type = particletype.BLOCK;
                burst.particlesize = 4;
                burst.trailLength = 1;
                ps.particlelist.add(burst);
            }
        }
    }

    public boolean consumeAndLunge(double energyCost, int durationTicks, Color skillColor) {
        if (owner == null || owner.stats.soulEnergy < energyCost) {
            this.pulseRadius = 15.0;
            return false;
        }
        owner.stats.soulEnergy = Math.max(0.0, owner.stats.soulEnergy - energyCost);
        this.castTimer = durationTicks;
        this.castOverrideColor = skillColor;
        this.pulseRadius = Math.min(maxPulseRadius, this.pulseRadius + 35.0);
        return true;
    }
    public void spawnSoulFragments(double spawnX, double spawnY,PlayState ps , double ammount){
        int fragmentCount = Math.max(200 + (int)(Math.random()*12),  100);
        double totalEnergyToRestore = ammount;
        double energyPerFragment = totalEnergyToRestore / fragmentCount;

        for (int i = 0; i < fragmentCount; i++) {
            double angle = (Math.PI * 2 * i / fragmentCount) + (Math.random() - 0.5) * 0.4;
            double burstSpeed = 13 + Math.random() * 37.5;
            double vx = Math.cos(angle) * burstSpeed;
            double vy = Math.sin(angle) * burstSpeed;

            Particle frag = new Particle(spawnX, spawnY, vx, vy, 180000, Color.WHITE, gp);
            frag.gravity = false;
            frag.collision = true;
            frag.lit = true;
            frag.lightradius = 4 + (int) (Math.random() * 4);
            frag.particlesize = 2;
            frag.type = particletype.SPARK;

            frag.targetSoul = this;
            frag.trailLength = 10;
            frag.burstPhaseTicks = 128 + (int) (Math.random() * 8);
            frag.homingStrength = 0.85 + Math.random() * 0.35;
            frag.vortexTangentFactor = ((i) % 2 == 0 ? 1 : -1) * 0.55;
            frag.soulValue = energyPerFragment;
            ps.particlelist.add(frag);
        }
    }

    public void spawnSoulFragments(double spawnX, double spawnY, int monsterLevel, PlayState ps) {
        int fragmentCount = Math.min(30 + (int)(Math.random()*12), 12 + (monsterLevel / 2));
        double totalEnergyToRestore = 12.0 + Math.min(25.0, monsterLevel * 0.8);
        double energyPerFragment = totalEnergyToRestore / fragmentCount;

        for (int i = 0; i < fragmentCount; i++) {
            double angle = (Math.PI * 2 * i / fragmentCount) + (Math.random() - 0.5) * 0.4;
            double burstSpeed = 12.0 + Math.random() * 17.5;
            double vx = Math.cos(angle) * burstSpeed;
            double vy = Math.sin(angle) * burstSpeed - 1.5;

            Particle frag = new Particle(spawnX, spawnY, vx, vy, 1800, Color.WHITE, gp);
            frag.gravity = false;
            frag.collision = true;
            frag.lit = true;
            frag.lightradius = 4 + (int) (Math.random() * 4);
            frag.particlesize = 2;
            frag.type = particletype.SPARK;

            frag.targetSoul = this;
            frag.trailLength = 4;
            frag.burstPhaseTicks = 128 + (int) (Math.random() * 8);
            frag.homingStrength = 0.85 + Math.random() * 0.35;
            frag.vortexTangentFactor = (i % 2 == 0 ? 1 : -1) * (0.05 + Math.random() * 0.15);
            frag.soulValue = energyPerFragment;

            ps.particlelist.add(frag);
        }
    }

    @Override
    public void draw(Graphics g) {
        if (owner == null || owner.smng == null || !owner.smng.isSoulReleaseUnlocked())
        return;
        Graphics2D g2d = (Graphics2D) g;
        Composite oldComp = g2d.getComposite();
        Stroke oldStroke = g2d.getStroke();
        Object oldAA = g2d.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int screenX = (int) Math.round(this.x) - gp.cameraX;
        int screenY = (int) Math.round(this.y) - gp.cameraY;

        Graphics2D gBuf = trailBuffer.createGraphics();
        gBuf.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        gBuf.setComposite(AlphaComposite.Clear);
        gBuf.fillRect(0, 0, gp.width, gp.height);

        gBuf.setComposite(AlphaComposite.Src);

        for (int i = trailLength - 2; i >= 0; i--) {
            float ratio = 1.0f - ((float) i / trailLength);

            int alpha = (int) (ratio * 255 * 0.45f);
            float strokeW = Math.max(1.0f, this.particlesize * 0.45f * ratio);

            int x1 = (int) Math.round(trailX[i]) - gp.cameraX;
            int y1 = (int) Math.round(trailY[i]) - gp.cameraY;
            int x2 = (int) Math.round(trailX[i + 1]) - gp.cameraX;
            int y2 = (int) Math.round(trailY[i + 1]) - gp.cameraY;

            gBuf.setColor(new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), alpha));
            gBuf.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            gBuf.drawLine(x1, y1, x2, y2);
        }
        gBuf.dispose();

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        g2d.drawImage(trailBuffer, 0, 0, null);

        double breathScale = 1.0 + 0.12 * Math.sin(heartBeatPhase);
        int coreSize = (int) Math.round(this.particlesize * breathScale);

        int outerRadius = Math.max(4, (int) (coreSize * outerAuraScale / 2));
        int midRadius = Math.max(3, (int) (coreSize * midRingScale / 2));
        int innerRadius = Math.max(2, (int) (coreSize * innerCoreScale / 2));

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        float[] dist = { 0.0f, 0.55f, 1.0f };
        Color[] auraColors = {
            new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), 150),
            new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), 55),
            new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), 0)
        };
        RadialGradientPaint auraPaint = new RadialGradientPaint(screenX, screenY, outerRadius, dist, auraColors);
        java.awt.Paint oldPaint = g2d.getPaint();
        g2d.setPaint(auraPaint);
        g2d.fillOval(screenX - outerRadius, screenY - outerRadius, outerRadius * 2, outerRadius * 2);
        g2d.setPaint(oldPaint);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.80f));
        g2d.setColor(this.color.brighter());
        g2d.fillOval(screenX - midRadius, screenY - midRadius, midRadius * 2, midRadius * 2);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.98f));
        g2d.setColor(innerCoreColor);
        g2d.fillOval(screenX - innerRadius, screenY - innerRadius, innerRadius * 2, innerRadius * 2);

        g2d.setComposite(oldComp);
        g2d.setStroke(oldStroke);
        if (oldAA != null) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }
}
