package entities;
import main.*;
import states.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class GetImageClass {

    public BufferedImage[] loadPlayerIdle() {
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
        return frames;
    }
 
    public BufferedImage[] loadPlayerIdleToWalk() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerWalk() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerJump() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerFall() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerDoubleJump() {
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
        return frames;
    }
    
    public BufferedImage[] loadPlayerAtk() {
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
                    index++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return frames;
    }
    
    public BufferedImage[] loadPlayerRollLanding() {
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
        return frames;
    }

    public BufferedImage[] loadRunStart() {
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
        return frames;
    }

    public BufferedImage[] loadRunStop() {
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
        return frames;
    }

    public BufferedImage[] loadRunTurn() {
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
        return frames;
    }

    public BufferedImage[] loadRun() {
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
        return frames;
    }

    public BufferedImage[] loadAerialDashSmoke() {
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
        
        return frames;
    }
    
    public BufferedImage[] loadAerialDash() {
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
        
        return frames;
    }

    public BufferedImage[] loadAerialDashFx() {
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
        
        return frames;
    }

    public BufferedImage[] loadPlayerBackDodge() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerSlide() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerAtkNo1() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerAtk3() {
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
        return frames;
    }
    
    public BufferedImage[] loadPlayerAirAtk1() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerAirAtk2() {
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
        return frames;
    }
     
    public BufferedImage[] loadPlayerDodgeAtk1() {
        BufferedImage[] frames = new BufferedImage[19]; 
        try {
            //[cite: 41, 42]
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
        return frames;
    }
 
    public BufferedImage[] loadPlayerDodgeAtk2() {
        BufferedImage[] frames = new BufferedImage[16]; 
        try {
            //[cite: 43, 44]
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
        return frames;
    }
    
    public BufferedImage[] loadDodgeAtk1Smoke() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2x1() {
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
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2x2() {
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
        return frames;
    }
    
    public BufferedImage[] loadJumpSmokeFx() {
        BufferedImage[] frames = new BufferedImage[10]; 
        try {
            //[cite: 32, 33]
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
        return frames;
    }

    public BufferedImage[] loadHitVFXShine() {
     BufferedImage[] frames = new BufferedImage[7]; 
        try {
            //[cite: 32, 33]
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
        return frames;
}
}