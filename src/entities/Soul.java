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
    private int barrageCooldown;
    private static final Color[] SOUL_LUT = {
            new Color (0 , 0 , 0),
            new Color(10 ,10 , 10),
            new Color(200, 20, 40), // 0: Hấp hối (Đỏ thẫm)
            new Color(235, 40, 70), // 1: Nguy kịch (Đỏ hồng)
            new Color(245, 90, 50), // 2: Báo động (Đỏ cam)
            new Color(255, 140, 40), // 3: Cạn kiệt (Cam)
            new Color(255, 170, 50), // 4: Bình thường (Vàng cam)
            new Color(255, 200, 80), // 5: Ổn định (Vàng)
            new Color(220, 235, 150), // 6: Dồi dào (Vàng lục)
            new Color(160, 235, 200), // 7: Khỏe mạnh (Xanh ngọc)
            new Color(100, 235, 255), // 8: Đầy năng lượng (Xanh thiên thanh)
            new Color(180, 245, 255) // 9: Cực đại (Sáng rực rỡ)
    };
    public Color innerCoreColor = new Color(255, 255, 255); // Tâm trắng tinh khiết

    public double springStrength = 0.2; // Độ cứng lò xo kéo Soul về vị trí mục tiêu
    public double damping = 0.3; // Lực cản giảm chấn (tránh rung lắc quá đà)
    public double shoulderOffsetX = 42.0; // Khoảng cách lơ lửng phía sau vai nhân vật
    public double shoulderOffsetY = -55.0; // Độ cao so với tâm nhân vật (centerY)
    public double lissajousAmpX = 30.0; // Biên độ lượn ngang (hình vô cực)
    public double lissajousAmpY = 14.0; // Biên độ lượn dọc (hình vô cực)
    public double orbitSpeed = 0.045; // Tốc độ bay lượn trên quỹ đạo
    private double orbitTick = 0.0;

    public int maxCoreSize = 24; // Kích thước lõi khi đầy 100% Soul Energy
    public int minCoreSize = 8; // Kích thước lõi khi cạn Soul Energy
    public float outerAuraScale = 2.6f; // Tỷ lệ bán kính lớp hào quang mờ ngoài cùng
    public float midRingScale = 1.0f; // Tỷ lệ bán kính lớp năng lượng trung gian
    public float innerCoreScale = 0.90f; // Tỷ lệ bán kính nhân trắng đặc ở tâm

    public int trailLength = 15; // Độ dài vệt đuôi sao băng khi di chuyển nhanh
    public final double[] trailX;
    public final double[] trailY;

    public int maxLightRadius = 320; // Bán kính đục lỗ sáng tối đa trên Lightmap
    public int minLightRadius = 180; // Bán kính đục lỗ sáng tối thiểu khi cạn kiệt
    public double pulseRadius = 0.0; // Độ phình sáng tức thời khi vừa hút mảnh hồn
    public double maxPulseRadius = 95.0; // Giới hạn phình sáng tối đa
    public double pulseDecay = 0.88; // Tốc độ xẹp về bình thường sau khi phình
    private double heartBeatPhase = 0.0;

    private int castTimer = 0;
    private Color castOverrideColor = null;
    private BufferedImage trailBuffer;
    SoulAtk soulatk;
    
    public enum State{
        NORMAL, LIGHTBARRET
    }
    State state;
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
        if (!owner.SoulReleased) return minLightRadius;
        double ratio = getEnergyRatio();
        double baseRadius = minLightRadius + (maxLightRadius - minLightRadius) * ratio;
        double breathAmp = (ratio < 0.25) ? 18.0 : 25.0;
        double breath = Math.sin(heartBeatPhase) * breathAmp;
        return Math.max(minLightRadius / 2, (int) Math.round(baseRadius + breath + pulseRadius));
    }

    @Override
    public void update() {
        if (owner == null || !owner.isAlive()) return;
        if (barrageCooldown > 0) barrageCooldown--;
        updateCheckUsingSkill();
        if(this.state == State.LIGHTBARRET){
            soulatk.LightBarretUpdate();
            return;
        }
        if (owner.gp.keyHandler.wannaturnsoulon && owner.SoulReleased) {
            owner.SoulReleased = false;
            owner.gp.keyHandler.wannaturnsoulon = false;
            soulCollapse();
        }
        // Energy is retained while stowed. No passive drain while learning/exploring.
        owner.Soulaccumulate = 0;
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
        gp.playSound(27);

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
    public void updateCheckUsingSkill() {
        if (!owner.gp.keyHandler.soulbarret) return;
        owner.gp.keyHandler.soulbarret = false;
        if (!owner.canStartSkill() || state != State.NORMAL) { owner.showCombatMessage("Finish your current action first"); return; }
        if (barrageCooldown > 0) { owner.showCombatMessage("Soul barrage is cooling down"); return; }
        if (!owner.SoulReleased) { owner.showCombatMessage("Release your Soul with R first"); return; }
        if (!soulatk.hasTarget()) { owner.showCombatMessage("No target in Soul barrage range"); return; }
        if (owner.stats.soulEnergy < 30) { owner.showCombatMessage("Soul barrage requires 30 Soul"); return; }
        owner.stats.soulEnergy -= 30;
        barrageCooldown = 480;
        state = State.LIGHTBARRET;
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
        if (owner == null || !owner.isAlive()) return;
        if (owner != null) {
            restoreEnergy(energyAmount);
            gp.playSound(26);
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

    
    public void restoreEnergy(double amount) {
        if (owner != null && owner.isAlive()) owner.stats.soulEnergy = Math.min(owner.stats.maxsoulEnergy,
                Math.max(0, owner.stats.soulEnergy + Math.max(0, amount)));
    }
    public void showCast(int durationTicks, Color skillColor) {
        castTimer = durationTicks;
        castOverrideColor = skillColor;
        pulseRadius = Math.min(maxPulseRadius, pulseRadius + 35);
    }
    public boolean consumeAndLunge(double energyCost, int durationTicks, Color skillColor) {
        if (owner == null || owner.stats.soulEnergy < energyCost) {
            this.pulseRadius = 15.0;
            return false;
        }
        owner.stats.soulEnergy = Math.max(0.0, owner.stats.soulEnergy - energyCost);
        showCast(durationTicks, skillColor);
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

            Particle frag = new Particle(spawnX, spawnY, vx, vy, 1800, Color.WHITE, gp);
            frag.gravity = false;
            frag.collision = true;
            frag.lit = true;
            frag.lightradius = 4 + (int) (Math.random() * 4);
            frag.particlesize = 2;
            frag.type = particletype.SPARK;

            frag.targetSoul = this;
            frag.burstPhaseTicks = 128 + (int) (Math.random() * 8);
            frag.homingStrength = 0.85 + Math.random() * 0.35;
            frag.vortexTangentFactor = (i % 2 == 0 ? 1 : -1) * (0.05 + Math.random() * 0.15);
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
        if (owner == null || !owner.SoulReleased) return;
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

        // Tính toán kích thước co giãn theo nhịp thở cho 3 tầng Core
        double breathScale = 1.0 + 0.12 * Math.sin(heartBeatPhase);
        int coreSize = (int) Math.round(this.particlesize * breathScale);

        int outerRadius = Math.max(4, (int) (coreSize * outerAuraScale / 2));
        int midRadius = Math.max(3, (int) (coreSize * midRingScale / 2));
        int innerRadius = Math.max(2, (int) (coreSize * innerCoreScale / 2));

        // 2. TẦNG 1: LỚP HÀO QUANG MỀM NGOÀI CÙNG (RADIAL SOFT GLOW)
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

        // 3. TẦNG 2: VÒNG NĂNG LƯỢNG TRUNG GIAN (MID CORONA)
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.80f));
        g2d.setColor(this.color.brighter());
        g2d.fillOval(screenX - midRadius, screenY - midRadius, midRadius * 2, midRadius * 2);

        // 4. TẦNG 3: NHÂN TRẮNG TINH KHIẾT Ở TÂM (PURE WHITE CORE)
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.98f));
        g2d.setColor(innerCoreColor);
        g2d.fillOval(screenX - innerRadius, screenY - innerRadius, innerRadius * 2, innerRadius * 2);

        // Khôi phục trạng thái Graphics2D
        g2d.setComposite(oldComp);
        g2d.setStroke(oldStroke);
        if (oldAA != null) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }
}