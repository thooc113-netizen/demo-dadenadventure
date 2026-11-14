package entities;
import main.*;
import states.*;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class GetImageClass {

    private static BufferedImage[] playerIdle;
    private static BufferedImage[] playerIdleToWalk;
    private static BufferedImage[] playerWalk;
    private static BufferedImage[] playerJump;
    private static BufferedImage[] playerFall;
    private static BufferedImage[] playerDoubleJump;
    private static BufferedImage[] playerAtk;
    private static BufferedImage[] playerRollLanding;
    private static BufferedImage[] runStart;
    private static BufferedImage[] runStop;
    private static BufferedImage[] runTurn;
    private static BufferedImage[] run;
    private static BufferedImage[] aerialDashSmoke;
    private static BufferedImage[] aerialDash;
    private static BufferedImage[] aerialDashFx;
    private static BufferedImage[] playerBackDodge;
    private static BufferedImage[] playerSlide;
    private static BufferedImage[] playerAtkNo1;
    private static BufferedImage[] playerAtk2;
    private static BufferedImage[] playerAtk3;
    private static BufferedImage[] playerAirAtk1;
    private static BufferedImage[] playerAirAtk2;
    private static BufferedImage[] playerDodgeAtk1;
    private static BufferedImage[] playerDodgeAtk2;
    private static BufferedImage[] dodgeAtk1Smoke;
    private static BufferedImage[] playerAtk2x1;
    private static BufferedImage[] playerAtk2x2;
    private static BufferedImage[] jumpSmokeFx;
    private static BufferedImage[] hitVFXShine;
    private static BufferedImage[] ratIdle;
    private static BufferedImage[] ratRun;
    private static BufferedImage[] ratAttackBite;
    private static BufferedImage[] ratHurt;
    private static BufferedImage[] ratDeath;
    private static BufferedImage[] hitFx01;
    private static BufferedImage[] hitFx02;
    private static BufferedImage[] playerNormalHit;
    private static BufferedImage[] NecroBlaster;
    private static BufferedImage[] NecroSwing;
    private static BufferedImage[] NecroHit;
    private static BufferedImage[] flameFx;
    private static BufferedImage[] playerDead;
    private static BufferedImage[] lightBlasterProjectile;
    private static BufferedImage[] lightBlasterHit;
    private static BufferedImage[] darkBlisterProjectile;
    private static BufferedImage[] darkVfx2;
    private static BufferedImage[] playerHealing;
    private static BufferedImage[] bloodfrenzytrigger;
    private static BufferedImage[] shieldtrigger;
    private static BufferedImage[] darkSpell02;
    private static BufferedImage[] blacksmith;
    private static BufferedImage[] chronusCycle;
    private static BufferedImage[] jeweler;

    
    public BufferedImage[] loadPlayerIdle() {
        if (playerIdle != null) return playerIdle;
        
        BufferedImage[] frames = new BufferedImage[10];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/idle.png"));
            int fw = image.getWidth() / 10;
            int fh = image.getHeight();
            for (int i = 0; i < 10; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerIdle = frames;
        return frames;
    }
 
    public BufferedImage[] loadPlayerIdleToWalk() {
        if (playerIdleToWalk != null) return playerIdleToWalk;

        BufferedImage[] frames = new BufferedImage[2];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/from_idle.png"));
            int fw = image.getWidth() / 2;
            int fh = image.getHeight();
            for (int i = 0; i < 2; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerIdleToWalk = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerWalk() {
        if (playerWalk != null) return playerWalk;

        BufferedImage[] frames = new BufferedImage[24];
        try {
            int count = 0;
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/walk.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 6;
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 4; j++) {
                    frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerWalk = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerJump() {
        if (playerJump != null) return playerJump;

        BufferedImage[] frames = new BufferedImage[12];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/jump_fall.png"));
            int fw = image.getWidth() / 4;
            int fh = image.getHeight() / 6;
            int count = 0;

            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 4; col++) {
                    frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerJump = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerFall() {
        if (playerFall != null) return playerFall;

        BufferedImage[] frames = new BufferedImage[8];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/jump_fall.png"));
            int fw = image.getWidth() / 4;
            int fh = image.getHeight() / 6;
            int count = 0;
            for (int row = 3; row < 5; row++) {
                for (int col = 0; col < 4; col++) {
                    frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerFall = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerDoubleJump() {
        if (playerDoubleJump != null) return playerDoubleJump;

        BufferedImage[] frames = new BufferedImage[7];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/double jump_vertical.png"));
            int fw = image.getWidth() / 7;
            int fh = image.getHeight();

            for (int i = 0; i < 7; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerDoubleJump = frames;
        return frames;
    }
    
    public BufferedImage[] loadPlayerAtk() {
        if (playerAtk != null) return playerAtk;

        BufferedImage[] frames = new BufferedImage[37];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 3x_merged.png"));
            int fw = image.getWidth() / 6;
            int fh = image.getHeight() / 7;

            int index = 0;
            for (int row = 0; row < 7; row++) {
                for (int col = 0; col < 6; col++) {
                    if (index >= 37) {
                        break;
                    }
                    frames[index] = image.getSubimage(col * fw, row * fh, fw, fh);
                    if (index >= 15 && index <= 27) {
                        frames[index] = makeMonochrome(frames[index] , (float)0.5);
                    }
                    index++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAtk = frames;
        return frames;
    }
    
    public BufferedImage[] loadPlayerRollLanding() {
        if (playerRollLanding != null) return playerRollLanding;

        BufferedImage[] frames = new BufferedImage[9];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/roll landing.png"));
            int fw = image.getWidth() / 4;
            int fh = image.getHeight() / 3;
            int count = 0;

            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 4; col++) {
                    if (count < 9) {
                        frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerRollLanding = frames;
        return frames;
    }

    public BufferedImage[] loadRunStart() {
        if (runStart != null) return runStart;

        BufferedImage[] frames = new BufferedImage[2];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run_start.png"));
            int fw = image.getWidth() / 2;
            int fh = image.getHeight();

            for (int col = 0; col < 2; col++) {
                frames[col] = image.getSubimage(col * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        runStart = frames;
        return frames;
    }

    public BufferedImage[] loadRunStop() {
        if (runStop != null) return runStop;

        BufferedImage[] frames = new BufferedImage[15];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run_stop.png"));
            int fw = image.getWidth() / 4;
            int fh = image.getHeight() / 4;

            int index = 0;
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 4; col++) {
                    if (index >= 15) {
                        break;
                    }
                    frames[index] = image.getSubimage(col * fw, row * fh, fw, fh);
                    index++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        runStop = frames;
        return frames;
    }

    public BufferedImage[] loadRunTurn() {
        if (runTurn != null) return runTurn;

        BufferedImage[] frames = new BufferedImage[8];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run_turn.png"));
            int fw = image.getWidth() / 4;
            int fh = image.getHeight() / 2;

            int index = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 4; col++) {
                    frames[index] = image.getSubimage(col * fw, row * fh, fw, fh);
                    index++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        runTurn = frames;
        return frames;
    }

    public BufferedImage[] loadRun() {
        if (run != null) return run;

        BufferedImage[] frames = new BufferedImage[20];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run.png"));
            int fw = image.getWidth() / 4;
            int fh = image.getHeight() / 5;

            int index = 0;
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 4; col++) {
                    frames[index] = image.getSubimage(col * fw, row * fh, fw, fh);
                    index++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        run = frames;
        return frames;
    }

    public BufferedImage[] loadAerialDashSmoke() {
        if (aerialDashSmoke != null) return aerialDashSmoke;

        BufferedImage[] frames = new BufferedImage[8]; 
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/aerial dash/sprite sheets/aerial dash_smoke.png"));
            
            int frameWidth = sheet.getWidth() / 4;
            int frameHeight = sheet.getHeight() / 2;
            
            int index = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 4; col++) {
                    frames[index] = sheet.getSubimage(col * frameWidth, row * frameHeight, frameWidth, frameHeight);
                    index++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        aerialDashSmoke = frames;
        return frames;
    }
    
    public BufferedImage[] loadAerialDash() {
        if (aerialDash != null) return aerialDash;

        BufferedImage[] frames = new BufferedImage[12]; 
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/aerial dash/sprite sheets/aerial dash.png"));
            
            int frameWidth = sheet.getWidth() / 6;
            int frameHeight = sheet.getHeight() / 2;
            
            int index = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 6; col++) {
                    frames[index] = sheet.getSubimage(col * frameWidth, row * frameHeight, frameWidth, frameHeight);
                    index++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        aerialDash = frames;
        return frames;
    }

    public BufferedImage[] loadAerialDashFx() {
        if (aerialDashFx != null) return aerialDashFx;

        BufferedImage[] frames = new BufferedImage[5]; 
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/aerial dash/sprite sheets/aerial dash_fx.png"));
            
            int frameWidth = sheet.getWidth() / 5;
            int frameHeight = sheet.getHeight();
            
            for (int col = 0; col < 5; col++) {
                frames[col] = sheet.getSubimage(col * frameWidth, 0, frameWidth, frameHeight);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        aerialDashFx = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerBackDodge() {
        if (playerBackDodge != null) return playerBackDodge;

        BufferedImage[] frames = new BufferedImage[24];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/back dodge/back dodge(fx included).png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 6;
            
            int count = 0;
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 4; j++) {
                    frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerBackDodge = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerSlide() {
        if (playerSlide != null) return playerSlide;

        BufferedImage[] frames = new BufferedImage[17]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/slide/slide_merged.png"));
            int framewidth = image.getWidth() / 3;
            int frameheight = image.getHeight() / 6;
            
            int count = 0;
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 3; j++) {
                    if (count < 17) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerSlide = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtkNo1() {
        if (playerAtkNo1 != null) return playerAtkNo1;

        BufferedImage[] frames = new BufferedImage[17]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/1x atk/1x atk_merged.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 5;
            int count = 0;
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 17) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAtkNo1 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2() {
        if (playerAtk2 != null) return playerAtk2;

        BufferedImage[] frames = new BufferedImage[24]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/2x atk/2x atk_merged(long).png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 7;
            
            int count = 0;
            for (int i = 0; i < 7; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 24) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAtk2 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtk3() {
        if (playerAtk3 != null) return playerAtk3;

        BufferedImage[] frames = new BufferedImage[34]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/3x atk/3x atk_merged.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 9;
            
            int count = 0;
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 34) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAtk3 = frames;
        return frames;
    }
    
    public BufferedImage[] loadPlayerAirAtk1() {
        if (playerAirAtk1 != null) return playerAirAtk1;

        BufferedImage[] frames = new BufferedImage[9]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump attack/jump atk 1x/jump attack 1x_merged.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 3;
            
            int count = 0;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 9) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAirAtk1 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAirAtk2() {
        if (playerAirAtk2 != null) return playerAirAtk2;

        BufferedImage[] frames = new BufferedImage[16]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump attack/jump atk 2x/jump atk 2x_merged.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 2;
            
            int count = 0;
            for (int i = 1; i >= 0; i--) {
                for (int j = 3; j >= 0; j--) {
                    if (count < 8) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }

            for (int i = 0; i < 2; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 16) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAirAtk2 = frames;
        return frames;
    }
     
    public BufferedImage[] loadPlayerDodgeAtk1() {
        if (playerDodgeAtk1 != null) return playerDodgeAtk1;

        BufferedImage[] frames = new BufferedImage[19]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 1x/dodge atk 1x_merged.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 5;
            
            int count = 0;
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 19) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerDodgeAtk1 = frames;
        return frames;
    }
 
    public BufferedImage[] loadPlayerDodgeAtk2() {
        if (playerDodgeAtk2 != null) return playerDodgeAtk2;

        BufferedImage[] frames = new BufferedImage[16]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 2x/dodge atk 2x_merged.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 4;
            
            int count = 0;
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 16) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerDodgeAtk2 = frames;
        return frames;
    }
    
    public BufferedImage[] loadDodgeAtk1Smoke() {
        if (dodgeAtk1Smoke != null) return dodgeAtk1Smoke;

        BufferedImage[] frames = new BufferedImage[8]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 1x/dodge atk 1x_smoke.png"));
            int framewidth = image.getWidth() / 4;
            int frameheight = image.getHeight() / 2;
            
            int count = 0;
            for (int i = 0; i < 2; i++) {
                for (int j = 0; j < 4; j++) {
                    if (count < 8) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        dodgeAtk1Smoke = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2x1() {
        if (playerAtk2x1 != null) return playerAtk2x1;

        BufferedImage[] frames = new BufferedImage[6]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/2x-1 atk/2x-1 atk_merged.png"));
            int framewidth = image.getWidth() / 3;
            int frameheight = image.getHeight() / 2;
            
            int count = 0;
            for (int i = 0; i < 2; i++) {
                for (int j = 0; j < 3; j++) {
                    if (count < 6) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAtk2x1 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2x2() {
        if (playerAtk2x2 != null) return playerAtk2x2;

        BufferedImage[] frames = new BufferedImage[10]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/2x-2 atk/2x-2 atk_merged.png"));
            int framewidth = image.getWidth() / 3;
            int frameheight = image.getHeight() / 4;
            
            int count = 0;
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 3; j++) {
                    if (count < 10) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        playerAtk2x2 = frames;
        return frames;
    }
    
    public BufferedImage[] loadJumpSmokeFx() {
        if (jumpSmokeFx != null) return jumpSmokeFx;

        BufferedImage[] frames = new BufferedImage[10]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 3x(vertical atk)/dodge atk 3x_fx02.png"));
            int framewidth = image.getWidth() / 6;
            int frameheight = image.getHeight() / 4;
            
            int count = 0;
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 6; j++) {
                    if (count < 10) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        jumpSmokeFx = frames;
        return frames;
    }

    public BufferedImage makeMonochrome(BufferedImage originalImage, float brightnessThreshold) {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        
        BufferedImage resultImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = originalImage.getRGB(x, y);

                int alpha = (pixel >> 24) & 0xff;
                
                if (alpha == 0) {
                    resultImage.setRGB(x, y, pixel);
                    continue;
                }

                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;

                float[] hsb = Color.RGBtoHSB(r, g, b, null);
                float hue = hsb[0];
                float saturation = hsb[1];
                float brightness = hsb[2];

                boolean isCyanOrGreen = (hue >= 0.3f && hue <= 0.6f) && (saturation > 0.2f);

                int finalPixel;

                if (isCyanOrGreen) {
                    finalPixel = (alpha << 24) | (0 << 16) | (0 << 8) | 0;
                } else {
                    if (brightness >= brightnessThreshold) {
                        finalPixel = (alpha << 24) | (255 << 16) | (255 << 8) | 255;
                    } else {
                        finalPixel = (alpha << 24) | (0 << 16) | (0 << 8) | 0;
                    }
                }

                resultImage.setRGB(x, y, finalPixel);
            }
        }
        return resultImage;
    }

    public BufferedImage[] loadHitVFXShine() {
        if (hitVFXShine != null) return hitVFXShine;

        BufferedImage[] frames = new BufferedImage[7]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/Hit Effect 01 1.png"));
            int framewidth = image.getWidth() / 7;
            int frameheight = image.getHeight() / 1;
            
            int count = 0;
            for (int i = 0; i < 1; i++) {
                for (int j = 0; j < 7; j++) {
                    if (count < 7) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        hitVFXShine = frames;
        return frames;
    }
    
    public BufferedImage[] loadRatIdle() {
        if (ratIdle != null) return ratIdle;

        BufferedImage[] frames = new BufferedImage[10];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Enemies/Rat/idle.png"));
            int fw = image.getWidth() / 10;
            int fh = image.getHeight();
            for (int i = 0; i < 10; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        ratIdle = frames;
        return frames;
    }

    public BufferedImage[] loadRatRun() {
        if (ratRun != null) return ratRun;

        BufferedImage[] frames = new BufferedImage[8];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Enemies/Rat/run.png"));
            int fw = image.getWidth() / 8;
            int fh = image.getHeight();
            for (int i = 0; i < 8; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        ratRun = frames;
        return frames;
    }

    public BufferedImage[] loadRatAttackBite() {
        if (ratAttackBite != null) return ratAttackBite;

        BufferedImage[] frames = new BufferedImage[12];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Enemies/Rat/attack_bite.png"));
            int fw = image.getWidth() / 12;
            int fh = image.getHeight();
            for (int i = 0; i < 12; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        ratAttackBite = frames;
        return frames;
    }

    public BufferedImage[] loadRatHurt() {
        if (ratHurt != null) return ratHurt;

        BufferedImage[] frames = new BufferedImage[3];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Enemies/Rat/hurt.png"));
            int fw = image.getWidth() / 3;
            int fh = image.getHeight();
            for (int i = 0; i < 3; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        ratHurt = frames;
        return frames;
    }

    public BufferedImage[] loadRatDeath() {
        if (ratDeath != null) return ratDeath;

        BufferedImage[] frames = new BufferedImage[6];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/Enemies/Rat/rat-death.png"));
            int fw = image.getWidth() / 6;
            int fh = image.getHeight();
            for (int i = 0; i < 6; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        ratDeath = frames;
        return frames;
    }
    
    public BufferedImage[] loadHitFx01() {
        if (hitFx01 != null) return hitFx01;

        try {

            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/hit fx_01.png"));
            if (image == null) {    
                System.err.println("Không tìm thấy file: /VFX/hit fx_01.png");
                return null;
            }

            int fh = image.getHeight();
            int fw = image.getWidth() / 5;
            int totalFrames = 5;

            BufferedImage[] frames = new BufferedImage[totalFrames];
            for (int i = 0; i < totalFrames; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
            hitFx01 = frames;
            return frames;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public BufferedImage[] loadHitFx02() {
        if (hitFx02 != null) return hitFx02;
        try {

            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/hit fx_02.png"));
            if (image == null) {
                System.err.println("/VFX/hit fx_02.png");
                return null;
            }

            int fh = image.getHeight();
            int fw = image.getWidth() / 5;
            int totalFrames = 5;

            BufferedImage[] frames = new BufferedImage[totalFrames];
            for (int i = 0; i < totalFrames; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
            hitFx02 = frames;
            return frames;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
 
    public BufferedImage[] loadPlayerNormalHit() {
        if (playerNormalHit != null) return playerNormalHit;

        BufferedImage[] frames = new BufferedImage[22]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/hurt/normal hit.png"));
            
            int fw = image.getWidth() / 4; 
            int fh = image.getHeight() / 6;
            
            int count = 0;
            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 4; col++) {
                    if (count < 22) {
                        frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerNormalHit = frames;
        return frames;
    }
    public BufferedImage[] loadNecroBlaster() {
        if (NecroBlaster != null) return NecroBlaster;

        BufferedImage[] frames = new BufferedImage[8]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/NecroSet/VFX1/sprite-sheet.png"));
            
            int fw = image.getWidth() / 5; 
            int fh = image.getHeight() / 2;
            
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 5; col++) {
                    if (count < 8) {
                        frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        NecroBlaster = frames;
        return frames;
    }

    public BufferedImage[] loadNecroSwing() {
        if (NecroSwing != null) return NecroSwing;

        BufferedImage[] frames = new BufferedImage[17]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/1x atk/1x atk_char.png"));
            
            int fw = image.getWidth() / 4; 
            int fh = image.getHeight() / 5;
            
            int count = 0;
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 4; col++) {
                    if (count < 17) {
                        frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        NecroSwing = frames;
        return frames;
    }

    public BufferedImage[] loadNecroHit() {
        if (NecroHit != null) return NecroHit;

        BufferedImage[] frames = new BufferedImage[8]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/1x atk/1x atk_char.png"));
            
            int fw = image.getWidth() / 5; 
            int fh = image.getHeight() / 2;
            
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 5; col++) {
                    if (count < 8) {
                        frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        NecroHit = frames;
        return frames;
    }
    public BufferedImage[] loadFlameFx() {
        if (flameFx != null) return flameFx;

        BufferedImage[] frames = new BufferedImage[36]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/TX FX Flame.png"));
            if (image == null) {
                System.err.println("Không tìm thấy file: /VFX/TX FX Flame.png");
                return null;
            }

            int width = image.getWidth();
            int height = image.getHeight();

            BufferedImage coloredImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int pixel = image.getRGB(x, y);
                    int a = (pixel >> 24) & 0xff;
                    int r = (pixel >> 16) & 0xff;
                    int g = (pixel >> 8) & 0xff;
                    int b = pixel & 0xff;

                    // Bí quyết: Trọng số màu (weight) phải nhân với Alpha (a).
                    // Viền mờ sẽ nguội thành Đỏ/Cam, lõi đặc sẽ nóng thành Vàng/Trắng
                    int brightness = (r + g + b) / 3;
                    int weight = (brightness * a) / 255;

                    // Lọc bỏ các pixel quá mờ hoặc đen thui
                    if (a == 0 || weight < 10) {
                        coloredImage.setRGB(x, y, 0x00000000); 
                        continue;
                    }
                    
                    int newR = 0, newG = 0, newB = 0;

                    // Phân tầng nhiệt độ dựa trên weight
                    if (weight > 200) {
                        // Lõi ngọn lửa (Trắng/Vàng chói)
                        newR = 255;
                        newG = 255;
                        newB = 150 + (weight - 200) * 2;
                    } else if (weight > 130) {
                        // Vàng cam
                        newR = 255;
                        newG = 140 + (int)((weight - 130) * 1.6);
                        newB = 0;
                    } else if (weight > 60) {
                        // Cam đỏ
                        newR = 200 + (int)((weight - 60) * 0.7);
                        newG = 50 + (int)((weight - 60) * 1.2);
                        newB = 0;
                    } else {
                        // Đỏ tối ở viền ngoài cùng
                        newR = 100 + (int)(weight * 1.6);
                        newG = 10 + (int)(weight * 0.6);
                        newB = 10;
                    }

                    // Tăng cường Alpha một chút để lửa trông cháy rực rỡ hơn
                    int newA = Math.min(255, (int)(a * 1.2));

                    newR = Math.min(255, Math.max(0, newR));
                    newG = Math.min(255, Math.max(0, newG));
                    newB = Math.min(255, Math.max(0, newB));

                    int finalPixel = (newA << 24) | (newR << 16) | (newG << 8) | newB;
                    coloredImage.setRGB(x, y, finalPixel);
                }
            }

            int fw = width / 6;
            int fh = height / 6;
            int count = 0;

            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 6; col++) {
                    frames[count++] = coloredImage.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        flameFx = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerDead() {
        if (playerDead != null) return playerDead;

        BufferedImage[] frames = new BufferedImage[24]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/platformer character pack_v1/hurt/sprite sheets/hard hit.png"));
            
            int fw = image.getWidth() / 6; 
            int fh = image.getHeight() / 6;
            
            int count = 0;

            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 6; col++) {
                    frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerDead = frames;
        return frames;
    }

    public BufferedImage[] loadLightBlasterProjectile() {
        if (lightBlasterProjectile != null) return lightBlasterProjectile;

        BufferedImage[] frames = new BufferedImage[20];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/LightBlaster.png"));
            
            int width = image.getWidth();
            int height = image.getHeight();
            BufferedImage transparentImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

            // Xóa nền đe

            int fw = width / 5;
            int fh = height / 5;
            int count = 0;

            // Cắt 4 dòng đầu tiên (row 0 đến 3)
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 5; col++) {
                    frames[count++] = transparentImage.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        lightBlasterProjectile = frames;
        return frames;
    }

    // Hàm 2: Lấy dòng cuối cùng (5 frames) làm hiệu ứng văng nổ (on-hit)
    public BufferedImage[] loadLightBlasterHit() {
        if (lightBlasterHit != null) return lightBlasterHit;

        BufferedImage[] frames = new BufferedImage[5];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/LightBlaster.png"));
            
            int width = image.getWidth();
            int height = image.getHeight();
            BufferedImage transparentImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

            // Xóa nền đen

            int fw = width / 5;
            int fh = height / 5;
            int count = 0;
            int row = 4; // Chỉ lấy dòng thứ 5 (index 4)

            // Cắt 5 frame của dòng cuối
            for (int col = 0; col < 5; col++) {
                frames[count++] = transparentImage.getSubimage(col * fw, row * fh, fw, fh);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        lightBlasterHit = frames;
        return frames;
    }
 


    public BufferedImage[] loadDarkBlisterProjectile() {
        if (darkBlisterProjectile != null) return darkBlisterProjectile;

        String path = "/VFX/Dark VFX 1/Dark VFX 1 (40x32).png"; // <-- Tự chèn đường dẫn ảnh của bạn vào đây
        int totalRows = 2;                    // Số hàng của sprite sheet
        int totalCols = 10;                    // Số cột của sprite sheet
        int totalFrames = 16;                  // Tổng số frame thực tế cần cắt

        BufferedImage[] frames = new BufferedImage[totalFrames];
        try {
            java.io.InputStream is = getClass().getResourceAsStream(path);
            if (is == null) {
                System.err.println("Chưa có hoặc không tìm thấy file DarkBlister tại: " + path);
                return frames;
            }
            BufferedImage image = ImageIO.read(is);
            int width = image.getWidth();
            int height = image.getHeight();


            int fw = width / totalCols;
            int fh = height / totalRows;
            int count = 0;
            for (int row = 0; row < totalRows; row++) {
                for (int col = 0; col < totalCols; col++) {
                    if (count < totalFrames) {
                        frames[count++] = image.getSubimage(col * fw, row * fh, fw, fh);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        darkBlisterProjectile = frames;
        return frames;
    }

    public BufferedImage[] loadDarkVFX2() {
        if (darkVfx2 != null) return darkVfx2;

        String path = "/VFX/Dark VFX 2/Dark VFX 2 (48x64).png";
        int totalFrames = 16;
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try {
            java.io.InputStream is = getClass().getResourceAsStream(path);
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage image = ImageIO.read(is);
            int fw = image.getWidth() / totalFrames; // 768 / 16 = 48
            int fh = image.getHeight();              // 64

            for (int col = 0; col < totalFrames; col++) {
                frames[col] = image.getSubimage(col * fw, 0, fw, fh);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        darkVfx2 = frames;
        return frames;
    }
    public BufferedImage[] loadPlayerHealing() {
        if (playerHealing != null) return playerHealing;

        BufferedImage[] frames = new BufferedImage[32]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/platformer character pack_v1/healing/sprite sheets/healing_merged.png"));
            
            int framewidth = image.getWidth() / 5;
            int frameheight = image.getHeight() / 7;
            
            int count = 0;
            for (int i = 0; i < 7; i++) {
                for (int j = 0; j < 5; j++) {   
                    if (count < 32) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi load sprite sheet healing_merged.png!");
            e.printStackTrace();
        }
        
        playerHealing = frames;
        return frames;
    }


    public BufferedImage[] loadBloodFrenzy() {
        if (bloodfrenzytrigger != null) return bloodfrenzytrigger;

        String path = "/VFX/KeyStoneTrigger/BloodFrenzyTrigger.png";
        int totalFrames = 12;
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try {
            java.io.InputStream is = getClass().getResourceAsStream(path);
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage image = ImageIO.read(is);
            int fw = image.getWidth() / totalFrames; // 768 / 16 = 48
            int fh = image.getHeight();              // 64

            for (int col = 0; col < totalFrames; col++) {
                frames[col] = image.getSubimage(col * fw, 0, fw, fh);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        bloodfrenzytrigger = frames;
        return frames;
    }

    public BufferedImage[] loadShieldTrigger() {
        if (shieldtrigger != null) return shieldtrigger;   

        BufferedImage[] frames = new BufferedImage[20]; 
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/VFX/KeyStoneTrigger/ShieldTrigger.png"));
            
            int framewidth = image.getWidth() / 5;
            int frameheight = image.getHeight() / 4;
            
            int count = 0;
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 5; j++) {   
                    if (count < 20) {
                        frames[count++] = image.getSubimage(j * framewidth, i * frameheight, framewidth, frameheight);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("ngu");
            e.printStackTrace();
        }
        
        shieldtrigger = frames;
        return frames;
    }

    public BufferedImage[] loadDarkSpell02() {
    if (darkSpell02 != null) return darkSpell02;

    String path = "/VFX/DarkBoost.png"; // <-- Thay đổi đường dẫn tài nguyên nếu cần
    int totalFrames = 8;
    BufferedImage[] frames = new BufferedImage[totalFrames];

    try {
        java.io.InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            System.err.println("Không tìm thấy file: " + path);
            return frames;
        }

        BufferedImage sheet = ImageIO.read(is);
        int fw = sheet.getWidth() / totalFrames;
        int fh = sheet.getHeight();

        for (int i = 0; i < totalFrames; i++) {
            frames[i] = sheet.getSubimage(i * fw, 0, fw, fh);
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

    darkSpell02 = frames;
    return frames;
}
     
    public BufferedImage[] loadBlacksmith() {
    if (blacksmith != null) return blacksmith;

    String path = "/NPC/blacksmith.png"; // Giữ nguyên đường dẫn của bạn
    int totalCols = 4;
    int totalRows = 5;
    int totalFrames = 18;

    BufferedImage[] frames = new BufferedImage[totalFrames];

    try {
        java.io.InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            System.err.println("Không tìm thấy file: " + path);
            return frames;
        }

        BufferedImage sheet = ImageIO.read(is);
        int fw = sheet.getWidth() / totalCols;
        int fh = sheet.getHeight() / totalRows;

        int count = 0;
        for (int row = 0; row < totalRows; row++) {
            for (int col = 0; col < totalCols; col++) {
                if (count < totalFrames) {
                    frames[count++] = sheet.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

    blacksmith = frames;
    return frames;
}
    public BufferedImage[] loadChronusCycle() {
    if (chronusCycle != null) return chronusCycle;

    String path = "/VFX/ChronusCycle.png"; // <-- Thay đổi đường dẫn và định dạng file cho đúng với project của bạn
    int totalCols = 6;
    int totalRows = 6;
    int totalFrames = 34; // 5 hàng full (30) + 3 frame ở hàng cuối

    BufferedImage[] frames = new BufferedImage[totalFrames];
    try {
        java.io.InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            System.err.println("Không tìm thấy file: " + path);
            return frames;
        }

        BufferedImage sheet = ImageIO.read(is);
        int fw = sheet.getWidth() / totalCols;
        int fh = sheet.getHeight() / totalRows;

        int count = 0;
        for (int row = 0; row < totalRows; row++) {
            for (int col = 0; col < totalCols; col++) {
                if (count < totalFrames) {
                    frames[count++] = sheet.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

    chronusCycle = frames;
    return frames;
}

public BufferedImage[] loadJeweler() {
    if (jeweler != null) return jeweler;

    String path = "/NPC/crystal_mauler.png";
    int totalFrames = 4;
    BufferedImage[] frames = new BufferedImage[totalFrames];

    try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
        if (is == null) {
            System.err.println("Không tìm thấy file: " + path);
            return frames;
        }

        BufferedImage sheet = ImageIO.read(is);
        int fw = sheet.getWidth() / totalFrames; // 128 / 4 = 32
        int fh = sheet.getHeight();              // 32

        for (int col = 0; col < totalFrames; col++) {
            frames[col] = sheet.getSubimage(col * fw, 0, fw, fh);
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

    jeweler = frames;
    return jeweler;
}
}
