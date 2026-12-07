package main;

import entities.*;
import font.Fonts;
import items.ItemRegistry;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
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
    public MouseHandler mouseHandler = new MouseHandler(this);
    public double renderScale = 1.0;
    public int renderOffsetX = 0;
    public int renderOffsetY = 0;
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
    private Clip[][] clipPool = new Clip[soundsource.soundURL.length][];
    private int[] clipPoolCursor = new int[soundsource.soundURL.length];
    public MP3Player bgmPlayer = new MP3Player(); // [MỚI] Trình phát nhạc nền theo Map
    private int currentFPS = 60;

    public gamepanel() {
        preloadSounds();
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
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                keyHandler.resetAllKeys();
                mouseHandler.mouseClicked = false;
            }
        });
        cameraX = ((PlayState) smg.playstate).player.x - (width / 2) + 100;
        cameraY = ((PlayState) smg.playstate).player.y - (height / 5) * 3 - 100;
    }

    @Override
    public synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);

        int panelW = getWidth();
        int panelH = getHeight();
        renderScale = Math.min((double) panelW / width, (double) panelH / height);
        if (renderScale <= 0) renderScale = 1.0;

        int drawW = (int) Math.round(width * renderScale);
        int drawH = (int) Math.round(height * renderScale);
        renderOffsetX = (panelW - drawW) / 2;
        renderOffsetY = (panelH - drawH) / 2;

        Graphics2D g2d = (Graphics2D) g;
        //g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2d.translate(renderOffsetX, renderOffsetY);
        g2d.scale(renderScale, renderScale);
        g2d.setClip(0, 0, width, height);

        smg.draw(g2d);

        if (smg != null && smg.menuState instanceof MenuState ms && ms.showFPS) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRoundRect(width - 82, 8, 72, 22, 6, 6);
            g2d.setColor(new Color(120, 255, 140));
            g2d.drawString("FPS: " + currentFPS, width - 74, 24);
        }
    }

    boolean isrunning = false;

    public synchronized void update() {
        smg.update();
        if (smg.currentstate instanceof PlayState) {
            int offsetx = mouseHandler.mouseX - ((((PlayState) smg.currentstate).player.x) - this.cameraX);
            int offsety = (int) ((mouseHandler.mouseY - ((((PlayState) smg.currentstate).player.y) - this.cameraY)) * 0.35);
            offsetx = Math.min(100 , offsetx);
            offsetx = Math.max(-100 , offsetx);
            offsety = Math.min(60 , offsety);
            offsety = Math.max(-45 , offsety);
            int currentcameraX = ((PlayState) smg.currentstate).player.x - (width / 2) + 80 + offsetx
            
            
            
            
            
            ;
            int currentcameraY = ((PlayState) smg.currentstate).player.y - (height / 10) * 8 - 50 + offsety;
            int horizentalcameratracingspeed = (currentcameraX - cameraX) / 20;
            int verticalcameratracingspeed = (currentcameraY - cameraY) / 20;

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
                cameraShakeIntensity = 0;
            }
        }
    }

    public void triggerCameraShake(int durationFrames, int intensity, boolean horiz, boolean vert) {
        if (smg != null && smg.menuState instanceof MenuState ms && !ms.screenShake) return;
        if (durationFrames <= 0 || intensity <= 0) return;
        if (this.shaketimer <= 0) {
            this.cameraShakeIntensity = intensity;
            this.shaketimer = durationFrames;
        } else {
            this.cameraShakeIntensity = Math.max(this.cameraShakeIntensity, intensity);
            this.shaketimer = Math.max(this.shaketimer, durationFrames);
        }
        if (horiz) this.shakehorizontally = true;
        if (vert) this.shakevertically = true;
    }
    public void preloadSounds() {
        for (int i = 0; i < soundsource.soundURL.length; i++) {
            if (soundsource.soundURL[i] != null) {
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(soundsource.soundURL[i])) {
                    javax.sound.sampled.AudioFormat fmt = ais.getFormat();
                    byte[] pcm = ais.readAllBytes();
                    // Polyphonic pool (3 voices) cho SFX ngan (<2.5s), 1 voice cho thoai/SFX dai
                    double durSec = pcm.length / Math.max(1.0, fmt.getFrameSize() * fmt.getFrameRate());
                    int voices = (durSec <= 2.5 && i < SoundURL.VOICE_STATUE_SPAWN) ? 3 : 1;
                    clipPool[i] = new Clip[voices];
                    for (int v = 0; v < voices; v++) {
                        Clip clip = AudioSystem.getClip();
                        clip.open(fmt, pcm, 0, pcm.length);
                        clipPool[i][v] = clip;
                    }
                    clipCache[i] = clipPool[i][0];
                } catch (Exception e) {
                    System.err.println("[SFX] Loi load slot " + i + ": " + soundsource.soundURL[i]);
                    e.printStackTrace();
                }
            }
        }
    }

    public void playSound(int i) {
        if (i < 0 || i >= clipCache.length || clipCache[i] == null) return;
        Clip clip = clipCache[i];
        if (clipPool[i] != null && clipPool[i].length > 1) {
            Clip chosen = null;
            for (Clip c : clipPool[i]) {
                if (c != null && !c.isRunning()) {
                    chosen = c;
                    break;
                }
            }
            if (chosen == null) {
                int idx = clipPoolCursor[i] % clipPool[i].length;
                clipPoolCursor[i] = idx + 1;
                chosen = clipPool[i][idx];
            }
            clip = chosen;
        }
        if (clip.isRunning()) {
            clip.stop();
        }
        clip.flush();
        clip.setFramePosition(0);
        int vol = (smg != null && smg.menuState instanceof MenuState ms) ? ms.volume : 70;
        applyVolumeToClip(clip, vol);
        clip.start();
    }

    private void applyVolumeToClip(Clip clip, int volumePercent) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float dB = (volumePercent <= 0)
                ? gain.getMinimum()
                : Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), (float) (20.0 * Math.log10(volumePercent / 100.0))));
        gain.setValue(dB);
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
                    currentFPS = (int) Math.round(actualFPS);
                    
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
