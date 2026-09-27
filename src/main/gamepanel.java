package main;

import entities.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class gamepanel extends JPanel implements Runnable {
    final int height = 720;
    final int width = 1280;
    boolean moveup;
    boolean movedown;
    boolean moveleft;
    boolean moveright;
    public KeyHandler keyHandler = new KeyHandler();
    public ArrayList<VFXDraw> vfxlist = new ArrayList<>();
    BufferedImage background1;

    public Playertest player = new Playertest(this, 200, 500, 200, 200);
    public void loadBackGround(){
        try {
            background1 = ImageIO.read(getClass().getResourceAsStream("/windrise-background.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public gamepanel() {
        this.setPreferredSize(new Dimension(width, height));
        this.setDoubleBuffered(true);
        this.setBackground(Color.black);
        this.addKeyListener(keyHandler);
        setFocusable(true);
        loadBackGround();
    }
    
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background1 , 0 , 0 , width , height  , null);
        for (VFXDraw vfx : vfxlist) {
            vfx.draw(g);
        }
        player.draw(g);
    }

    boolean isrunning = false;

    public void update() {
        player.update();

        for (int i = vfxlist.size() - 1; i >= 0; i--) {
            if (vfxlist.get(i).isfinished == true) {
                vfxlist.remove(i);
            } else {
                vfxlist.get(i).update();
            }
        }
    }

    @Override
    public void run() {
        long lasttime = System.nanoTime();
        long fps = 60;
        long currenttime;
        double Timeperframe = 1000000000 / fps;
        while (true) {
            currenttime = System.nanoTime();
            if (currenttime - lasttime >= Timeperframe) {
                update();
                repaint();
                lasttime = lasttime + (long) Timeperframe;
            }

        }

    }
}