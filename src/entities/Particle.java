package entities;

import java.awt.Color;
import java.awt.Graphics;
import main.gamepanel;

public class Particle {
    public double x;
    public double y;
    double vx, vy;
    public int life;
    int maxLife;
    public Color color;
    gamepanel gp;
    public boolean gravity = true;

    public Particle(double x, double y, double vx, double vy, int life, Color color, gamepanel gp) {
        this.x = x; 
        this.y = y;
        this.vx = vx; 
        this.vy = vy;
        this.life = life; 
        this.maxLife = life;
        this.color = color;
        this.gp = gp;
    }

    public void update() {
        x += vx; 
        y += vy; 
        if(gravity)
        vy += 0.5; 
        life--;
    }

    public void draw(Graphics g) {
        if (life <= 0) return;
        
        g.setColor(color);
        
        int size = Math.max(1, (int) (6 * ((double) life / maxLife))); 
        
        g.fillRect((int)x - gp.cameraX, (int)y - gp.cameraY, size, size);
    }
}