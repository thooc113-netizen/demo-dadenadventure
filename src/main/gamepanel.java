package main;

import entities.*;

import javax.imageio.ImageIO;
import javax.swing.*;

import GameStates.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class gamepanel extends JPanel implements Runnable {
    public final int height = 720;
    public final int width = 1280;
    public KeyHandler keyHandler = new KeyHandler();
    public StateManager smg = new StateManager(this);
    public int cameraX;
    public int cameraY;
    public int shaketimer = 0;
    public int cameraShakeX = 0;
    public int cameraShakeY = 0;
    public int cameraShakeIntensity = 4;

    public gamepanel() {
        this.setPreferredSize(new Dimension(width, height));
        this.setDoubleBuffered(true);
        this.setBackground(Color.black);
        this.addKeyListener(keyHandler);
        setFocusable(true);
        cameraX = ((PlayState) smg.currentstate).player.x - (width / 2)+100;
        cameraY = ((PlayState) smg.currentstate).player.y - (height / 5) * 3-100;
    }
    
    public void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        super.paintComponent(g2d);
        smg.draw(g2d);
    }

    boolean isrunning = false;

    public void update() {
        smg.update();
    int currentcameraX = ((PlayState) smg.currentstate).player.x - (width / 2) + 80;
    int currentcameraY = ((PlayState) smg.currentstate).player.y - (height / 5) * 3 - 50;
    int horizentalcameratracingspeed = (currentcameraX - cameraX)/10;
    int verticalcameratracingspeed = (currentcameraY - cameraY)/10;
    
        cameraX = cameraX + horizentalcameratracingspeed;
        cameraY = cameraY + verticalcameratracingspeed;
        if (shaketimer > 0) {
        cameraX += (int)(Math.random() * (2*cameraShakeIntensity)) - cameraShakeIntensity;
        cameraY += (int)(Math.random() * (2*cameraShakeIntensity)) - cameraShakeIntensity;
        shaketimer--;
    }
    }


    @Override
    public void run() {
        double timePerFrame = 1000000000.0 / 60.0; // 60 FPS
        long lastTime = System.nanoTime();
        long currentTime;

        while (true) {
            currentTime = System.nanoTime();
            
            if (currentTime - lastTime >= timePerFrame) {
                update();
                repaint();
                lastTime = currentTime; 
            } else {
                long timeToSleep = (long) ((timePerFrame - (currentTime - lastTime)) / 1000000);
                if (timeToSleep > 0) {
                    try {
                        Thread.sleep(timeToSleep);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}