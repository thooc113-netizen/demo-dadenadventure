package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import GameStates.PlayState;
import main.gamepanel;

public class NecroBall extends Projectile {

    public NecroBall(int x, int y, int width, int height, double speed, boolean facingleft, BufferedImage[] frames, Entity owner, gamepanel gp) {
        super(x, y, width, height, speed, facingleft, frames, owner, gp);
        this.dmgmulti = 120; 
        this.pierce = 3;    
        this.color = Color.MAGENTA;
        if (owner instanceof Playertest player && player.smng != null) {
            Skill.ActiveSkill skill = player.smng.skillDatabase.get(2);
            dmgmulti = skill.syncedDmgPercent;
            pierce = skill.syncedPierce;
        }
    }

    @Override
    public void update() {
        super.update(); 
        if (Math.abs(vx) < 25) {
            vx *= 1.01; 
        }

        if (active && gp.smg.currentstate instanceof PlayState) {
            PlayState ps = (PlayState) gp.smg.currentstate;
            for (int i = 0; i < 2; i++) {
                double px = this.x + this.width / 2 + (Math.random() * 30 - 15);
                double py = this.y + this.height / 2 + (Math.random() * 40 - 20);
                double pvx = (facingleft ? 2 : -2) + (Math.random() * 2 - 1);
                double pvy = (Math.random() * 4 - 1);
                
                
                Color c = (i % 2 == 0) ? new Color(160, 32, 240) : Color.DARK_GRAY;
                Particle p = new Particle(px, py, pvx, pvy, 60, c, gp);
                p.gravity = false;
                p.collision = true;
                ps.particlelist.add(p);
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        if (frames == null || !active) return;
        Graphics2D g2d = (Graphics2D) g;
        BufferedImage img = frames[frameIndex];
        int screenX = (int) x - gp.cameraX;
        int screenY = (int) y - gp.cameraY;

        for (int i = 1; i <= 3; i++) {
            float alpha = 0.4f - (i * 0.1f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            int trailX = screenX - (int)(vx * i * 1.5);
            
            if (facingleft) g2d.drawImage(img, trailX + width, screenY, -width, height, null);
            else g2d.drawImage(img, trailX, screenY, width, height, null);
        }

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        if (facingleft) g2d.drawImage(img, screenX + width, screenY, -width, height, null);
        else g2d.drawImage(img, screenX, screenY, width, height, null);
    }

    @Override
    public void onHit(Entity target) {
        super.onHit(target);
        
        target.generateSparkPartical(30, target.centerX, target.centerY, this.facingleft, 15, false);
        gp.shaketimer = 5;
    }
}