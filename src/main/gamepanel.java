package main;

import entities.*;
import font.Fonts;
import items.ItemRegistry;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.swing.*;

import GameStates.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class gamepanel extends JPanel implements Runnable {
    public final int height = 720;
    public final int width = 1280;
    public KeyHandler keyHandler = new KeyHandler(this);
    public MouseHandler mouseHandler = new MouseHandler();
    public StateManager smg;
    public int cameraX;
    public int cameraY;
    public int shaketimer = 0;
    public int cameraShakeX = 0;
    public int cameraShakeY = 0;
    public int cameraShakeIntensity = 4;
    public boolean shakehorizontally;
    public boolean shakevertically;
    public SoundURL soundsource = new SoundURL();
    public Clip[] clipCache = new Clip[soundsource.soundURL.length];

    public gamepanel() { this(true); }

    /** Audio can be disabled for headless integration checks. */
    public gamepanel(boolean audioEnabled) {
        if (audioEnabled) preloadSounds();
        Fonts f = new Fonts();
        f.loadFonts();
        ItemRegistry.loadData();
        Currency.preloadImages();
        smg = new StateManager(this);
        this.setPreferredSize(new Dimension(width, height));
        this.setDoubleBuffered(true);
        this.setBackground(Color.black);
        this.addKeyListener(keyHandler);
        setFocusable(true);
        this.addMouseListener(mouseHandler);
        this.addMouseMotionListener(mouseHandler);
        this.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent event) {
                synchronized (gamepanel.this) {
                    keyHandler.focusLost();
                    mouseHandler.mouseClicked = false;
                    if (smg.currentstate == smg.playstate) smg.changeState(smg.menuState);
                }
            }
        });
        cameraX = ((PlayState) smg.playstate).player.x - (width / 2) + 100;
        cameraY = ((PlayState) smg.playstate).player.y - (height / 5) * 3 - 100;
    }

    public synchronized void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        super.paintComponent(g2d);
        smg.draw(g2d);
    }

    boolean isrunning = false;

    public synchronized void update() {
        keyHandler.processPending();
        smg.update();
        if (smg.currentstate instanceof PlayState) {
            cameraShakeIntensity = ((PlayState) smg.currentstate).player.currentstate.shakeintensity;
            int currentcameraX = ((PlayState) smg.currentstate).player.x - (width / 2) + 80;
            int currentcameraY = ((PlayState) smg.currentstate).player.y - (height / 10) * 8 - 50;
            int horizentalcameratracingspeed = (currentcameraX - cameraX) / 10;
            int verticalcameratracingspeed = (currentcameraY - cameraY) / 10;

            cameraX = cameraX + horizentalcameratracingspeed;
            cameraY = cameraY + verticalcameratracingspeed;
            if (shaketimer > 0) {
                if (shakehorizontally)
                    cameraX += (int) (Math.random() * (2 * cameraShakeIntensity)) - cameraShakeIntensity;
                if (shakevertically)
                    cameraY += (int) (Math.random() * (2 * cameraShakeIntensity)) - cameraShakeIntensity;
                shaketimer--;
            }
            if (shaketimer == 0) {
                shakehorizontally = false;
                shakevertically = false;
            }
        }
    }
    public void preloadSounds() {
        for (int i = 0; i < soundsource.soundURL.length; i++) {
            if (soundsource.soundURL[i] != null) {
                try {
                    AudioInputStream ais = AudioSystem.getAudioInputStream(soundsource.soundURL[i]);
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    clipCache[i] = clip;
                } catch (Exception e) {
                    System.err.println("[SFX] Loi load slot " + i + ": " + soundsource.soundURL[i]);
                    e.printStackTrace();
                }
            } else if (i <= 61 && i != 44) {
                System.err.println("[SFX] Khong tim thay file .wav cho slot " + i + " (hay Clean/Rebuild Java Workspace trong VS Code)");
            }
        }
    }

    public void playSound(int i) {
    if (i < 0 || i >= clipCache.length || clipCache[i] == null) return;
    
    Clip clip = clipCache[i];
    if (clip.isRunning()) {
        clip.stop();
    }
    clip.flush();
    clip.setFramePosition(0);
    clip.start();
}

    @Override
    public void run() {
        double timePerFrame = 1000000000.0 / 60.0; // 60 FPS
        long lastTime = System.nanoTime();
        long currentTime;
        int frames = 0;
        long lastFPSCheck = System.nanoTime();

        while (true) {
            currentTime = System.nanoTime();

            if (currentTime - lastTime >= timePerFrame) {
                
                
                update();
                repaint();
                lastTime = currentTime;
                frames++;
                long timePassedNanos = System.nanoTime() - lastFPSCheck;
                
                if (timePassedNanos >= 1000000000L) {
                    
                    double timePassedSeconds = timePassedNanos / 1000000000.0;
                    double actualFPS = frames / timePassedSeconds;
                    
                    //System.out.printf("FPS: %.2f\n", actualFPS); 
                    
                    frames = 0;
                    lastFPSCheck = System.nanoTime();
                }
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