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
    private static BufferedImage[] slimeIdle;
    private static BufferedImage[] slimeRun;
    private static BufferedImage[] slimeAttack;
    private static BufferedImage[] slimeHurt;
    private static BufferedImage[] slimeDeath;
    private static BufferedImage[] bushIdle;
    private static BufferedImage[] bushRun;
    private static BufferedImage[] bushAttack;
    private static BufferedImage[] bushHurt;
    private static BufferedImage[] bushDeath;
    private static BufferedImage[] mushroomIdle;
    private static BufferedImage[] mushroomRun;
    private static BufferedImage[] mushroomAttack;
    private static BufferedImage[] mushroomHurt;
    private static BufferedImage[] mushroomDeath;
    private static BufferedImage[] mushroomStun;
    private static BufferedImage[] golemIdle;
    private static BufferedImage[] golemWalk;
    private static BufferedImage[] golemAttack;
    private static BufferedImage[] golemHurt;
    private static BufferedImage[] golemDeath;
    private static BufferedImage[] bossIdle;
    private static BufferedImage[] bossWalk;
    private static BufferedImage[] bossAttack;
    private static BufferedImage[] bossSpellCast;
    private static BufferedImage[] bossHurt;
    private static BufferedImage[] bossDeath;
    private static BufferedImage[] bossBullet;
    private static BufferedImage[] bossBulletDecay;
    private static BufferedImage[] bossBlock;
    private static BufferedImage[] bossCounter;
    private static BufferedImage[] shadowDemonIdle;
    private static BufferedImage[] shadowDemonRun;
    private static BufferedImage[] shadowDemonCombo;
    private static BufferedImage[] shadowDemonHit;
    private static BufferedImage[] shadowDemonDeath;
    private static BufferedImage[] spearKnightIdle;
    private static BufferedImage[] spearKnightRun;
    private static BufferedImage[] spearKnightAtk1;
    private static BufferedImage[] spearKnightAtk2;
    private static BufferedImage[] spearKnightSpellCast;
    private static BufferedImage[] spearKnightHit;
    private static BufferedImage[] spearKnightDeath;
    private static BufferedImage[] djuac2P1Idle;
    private static BufferedImage[] djuac2P1Walk;
    private static BufferedImage[] djuac2P1Atk;
    private static BufferedImage[] djuac2P1ShieldPulse;
    private static BufferedImage[] djuac2P1ToP2Break;
    private static BufferedImage[] djuac2P2Idle;
    private static BufferedImage[] djuac2P2Walk;
    private static BufferedImage[] djuac2P2Atk;
    private static BufferedImage[] djuac2P2Hurt;
    private static BufferedImage[] djuac2P2Death;
    private static BufferedImage[] wolfIdle;
    private static BufferedImage[] wolfRun;
    private static BufferedImage[] wolfAtkSingle;
    private static BufferedImage[] wolfAtkDouble;
    private static BufferedImage[] wolfAtkBite;
    private static BufferedImage[] wolfHurt;
    private static BufferedImage[] wolfDeath;
    private static BufferedImage[] smoke2Platformer;
    private static BufferedImage[] hitFx01;
    private static BufferedImage[] hitFx02;
    private static BufferedImage[] hitVfx1;
    private static BufferedImage[] hitVfx2;
    private static BufferedImage[] hitVfx3;
    private static BufferedImage[] darkBiteVfx;
    private static BufferedImage[] playerNormalHit;
    private static BufferedImage[] NecroBlaster;
    private static BufferedImage[] NecroSwing;
    private static BufferedImage[] NecroHit;
    private static BufferedImage[] flameFx;
    private static BufferedImage[] campfireFx;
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
    private static BufferedImage[] chronoClock;
    private static BufferedImage[] riftPortal;
    private static BufferedImage[] obeliskIdle;
    BufferedImage[] doorBlacksmith;
    BufferedImage[] jewelerDoor;
    BufferedImage[] potionDoor;
    BufferedImage[] foxTraveler;
    private static BufferedImage[] obeliskCollapse;
    private static BufferedImage[] portalAppear;
    private static BufferedImage[] portalLoop;
    private static BufferedImage[] portalCollapse;
    private static BufferedImage[] jeweler;
    private static BufferedImage[] potionSeller;
    private static BufferedImage[] rainSplash;
    private static BufferedImage[] jumpParticle;
    private static BufferedImage[] thunderCast;
    private static BufferedImage[] thunderBolt;
    private static BufferedImage[] thunderHit;
    private static BufferedImage[] iceLance;
    private static BufferedImage[] iceHit;
    private static BufferedImage[] fireFistLoop;
    private static BufferedImage[] fireFistDecay;
    private static BufferedImage[] vineWhip;
    private static BufferedImage[] tutorialNpc;
    private static BufferedImage[] statusStun;
    private static BufferedImage[] statusNature;
    private static BufferedImage[] statusPoison;
    private static BufferedImage[] statusBurn;
    private static BufferedImage[] statusFrozen;
    private static BufferedImage[] statusFrozenShatter;
    private static BufferedImage[] statusHeal;
    private static BufferedImage[] statusBuff;
    private static BufferedImage[] statusCurse;
    private static BufferedImage[] statusJudgment;
    private static BufferedImage[] statusCharm;
    private static BufferedImage[] statusSleep;
    private static BufferedImage[] statusDebuff;
    private static BufferedImage[] statusShield;
    private static BufferedImage[] reactionShatter;
    private static BufferedImage[] reactionThermal;
    private static BufferedImage[] reactionVenom;
    private static BufferedImage[] reactionDivine;
    private static BufferedImage[] reactionNightmare;
    private static BufferedImage[] reactionOverload;
    private static BufferedImage[] reactionSanctuary;
    private static BufferedImage[] cooperFly;
    private static BufferedImage[] cooperIdle;
    private static BufferedImage[] cooperFlyToRest;
    private static BufferedImage[] cooperRestToFly;
    private static BufferedImage[] impIdle;
    private static BufferedImage[] impWalk;
    private static BufferedImage[] impAttack;
    private static BufferedImage[] impHurt;
    private static BufferedImage[] impDeath;
    private static BufferedImage[] theEyeIdle;
    private static BufferedImage[] theEyeAttack;
    private static BufferedImage[] theEyeDeath;
    private static BufferedImage[] poisonSkullIdle;
    private static BufferedImage[] poisonSkullWalk;
    private static BufferedImage[] poisonSkullAttack;
    private static BufferedImage[] poisonSkullHurt;
    private static BufferedImage[] poisonSkullDeath;
    private static BufferedImage[] wraithIdle;
    private static BufferedImage[] wraithWalk;
    private static BufferedImage[] wraithAtk1;
    private static BufferedImage[] wraithAtk2;
    private static BufferedImage[] wraithAtk3;
    private static BufferedImage[] wraithDeath;

    private static BufferedImage[] sporeMushroomIdle;
    private static BufferedImage[] sporeMushroomMove;
    private static BufferedImage[] sporeMushroomAttack;
    private static BufferedImage[] sporeMushroomHurt;
    private static BufferedImage[] sporeMushroomDeath;

    private static BufferedImage[] goblinDaggerIdle;
    private static BufferedImage[] goblinDaggerRun;
    private static BufferedImage[] goblinDaggerAttack;
    private static BufferedImage[] goblinDaggerHurt;
    private static BufferedImage[] goblinDaggerDeath;

    private static BufferedImage[] orcBruteIdle;
    private static BufferedImage[] orcBruteWalk;
    private static BufferedImage[] orcBruteAttack;
    private static BufferedImage[] orcBruteHurt;
    private static BufferedImage[] orcBruteDeath;

    private static BufferedImage[] willOWispIdle;
    private static BufferedImage[] willOWispFly;
    private static BufferedImage[] willOWispAttack;
    private static BufferedImage[] willOWispHurt;
    private static BufferedImage[] willOWispDeath;

    private static BufferedImage[] ashKnightIdle;
    private static BufferedImage[] ashKnightWalk;
    private static BufferedImage[] ashKnightAttack;
    private static BufferedImage[] ashKnightCharge;
    private static BufferedImage[] ashKnightLeap;
    private static BufferedImage[] ashKnightHurt;
    private static BufferedImage[] ashKnightDeath;

    private static BufferedImage[] caveBatIdleFly;
    private static BufferedImage[] caveBatFly;
    private static BufferedImage[] caveBatAttack1;
    private static BufferedImage[] caveBatAttack2;
    private static BufferedImage[] caveBatHurt;
    private static BufferedImage[] caveBatDie;
    private static BufferedImage[] caveBatSleep;
    private static BufferedImage[] caveBatWakeUp;

    private static BufferedImage[] bloodEyeFlight;
    private static BufferedImage[] bloodEyeAttack;
    private static BufferedImage[] bloodEyeTakeHit;
    private static BufferedImage[] bloodEyeDeath;

    private static BufferedImage[] iceGhostIdleFly;
    private static BufferedImage[] iceGhostFly;
    private static BufferedImage[] iceGhostSpawn;
    private static BufferedImage[] iceGhostAttack1;
    private static BufferedImage[] iceGhostAttack2;
    private static BufferedImage[] iceGhostHurt;
    private static BufferedImage[] iceGhostDie;

    private static BufferedImage[] forestGoblinIdle;
    private static BufferedImage[] forestGoblinRun;
    private static BufferedImage[] forestGoblinAttack;
    private static BufferedImage[] forestGoblinTakeHit;
    private static BufferedImage[] forestGoblinDeath;

    private static BufferedImage[] toxicMushroomIdle;
    private static BufferedImage[] toxicMushroomRun;
    private static BufferedImage[] toxicMushroomAttack;
    private static BufferedImage[] toxicMushroomTakeHit;
    private static BufferedImage[] toxicMushroomDeath;

    private static BufferedImage[] skeletonShieldIdle;
    private static BufferedImage[] skeletonShieldWalk;
    private static BufferedImage[] skeletonShieldAttack;
    private static BufferedImage[] skeletonShieldShield;
    private static BufferedImage[] skeletonShieldTakeHit;
    private static BufferedImage[] skeletonShieldDeath;

    private static BufferedImage[] undeadWarriorIdle;
    private static BufferedImage[] undeadWarriorIdleAlt;
    private static BufferedImage[] undeadWarriorWalk;
    private static BufferedImage[] undeadWarriorAttack;
    private static BufferedImage[] undeadWarriorDeath;

    private static BufferedImage[] shadowCultistIdle;
    private static BufferedImage[] shadowCultistWalk;
    private static BufferedImage[] shadowCultistSpawn;
    private static BufferedImage[] shadowCultistEscape;
    private static BufferedImage[] shadowCultistAttack1;
    private static BufferedImage[] shadowCultistAttack2;
    private static BufferedImage[] shadowCultistHurt;
    private static BufferedImage[] shadowCultistDie;

    private static BufferedImage[] bringerOfDeathIdle;
    private static BufferedImage[] bringerOfDeathWalk;
    private static BufferedImage[] bringerOfDeathAttack;
    private static BufferedImage[] bringerOfDeathCast;
    private static BufferedImage[] bringerOfDeathSpell;
    private static BufferedImage[] bringerOfDeathHurt;
    private static BufferedImage[] bringerOfDeathDeath;


    private static BufferedImage[] playerTeleportIn;
    private static BufferedImage[] playerTeleportOut;
    private static BufferedImage[] levelUpVfx;
    private static BufferedImage[] etherealWhipCast;
    private static BufferedImage[] etherealWhipLaunch;
    private static BufferedImage[] etherealWhipDecay;
    private static BufferedImage[] enumaElishCast;
    private static BufferedImage[] enumaElishBeam;
    private static BufferedImage[] enumaElishDecay;
    private static BufferedImage[] enumaElishGunOverride;
    private static BufferedImage[] playerPotionHeal;

    
    public BufferedImage[] loadPlayerIdle() {
        if (playerIdle != null) return playerIdle;

        BufferedImage[] frames = new BufferedImage[20];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/idle.png"));
            int fw = image.getWidth() / 20;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 20; col++) {
                    if (count >= 20) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerIdle = frames;
        return frames;
    }
 
    public BufferedImage[] loadPlayerIdleToWalk() {
        if (playerIdleToWalk != null) return playerIdleToWalk;

        BufferedImage[] frames = new BufferedImage[3];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/from_idle.png"));
            int fw = image.getWidth() / 3;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 3; col++) {
                    if (count >= 3) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerIdleToWalk = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerWalk() {
        if (playerWalk != null) return playerWalk;

        BufferedImage[] frames = new BufferedImage[48];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/walk.png"));
            int fw = image.getWidth() / 40;
            int fh = image.getHeight() / 2;
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 40; col++) {
                    if (count >= 48) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerWalk = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerJump() {
        if (playerJump != null) return playerJump;

        BufferedImage[] frames = new BufferedImage[23];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/jump_fall.png"));
            int fw = image.getWidth() / 6;
            int fh = image.getHeight() / 7;
            int count = 0;
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 6; col++) {
                    if (count >= 23) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerJump = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerFall() {
        if (playerFall != null) return playerFall;

        BufferedImage[] frames = new BufferedImage[16];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/jump_fall.png"));
            int fw = image.getWidth() / 6;
            int fh = image.getHeight() / 7;
            int count = 0;
            for (int row = 4; row < 7; row++) {
                for (int col = 0; col < 6; col++) {
                    if (count >= 16) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerFall = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerDoubleJump() {
        if (playerDoubleJump != null) return playerDoubleJump;

        BufferedImage[] frames = new BufferedImage[13];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/double jump_vertical.png"));
            int fw = image.getWidth() / 13;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 13; col++) {
                    if (count >= 13) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerDoubleJump = frames;
        return frames;
    }
    
    public BufferedImage[] loadPlayerAtk() {
        if (playerAtk != null) return playerAtk;

        BufferedImage[] frames = new BufferedImage[73];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 3x_merged.png"));
            int fw = image.getWidth() / 9;
            int fh = image.getHeight() / 9;
            int count = 0;
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    if (count >= 73) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    if (count >= 30 && count <= 54) {
                        frames[count] = makeMonochrome(frames[count], (float) 0.5);
                    }
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerAtk = frames;
        return frames;
    }
    
    public BufferedImage[] loadPlayerRollLanding() {
        if (playerRollLanding != null) return playerRollLanding;

        BufferedImage[] frames = new BufferedImage[17];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump/roll landing.png"));
            int fw = image.getWidth() / 17;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 17; col++) {
                    if (count >= 17) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerRollLanding = frames;
        return frames;
    }

    public BufferedImage[] loadRunStart() {
        if (runStart != null) return runStart;

        BufferedImage[] frames = new BufferedImage[3];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run_start.png"));
            int fw = image.getWidth() / 3;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 3; col++) {
                    if (count >= 3) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        runStart = frames;
        return frames;
    }

    public BufferedImage[] loadRunStop() {
        if (runStop != null) return runStop;

        BufferedImage[] frames = new BufferedImage[29];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run_stop.png"));
            int fw = image.getWidth() / 29;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 29; col++) {
                    if (count >= 29) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        runStop = frames;
        return frames;
    }

    public BufferedImage[] loadRunTurn() {
        if (runTurn != null) return runTurn;

        BufferedImage[] frames = new BufferedImage[15];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run_turn.png"));
            int fw = image.getWidth() / 15;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 15; col++) {
                    if (count >= 15) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        runTurn = frames;
        return frames;
    }

    public BufferedImage[] loadRun() {
        if (run != null) return run;

        BufferedImage[] frames = new BufferedImage[40];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/run/run.png"));
            int fw = image.getWidth() / 29;
            int fh = image.getHeight() / 2;
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 29; col++) {
                    if (count >= 40) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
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

        BufferedImage[] frames = new BufferedImage[23];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/aerial dash/sprite sheets/aerial dash.png"));
            int fw = image.getWidth() / 15;
            int fh = image.getHeight() / 2;
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 15; col++) {
                    if (count >= 23) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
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

        BufferedImage[] frames = new BufferedImage[47];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/back dodge/back dodge(fx included).png"));
            int fw = image.getWidth() / 9;
            int fh = image.getHeight() / 6;
            int count = 0;
            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 9; col++) {
                    if (count >= 47) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerBackDodge = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerSlide() {
        if (playerSlide != null) return playerSlide;

        BufferedImage[] frames = new BufferedImage[33];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/slide/slide_merged.png"));
            int fw = image.getWidth() / 11;
            int fh = image.getHeight() / 3;
            int count = 0;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 11; col++) {
                    if (count >= 33) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerSlide = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtkNo1() {
        if (playerAtkNo1 != null) return playerAtkNo1;

        BufferedImage[] frames = new BufferedImage[33];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/1x atk/1x atk_merged.png"));
            int fw = image.getWidth() / 7;
            int fh = image.getHeight() / 5;
            int count = 0;
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 7; col++) {
                    if (count >= 33) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerAtkNo1 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2() {
        if (playerAtk2 != null) return playerAtk2;

        BufferedImage[] frames = new BufferedImage[47];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/2x atk/2x atk_merged(long).png"));
            int fw = image.getWidth() / 8;
            int fh = image.getHeight() / 6;
            int count = 0;
            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 8; col++) {
                    if (count >= 47) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerAtk2 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtk3() {
        if (playerAtk3 != null) return playerAtk3;

        BufferedImage[] frames = new BufferedImage[67];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/3x atk/3x atk_merged.png"));
            int fw = image.getWidth() / 6;
            int fh = image.getHeight() / 12;
            int count = 0;
            for (int row = 0; row < 12; row++) {
                for (int col = 0; col < 6; col++) {
                    if (count >= 67) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerAtk3 = frames;
        return frames;
    }
    
    public BufferedImage[] loadPlayerAirAtk1() {
        if (playerAirAtk1 != null) return playerAirAtk1;

        BufferedImage[] frames = new BufferedImage[17];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump attack/jump atk 1x/jump attack 1x_merged.png"));
            int fw = image.getWidth() / 10;
            int fh = image.getHeight() / 2;
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 10; col++) {
                    if (count >= 17) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerAirAtk1 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAirAtk2() {
        if (playerAirAtk2 != null) return playerAirAtk2;

        BufferedImage[] frames = new BufferedImage[31];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/jump attack/jump atk 2x/jump atk 2x_merged.png"));
            int fw = image.getWidth() / 14;
            int fh = image.getHeight() / 3;
            int count = 0;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 14; col++) {
                    if (count >= 31) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerAirAtk2 = frames;
        return frames;
    }
     
    public BufferedImage[] loadPlayerDodgeAtk1() {
        if (playerDodgeAtk1 != null) return playerDodgeAtk1;

        BufferedImage[] frames = new BufferedImage[37];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 1x/dodge atk 1x_merged.png"));
            int fw = image.getWidth() / 7;
            int fh = image.getHeight() / 6;
            int count = 0;
            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 7; col++) {
                    if (count >= 37) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerDodgeAtk1 = frames;
        return frames;
    }
 
    public BufferedImage[] loadPlayerDodgeAtk2() {
        if (playerDodgeAtk2 != null) return playerDodgeAtk2;

        BufferedImage[] frames = new BufferedImage[31];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/dodge atk/dodge atk 2x/dodge atk 2x_merged.png"));
            int fw = image.getWidth() / 14;
            int fh = image.getHeight() / 3;
            int count = 0;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 14; col++) {
                    if (count >= 31) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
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

        BufferedImage[] frames = new BufferedImage[11];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/2x-1 atk/2x-1 atk_merged.png"));
            int fw = image.getWidth() / 11;
            int fh = image.getHeight() / 1;
            int count = 0;
            for (int row = 0; row < 1; row++) {
                for (int col = 0; col < 11; col++) {
                    if (count >= 11) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        playerAtk2x1 = frames;
        return frames;
    }

    public BufferedImage[] loadPlayerAtk2x2() {
        if (playerAtk2x2 != null) return playerAtk2x2;

        BufferedImage[] frames = new BufferedImage[19];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/2x-2 atk/2x-2 atk_merged.png"));
            int fw = image.getWidth() / 8;
            int fh = image.getHeight() / 3;
            int count = 0;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 8; col++) {
                    if (count >= 19) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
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

    private BufferedImage[] loadEnemySheet(String path, int frameCount) {
        BufferedImage[] frames = new BufferedImage[frameCount];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream(path));
            int fw = image.getWidth() / frameCount;
            int fh = image.getHeight();
            for (int i = 0; i < frameCount; i++) {
                frames[i] = image.getSubimage(i * fw, 0, fw, fh);
            }
            Enemy.fillBlankFrames(frames, path);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadSlimeIdle() {
        if (slimeIdle == null) slimeIdle = loadEnemySheet("/Enemies/Slime/idle.png", 7);
        return slimeIdle;
    }

    public BufferedImage[] loadSlimeRun() {
        if (slimeRun == null) slimeRun = loadEnemySheet("/Enemies/Slime/run.png", 6);
        return slimeRun;
    }

    public BufferedImage[] loadSlimeAttack() {
        if (slimeAttack == null) slimeAttack = loadEnemySheet("/Enemies/Slime/attack.png", 11);
        return slimeAttack;
    }

    public BufferedImage[] loadSlimeHurt() {
        if (slimeHurt == null) slimeHurt = loadEnemySheet("/Enemies/Slime/hurt.png", 3);
        return slimeHurt;
    }

    public BufferedImage[] loadSlimeDeath() {
        if (slimeDeath == null) slimeDeath = loadEnemySheet("/Enemies/Slime/death.png", 12);
        return slimeDeath;
    }

    public BufferedImage[] loadBushIdle() {
        if (bushIdle == null) bushIdle = loadEnemySheet("/Enemies/Bush/idle.png", 8);
        return bushIdle;
    }

    public BufferedImage[] loadBushRun() {
        if (bushRun == null) bushRun = loadEnemySheet("/Enemies/Bush/run.png", 7);
        return bushRun;
    }

    public BufferedImage[] loadBushAttack() {
        if (bushAttack == null) bushAttack = loadEnemySheet("/Enemies/Bush/attack.png", 16);
        return bushAttack;
    }

    public BufferedImage[] loadBushHurt() {
        if (bushHurt == null) bushHurt = loadEnemySheet("/Enemies/Bush/hurt.png", 3);
        return bushHurt;
    }

    public BufferedImage[] loadBushDeath() {
        if (bushDeath == null) bushDeath = loadEnemySheet("/Enemies/Bush/death.png", 16);
        return bushDeath;
    }

    public BufferedImage[] loadMushroomIdle() {
        if (mushroomIdle == null) mushroomIdle = loadEnemySheet("/Enemies/Mushroom/idle.png", 7);
        return mushroomIdle;
    }

    public BufferedImage[] loadMushroomRun() {
        if (mushroomRun == null) mushroomRun = loadEnemySheet("/Enemies/Mushroom/run.png", 8);
        return mushroomRun;
    }

    public BufferedImage[] loadMushroomAttack() {
        if (mushroomAttack == null) mushroomAttack = loadEnemySheet("/Enemies/Mushroom/attack.png", 10);
        return mushroomAttack;
    }

    public BufferedImage[] loadMushroomHurt() {
        if (mushroomHurt == null) mushroomHurt = loadEnemySheet("/Enemies/Mushroom/hurt.png", 4);
        return mushroomHurt;
    }

    public BufferedImage[] loadMushroomDeath() {
        if (mushroomDeath == null) mushroomDeath = loadEnemySheet("/Enemies/Mushroom/death.png", 11);
        return mushroomDeath;
    }

    public BufferedImage[] loadMushroomStun() {
        if (mushroomStun == null) mushroomStun = loadEnemySheet("/Enemies/Mushroom/stun.png", 19);
        return mushroomStun;
    }

    public BufferedImage[] loadGolemIdle() {
        if (golemIdle == null) golemIdle = loadEnemySheet("/Enemies/Golem/idle.png", 4);
        return golemIdle;
    }

    public BufferedImage[] loadGolemWalk() {
        if (golemWalk == null) golemWalk = loadEnemySheet("/Enemies/Golem/run.png", 16);
        return golemWalk;
    }

    public BufferedImage[] loadGolemAttack() {
        if (golemAttack == null) golemAttack = loadEnemySheet("/Enemies/Golem/attack.png", 15);
        return golemAttack;
    }

    public BufferedImage[] loadGolemHurt() {
        if (golemHurt == null) golemHurt = loadEnemySheet("/Enemies/Golem/hurt.png", 6);
        return golemHurt;
    }

    public BufferedImage[] loadGolemDeath() {
        if (golemDeath == null) golemDeath = loadEnemySheet("/Enemies/Golem/death.png", 38);
        return golemDeath;
    }

    private BufferedImage[] flipFramesHorizontal(BufferedImage[] src) {
        if (src == null) return null;
        BufferedImage[] flipped = new BufferedImage[src.length];
        for (int i = 0; i < src.length; i++) {
            if (src[i] == null) continue;
            int w = src[i].getWidth();
            int h = src[i].getHeight();
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2 = out.createGraphics();
            g2.drawImage(src[i], w, 0, -w, h, null);
            g2.dispose();
            flipped[i] = out;
        }
        return flipped;
    }

    public BufferedImage[] loadBossIdle() {
        if (bossIdle == null) bossIdle = loadEnemySheet("/Enemies/Boss/boss_idle_sheet.png", 28);
        return bossIdle;
    }

    public BufferedImage[] loadBossWalk() {
        if (bossWalk == null) bossWalk = loadEnemySheet("/Enemies/Boss/boss_walk_sheet.png", 22);
        return bossWalk;
    }

    public BufferedImage[] loadBossAttack() {
        if (bossAttack == null) bossAttack = loadEnemySheet("/Enemies/Boss/boss_atk_phase1_sheet.png", 89);
        return bossAttack;
    }

    public BufferedImage[] loadBossSpellCast() {
        if (bossSpellCast == null) bossSpellCast = loadEnemySheet("/Enemies/Boss/boss_spell_cast_sheet.png", 45);
        return bossSpellCast;
    }

    public BufferedImage[] loadBossHurt() {
        if (bossHurt == null) bossHurt = loadEnemySheet("/Enemies/Boss/boss_hit_sheet.png", 23);
        return bossHurt;
    }

    public BufferedImage[] loadBossDeath() {
        if (bossDeath == null) bossDeath = loadEnemySheet("/Enemies/Boss/boss_dead_sheet.png", 49);
        return bossDeath;
    }

    public BufferedImage[] loadBossBullet() {
        if (bossBullet == null) bossBullet = flipFramesHorizontal(loadEnemySheet("/Enemies/Boss/bullet_flying_sheet.png", 32));
        return bossBullet;
    }

    public BufferedImage[] loadBossBulletDecay() {
        if (bossBulletDecay == null) bossBulletDecay = flipFramesHorizontal(loadEnemySheet("/Enemies/Boss/bullet_decay_sheet.png", 29));
        return bossBulletDecay;
    }

    public BufferedImage[] loadBossBlock() {
        if (bossBlock == null) bossBlock = loadEnemySheet("/Enemies/Boss/boss_block_sheet.png", 3);
        return bossBlock;
    }

    public BufferedImage[] loadBossCounter() {
        if (bossCounter == null) bossCounter = loadEnemySheet("/Enemies/Boss/boss_counter_sheet.png", 29);
        return bossCounter;
    }

    public BufferedImage[] loadShadowDemonIdle() {
        if (shadowDemonIdle == null) shadowDemonIdle = loadEnemySheet("/Enemies/ShadowDemon/npc2222_idle.png", 8);
        return shadowDemonIdle;
    }
    public BufferedImage[] loadShadowDemonRun() {
        if (shadowDemonRun == null) shadowDemonRun = loadEnemySheet("/Enemies/ShadowDemon/npc2222_run.png", 8);
        return shadowDemonRun;
    }
    public BufferedImage[] loadShadowDemonCombo() {
        if (shadowDemonCombo == null) shadowDemonCombo = loadEnemySheet("/Enemies/ShadowDemon/npc2222_combo.png", 28);
        return shadowDemonCombo;
    }
    public BufferedImage[] loadShadowDemonHit() {
        if (shadowDemonHit == null) shadowDemonHit = loadEnemySheet("/Enemies/ShadowDemon/npc2222_hit.png", 5);
        return shadowDemonHit;
    }
    public BufferedImage[] loadShadowDemonDeath() {
        if (shadowDemonDeath == null) shadowDemonDeath = loadEnemySheet("/Enemies/ShadowDemon/npc2222_death.png", 10);
        return shadowDemonDeath;
    }

    public BufferedImage[] loadSpearKnightIdle() {
        if (spearKnightIdle == null) spearKnightIdle = loadEnemySheet("/Enemies/SpearKnight/npc_idle.png", 8);
        return spearKnightIdle;
    }
    public BufferedImage[] loadSpearKnightRun() {
        if (spearKnightRun == null) spearKnightRun = loadEnemySheet("/Enemies/SpearKnight/npc_run.png", 8);
        return spearKnightRun;
    }
    public BufferedImage[] loadSpearKnightAtk1() {
        if (spearKnightAtk1 == null) spearKnightAtk1 = loadEnemySheet("/Enemies/SpearKnight/npc_atk1.png", 15);
        return spearKnightAtk1;
    }
    public BufferedImage[] loadSpearKnightAtk2() {
        if (spearKnightAtk2 == null) spearKnightAtk2 = loadEnemySheet("/Enemies/SpearKnight/npc_atk2.png", 19);
        return spearKnightAtk2;
    }
    public BufferedImage[] loadSpearKnightSpellCast() {
        if (spearKnightSpellCast == null) spearKnightSpellCast = loadEnemySheet("/Enemies/SpearKnight/npc_spell_cast.png", 8);
        return spearKnightSpellCast;
    }
    public BufferedImage[] loadSpearKnightHit() {
        if (spearKnightHit == null) spearKnightHit = loadEnemySheet("/Enemies/SpearKnight/npc_hit.png", 3);
        return spearKnightHit;
    }
    public BufferedImage[] loadSpearKnightDeath() {
        if (spearKnightDeath == null) spearKnightDeath = loadEnemySheet("/Enemies/SpearKnight/npc_death.png", 13);
        return spearKnightDeath;
    }

    public BufferedImage[] loadDjuac2P1Idle() {
        if (djuac2P1Idle == null) djuac2P1Idle = loadEnemySheet("/Enemies/Djuac2/p1_idle_48f.png", 48);
        return djuac2P1Idle;
    }
    public BufferedImage[] loadDjuac2P1Walk() {
        if (djuac2P1Walk == null) djuac2P1Walk = loadEnemySheet("/Enemies/Djuac2/p1_walk_12f.png", 12);
        return djuac2P1Walk;
    }
    public BufferedImage[] loadDjuac2P1Atk() {
        if (djuac2P1Atk == null) djuac2P1Atk = loadEnemySheet("/Enemies/Djuac2/p1_atk_19f.png", 19);
        return djuac2P1Atk;
    }
    public BufferedImage[] loadDjuac2P1ShieldPulse() {
        if (djuac2P1ShieldPulse == null) djuac2P1ShieldPulse = loadEnemySheet("/Enemies/Djuac2/p1_shield_pulse_13f.png", 13);
        return djuac2P1ShieldPulse;
    }
    public BufferedImage[] loadDjuac2P1ToP2Break() {
        if (djuac2P1ToP2Break == null) djuac2P1ToP2Break = loadEnemySheet("/Enemies/Djuac2/p1_to_p2_break_43f.png", 43);
        return djuac2P1ToP2Break;
    }
    public BufferedImage[] loadDjuac2P2Idle() {
        if (djuac2P2Idle == null) djuac2P2Idle = loadEnemySheet("/Enemies/Djuac2/p2_idle_44f.png", 44);
        return djuac2P2Idle;
    }
    public BufferedImage[] loadDjuac2P2Walk() {
        if (djuac2P2Walk == null) djuac2P2Walk = loadEnemySheet("/Enemies/Djuac2/p2_walk_12f.png", 12);
        return djuac2P2Walk;
    }
    public BufferedImage[] loadDjuac2P2Atk() {
        if (djuac2P2Atk == null) djuac2P2Atk = loadEnemySheet("/Enemies/Djuac2/p2_atk_31f.png", 31);
        return djuac2P2Atk;
    }
    public BufferedImage[] loadDjuac2P2Hurt() {
        if (djuac2P2Hurt == null) djuac2P2Hurt = loadEnemySheet("/Enemies/Djuac2/p2_hurt_11f.png", 11);
        return djuac2P2Hurt;
    }
    public BufferedImage[] loadDjuac2P2Death() {
        if (djuac2P2Death == null) djuac2P2Death = loadEnemySheet("/Enemies/Djuac2/p2_death_23f.png", 23);
        return djuac2P2Death;
    }

    public BufferedImage[] loadWolfIdle() {
        if (wolfIdle == null) wolfIdle = loadEnemySheet("/Enemies/SilverWolf/wolf_idle_sheet.png", 22);
        return wolfIdle;
    }

    public BufferedImage[] loadWolfRun() {
        if (wolfRun == null) wolfRun = loadEnemySheet("/Enemies/SilverWolf/wolf_run_sheet.png", 12);
        return wolfRun;
    }

    public BufferedImage[] loadWolfAtkSingle() {
        if (wolfAtkSingle == null) wolfAtkSingle = loadEnemySheet("/Enemies/SilverWolf/wolf_atk_single_sheet.png", 13);
        return wolfAtkSingle;
    }

    public BufferedImage[] loadWolfAtkDouble() {
        if (wolfAtkDouble == null) wolfAtkDouble = loadEnemySheet("/Enemies/SilverWolf/wolf_atk_double_sheet.png", 23);
        return wolfAtkDouble;
    }

    public BufferedImage[] loadWolfAtkBite() {
        if (wolfAtkBite == null) wolfAtkBite = loadEnemySheet("/Enemies/SilverWolf/wolf_atk_bite_sheet.png", 47);
        return wolfAtkBite;
    }

    public BufferedImage[] loadWolfHurt() {
        if (wolfHurt == null) wolfHurt = loadEnemySheet("/Enemies/SilverWolf/wolf_hurt_sheet.png", 7);
        return wolfHurt;
    }

    public BufferedImage[] loadWolfDeath() {
        if (wolfDeath == null) wolfDeath = loadEnemySheet("/Enemies/SilverWolf/wolf_death_sheet.png", 41);
        return wolfDeath;
    }

    public BufferedImage[] loadSmoke2Platformer() {
        if (smoke2Platformer == null) smoke2Platformer = loadEnemySheet("/VFX/smoke2_platformer_sheet.png", 6);
        return smoke2Platformer;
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

        BufferedImage[] frames = new BufferedImage[43];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/hurt/normal hit.png"));
            int fw = image.getWidth() / 24;
            int fh = image.getHeight() / 2;
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 24; col++) {
                    if (count >= 43) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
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
        NecroBlaster = loadSpriteStrip(new String[] { "/VFX/NecroSet/projectile_2x_framegen_sheet_32f.png" }, 0, 0, 32);
        return NecroBlaster;
    }

    public BufferedImage[] loadNecroSwing() {
        if (NecroSwing != null) return NecroSwing;

        BufferedImage[] frames = new BufferedImage[33];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/atk/1x atk/1x atk_char.png"));
            int fw = image.getWidth() / 13;
            int fh = image.getHeight() / 3;
            int count = 0;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 13; col++) {
                    if (count >= 33) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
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
        NecroHit = loadSpriteStrip(new String[] { "/VFX/NecroSet/decay_2x_framegen_sheet_27f.png" }, 0, 0, 27);
        return NecroHit;
    }

    public BufferedImage[] loadThunderCast() {
        if (thunderCast != null) return thunderCast;
        thunderCast = loadSpriteStrip(new String[] { "/VFX/Thunder/thunder_cast_15f.png" }, 0, 0, 15);
        return thunderCast;
    }

    public BufferedImage[] loadThunderBolt() {
        if (thunderBolt != null) return thunderBolt;
        thunderBolt = loadSpriteStrip(new String[] { "/VFX/Thunder/thunder_loop_16f.png" }, 0, 0, 16);
        return thunderBolt;
    }

    public BufferedImage[] loadThunderHit() {
        if (thunderHit != null) return thunderHit;
        thunderHit = loadSpriteStrip(new String[] { "/VFX/Thunder/thunder_hit_11f.png" }, 0, 0, 11);
        return thunderHit;
    }

    public BufferedImage[] loadIceLance() {
        if (iceLance != null) return iceLance;
        iceLance = loadSpriteStrip(new String[] { "/VFX/Ice/ice_lance_20f.png" }, 0, 0, 20);
        return iceLance;
    }

    public BufferedImage[] loadIceHit() {
        if (iceHit != null) return iceHit;
        iceHit = loadSpriteStrip(new String[] { "/VFX/Ice/ice_hit_15f.png" }, 0, 0, 15);
        return iceHit;
    }

    public BufferedImage[] loadFireFistLoop() {
        if (fireFistLoop != null) return fireFistLoop;
        fireFistLoop = loadSpriteStrip(new String[] { "/VFX/Fire/fire_fist_loop_30f.png" }, 0, 0, 30);
        return fireFistLoop;
    }

    public BufferedImage[] loadFireFistDecay() {
        if (fireFistDecay != null) return fireFistDecay;
        fireFistDecay = loadSpriteStrip(new String[] { "/VFX/Fire/fire_fist_decay_11f.png" }, 0, 0, 11);
        return fireFistDecay;
    }

    public BufferedImage[] loadVineWhip() {
        if (vineWhip != null) return vineWhip;
        vineWhip = loadSpriteStrip(new String[] { "/VFX/Nature/vine_whip_25f.png" }, 0, 0, 25);
        return vineWhip;
    }

    public BufferedImage[] loadTutorialNpc() {
        if (tutorialNpc != null) return tutorialNpc;
        tutorialNpc = loadSpriteStrip(new String[] { "/NPC/tutorial_npc.png" }, 64, 64, 4);
        return tutorialNpc;
    }

    public BufferedImage[] loadJumpParticle() {
        if (jumpParticle != null) return jumpParticle;
        jumpParticle = loadSpriteStrip(new String[] { "/VFX/jump_particle_2x_sheet_23f.png" }, 0, 0, 23);
        return jumpParticle;
    }
    public BufferedImage[] loadCampfireFx() {
        if (campfireFx != null) return campfireFx;
        campfireFx = loadSpriteStrip(new String[] { "/VFX/campfire_12f.png" }, 0, 0, 12);
        return campfireFx;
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

        BufferedImage[] frames = new BufferedImage[47];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/platformer character pack_v1/hurt/sprite sheets/hard hit.png"));
            int fw = image.getWidth() / 24;
            int fh = image.getHeight() / 2;
            int count = 0;
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 24; col++) {
                    if (count >= 47) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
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

        BufferedImage[] frames = new BufferedImage[63];
        try {
            BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/platformer character pack_v1/healing/sprite sheets/healing_merged.png"));
            int fw = image.getWidth() / 19;
            int fh = image.getHeight() / 4;
            int count = 0;
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 19; col++) {
                    if (count >= 63) {
                        break;
                    }
                    frames[count] = image.getSubimage(col * fw, row * fh, fw, fh);
                    count++;
                }
            }
        } catch (Exception e) {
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
        String[] candidatePaths = {
            "/VFX/KeyStoneTrigger/04_frost_emblem.png",
            "/StatusEffect/04_frost_emblem.png",
            "/VFX/04_frost_emblem.png",
            "/04_frost_emblem.png"
        };
        shieldtrigger = loadSpriteStrip(candidatePaths, 0, 0, 0);
        return shieldtrigger;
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

        String path = "/NPC/blacksmith.png";
        int totalFrames = 7;
        BufferedImage[] frames = new BufferedImage[totalFrames];

        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / totalFrames;
            int fh = sheet.getHeight();
            for (int col = 0; col < totalFrames; col++) {
                frames[col] = sheet.getSubimage(col * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        blacksmith = frames;
        return frames;
    }
    public BufferedImage[] loadChronoClock() {
        if (chronoClock != null) return chronoClock;

        String path = "/VFX/ChronoClock.png";
        int totalFrames = 80;
        BufferedImage[] frames = new BufferedImage[totalFrames];

        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }

            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / 21;
            int fh = sheet.getHeight() / 4;
            int index = 0;
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 21; col++) {
                    if (index >= totalFrames) {
                        break;
                    }
                    BufferedImage sub = sheet.getSubimage(col * fw, row * fh, fw, fh);
                    BufferedImage copy = new BufferedImage(fw, fh, BufferedImage.TYPE_INT_ARGB);
                    java.awt.Graphics2D g2 = copy.createGraphics();
                    g2.drawImage(sub, 0, 0, null);
                    g2.dispose();
                    frames[index++] = copy;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        chronoClock = frames;
        return frames;
    }

    public BufferedImage[] loadChronusCycle() {
        if (chronusCycle != null) return chronusCycle;

        String path = "/VFX/ChronusCycle.png";
        int cols = 8;
        int rows = 7;
        int totalFrames = 49;
        BufferedImage[] frames = new BufferedImage[totalFrames];

        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }

            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / cols;
            int fh = sheet.getHeight() / rows;
            int index = 0;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    if (index >= totalFrames) {
                        break;
                    }
                    frames[index++] = sheet.getSubimage(col * fw, row * fh, fw, fh);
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
        int totalFrames = 8;
        BufferedImage[] frames = new BufferedImage[totalFrames];

        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / totalFrames;
            int fh = sheet.getHeight();
            for (int col = 0; col < totalFrames; col++) {
                frames[col] = sheet.getSubimage(col * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        jeweler = frames;
        return jeweler;
    }

    public BufferedImage[] loadRainSplash() {
        if (rainSplash != null) return rainSplash;
        int totalFrames = 12;
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try (java.io.InputStream is = getClass().getResourceAsStream("/VFX/RainSplash.png")) {
            if (is == null) {
                System.err.println("Khong tim thay file: /VFX/RainSplash.png");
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
        rainSplash = frames;
        return frames;
    }


    /**
     * Hàm cắt sprite sheet tổng quát hỗ trợ cả dải ngang (1 hàng) và lưới nhiều hàng.
     * Nếu frameWidth <= 0 hoặc frameHeight <= 0 sẽ tự suy ra frame vuông theo chiều cao ảnh.
     */
    private BufferedImage[] loadSpriteStrip(String[] candidatePaths, int frameWidth, int frameHeight, int expectedFrames) {
        BufferedImage sheet = null;
        for (String path : candidatePaths) {
            try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
                if (is != null) {
                    sheet = ImageIO.read(is);
                    if (sheet != null) break;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (sheet == null) {
            System.err.println("Không tìm thấy sprite sheet: " + (candidatePaths.length > 0 ? candidatePaths[0] : "unknown"));
            return new BufferedImage[Math.max(1, expectedFrames)];
        }

        int fh = (frameHeight > 0) ? Math.min(frameHeight, sheet.getHeight()) : sheet.getHeight();
        int fw;
        if (frameWidth > 0) {
            fw = Math.min(frameWidth, sheet.getWidth());
        } else if (expectedFrames > 0) {
            fw = Math.max(1, sheet.getWidth() / expectedFrames);
        } else {
            fw = Math.max(1, fh); // Mặc định frame vuông (ví dụ 72x72)
        }

        int cols = Math.max(1, sheet.getWidth() / fw);
        int rows = Math.max(1, sheet.getHeight() / fh);
        int total = (expectedFrames > 0) ? Math.min(expectedFrames, cols * rows) : (cols * rows);

        BufferedImage[] frames = new BufferedImage[total];
        for (int i = 0; i < total; i++) {
            int col = i % cols;
            int row = i / cols;
            int x = col * fw;
            int y = row * fh;
            int w = Math.min(fw, sheet.getWidth() - x);
            int h = Math.min(fh, sheet.getHeight() - y);
            if (w > 0 && h > 0) {
                frames[i] = sheet.getSubimage(x, y, w, h);
            }
        }
        return frames;
    }

    private BufferedImage[] loadStatusSheet(String effectFolder, String color, int sizePx, int totalFrames) {
        String sizeFolder = sizePx + "px";
        String[] candidatePaths = {
            "/status/" + sizeFolder + "/" + effectFolder + "/" + color + "/sheet.png",
            "/StatusEffect/" + sizeFolder + "/" + effectFolder + "/" + color + "/sheet.png",
            "/" + sizeFolder + "/" + effectFolder + "/" + color + "/sheet.png"
        };
        return loadSpriteStrip(candidatePaths, 0, 0, totalFrames);
    }

    private BufferedImage[] loadStatusCustomSheet(String fileName) {
        String[] candidatePaths = {
            "/StatusEffect/" + fileName,
            "/status/" + fileName,
            "/VFX/" + fileName,
            "/" + fileName
        };
        return loadSpriteStrip(candidatePaths, 0, 0, 0);
    }

    public BufferedImage[] loadStatusStun() {
        if (statusStun != null) return statusStun;
        statusStun = loadGridSheet("/StatusEffect/stun_stars.png", 48, 32, 32);
        return statusStun;
    }

    public BufferedImage[] loadStatusNature() {
        if (statusNature != null) return statusNature;
        statusNature = loadStatusCustomSheet("03_nature_leaf.png");
        return statusNature;
    }

    public BufferedImage[] loadStatusPoison() {
        if (statusPoison != null) return statusPoison;
        statusPoison = loadStatusCustomSheet("05_poison_fangs.png");
        return statusPoison;
    }

    private BufferedImage[] loadGridSheet(String path, int fw, int fh, int totalFrames) {
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            int cols = Math.max(1, sheet.getWidth() / fw);
            for (int i = 0; i < totalFrames; i++) {
                int r = i / cols;
                int c = i % cols;
                if ((c + 1) * fw <= sheet.getWidth() && (r + 1) * fh <= sheet.getHeight()) {
                    frames[i] = sheet.getSubimage(c * fw, r * fh, fw, fh);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadStatusBurn() {
        if (statusBurn != null) return statusBurn;
        statusBurn = loadGridSheet("/StatusEffect/burn_aura.png", 48, 64, 24);
        return statusBurn;
    }

    public BufferedImage[] loadStatusCharm() {
        if (statusCharm != null) return statusCharm;
        statusCharm = loadGridSheet("/StatusEffect/charm_hearts.png", 40, 40, 40);
        return statusCharm;
    }

    public BufferedImage[] loadStatusSleep() {
        if (statusSleep != null) return statusSleep;
        statusSleep = loadGridSheet("/StatusEffect/sleep_zzz.png", 40, 48, 60);
        return statusSleep;
    }

    public BufferedImage[] loadStatusDebuff() {
        if (statusDebuff != null) return statusDebuff;
        statusDebuff = loadGridSheet("/StatusEffect/debuff_arrow.png", 44, 60, 26);
        return statusDebuff;
    }

    public BufferedImage[] loadStatusShield() {
        if (statusShield != null) return statusShield;
        statusShield = loadGridSheet("/StatusEffect/shield_bubble.png", 72, 88, 32);
        return statusShield;
    }

    public BufferedImage[] loadReactionShatter() {
        if (reactionShatter != null) return reactionShatter;
        reactionShatter = loadGridSheet("/VFX/Reactions/shatter_ice.png", 96, 96, 31);
        return reactionShatter;
    }

    public BufferedImage[] loadReactionThermal() {
        if (reactionThermal != null) return reactionThermal;
        reactionThermal = loadGridSheet("/VFX/Reactions/thermal_shock.png", 96, 96, 33);
        return reactionThermal;
    }

    public BufferedImage[] loadReactionVenom() {
        if (reactionVenom != null) return reactionVenom;
        reactionVenom = loadGridSheet("/VFX/Reactions/venom_detonate.png", 128, 128, 53);
        return reactionVenom;
    }

    public BufferedImage[] loadReactionDivine() {
        if (reactionDivine != null) return reactionDivine;
        reactionDivine = loadGridSheet("/VFX/Reactions/divine_smite.png", 80, 120, 27);
        return reactionDivine;
    }

    public BufferedImage[] loadReactionNightmare() {
        if (reactionNightmare != null) return reactionNightmare;
        reactionNightmare = loadGridSheet("/VFX/Reactions/nightmare_void.png", 96, 96, 41);
        return reactionNightmare;
    }

    public BufferedImage[] loadReactionOverload() {
        if (reactionOverload != null) return reactionOverload;
        reactionOverload = loadGridSheet("/VFX/Reactions/overload_burst.png", 112, 112, 25);
        return reactionOverload;
    }

    public BufferedImage[] loadReactionSanctuary() {
        if (reactionSanctuary != null) return reactionSanctuary;
        reactionSanctuary = loadGridSheet("/VFX/Reactions/sanctuary_purify.png", 60, 88, 31);
        return reactionSanctuary;
    }

    public BufferedImage[] loadStatusFrozen() {
        if (statusFrozen != null) return statusFrozen;
        statusFrozen = loadGridSheet("/StatusEffect/freeze_block.png", 64, 64, 32);
        return statusFrozen;
    }

    public BufferedImage[] loadStatusHeal() {
        if (statusHeal != null) return statusHeal;
        statusHeal = loadStatusCustomSheet("03_heal_plus.png");
        return statusHeal;
    }

    public BufferedImage[] loadStatusBuff() {
        if (statusBuff != null) return statusBuff;
        statusBuff = loadStatusCustomSheet("04_buff_arrows.png");
        return statusBuff;
    }

    public BufferedImage[] loadStatusCurse() {
        if (statusCurse != null) return statusCurse;
        statusCurse = loadStatusCustomSheet("02_reaper_hood.png");
        return statusCurse;
    }

    public BufferedImage[] loadStatusJudgment() {
        if (statusJudgment != null) return statusJudgment;
        statusJudgment = loadStatusCustomSheet("01_justice_scale.png");
        return statusJudgment;
    }

    private BufferedImage[] loadHitVfxRange(int startIdx, int endIdx) {
        int totalCols = 6;
        int totalRows = 6;
        int count = endIdx - startIdx + 1;
        BufferedImage[] frames = new BufferedImage[count];
        try (java.io.InputStream is = getClass().getResourceAsStream("/VFX/pixel-art-hit-effect-sheet.png")) {
            if (is == null) {
                System.err.println("Không tìm thấy file: /VFX/pixel-art-hit-effect-sheet.png");
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / totalCols;
            int fh = sheet.getHeight() / totalRows;
            for (int i = 0; i < count; i++) {
                int idx = startIdx + i;
                int row = idx / totalCols;
                int col = idx % totalCols;
                frames[i] = sheet.getSubimage(col * fw, row * fh, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadHitVFX1() {
        if (hitVfx1 != null) return hitVfx1;
        hitVfx1 = loadHitVfxRange(3, 13);
        return hitVfx1;
    }

    public BufferedImage[] loadHitVFX2() {
        if (hitVfx2 != null) return hitVfx2;
        hitVfx2 = loadHitVfxRange(14, 23);
        return hitVfx2;
    }

    public BufferedImage[] loadHitVFX3() {
        if (hitVfx3 != null) return hitVfx3;
        hitVfx3 = loadHitVfxRange(24, 33);
        return hitVfx3;
    }

    public BufferedImage[] loadDarkBiteVfx() {
        if (darkBiteVfx != null) return darkBiteVfx;
        int totalFrames = 16;
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try (java.io.InputStream is = getClass().getResourceAsStream("/VFX/DarkBiteVfx.png")) {
            if (is == null) {
                System.err.println("Không tìm thấy file: /VFX/DarkBiteVfx.png");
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
        darkBiteVfx = frames;
        return darkBiteVfx;
    }

    public BufferedImage[] loadStatusFrozenShatter() {
        if (statusFrozenShatter != null) return statusFrozenShatter;
        statusFrozenShatter = loadReactionShatter();
        return statusFrozenShatter;
    }

    private static BufferedImage[] loadCooperStrip(String fileName, int totalFrames) {
        BufferedImage[] frames = new BufferedImage[totalFrames];
        String[] candidatePaths = {
            "/Pet/Cooper/" + fileName,
            "/pet/" + fileName,
            "/" + fileName
        };
        try {
            java.io.InputStream is = null;
            for (String p : candidatePaths) {
                is = GetImageClass.class.getResourceAsStream(p);
                if (is != null) break;
            }
            if (is == null) {
                System.err.println("Không tìm thấy sprite Cooper: " + fileName);
                return frames;
            }
            try (java.io.InputStream stream = is) {
                BufferedImage sheet = ImageIO.read(stream);
                if (sheet != null && totalFrames > 0) {
                    int fw = sheet.getWidth() / totalFrames;
                    int fh = sheet.getHeight();
                    for (int i = 0; i < totalFrames; i++) {
                        frames[i] = sheet.getSubimage(i * fw, 0, fw, fh);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return frames;
    }

    public static BufferedImage[] loadCooperFly() {
        if (cooperFly != null) return cooperFly;
        cooperFly = loadCooperStrip("coopers_fly.png", 12);
        return cooperFly;
    }

    public static BufferedImage[] loadCooperIdle() {
        if (cooperIdle != null) return cooperIdle;
        cooperIdle = loadCooperStrip("coopers_idle.png", 20);
        return cooperIdle;
    }

    public static BufferedImage[] loadCooperFlyToRest() {
        if (cooperFlyToRest != null) return cooperFlyToRest;
        cooperFlyToRest = loadCooperStrip("coopers_fly_to_rest.png", 31);
        return cooperFlyToRest;
    }

    public static BufferedImage[] loadCooperRestToFly() {
        if (cooperRestToFly != null) return cooperRestToFly;
        cooperRestToFly = loadCooperStrip("coopers_rest_to_fly.png", 75);
        return cooperRestToFly;
    }

    private static BufferedImage[] loadImpStrip(String fileName, int totalFrames) {
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try (java.io.InputStream is = GetImageClass.class.getResourceAsStream("/Enemies/Imp/" + fileName)) {
            if (is == null) {
                System.err.println("Không tìm thấy sprite Imp: " + fileName);
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            if (sheet != null && totalFrames > 0) {
                int fw = sheet.getWidth() / totalFrames;
                int fh = sheet.getHeight();
                for (int i = 0; i < totalFrames; i++) {
                    frames[i] = sheet.getSubimage(i * fw, 0, fw, fh);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadImpIdle() {
        if (impIdle != null) return impIdle;
        impIdle = loadImpStrip("imp_idle.png", 14);
        return impIdle;
    }

    public BufferedImage[] loadImpWalk() {
        if (impWalk != null) return impWalk;
        impWalk = loadImpStrip("imp_walk.png", 14);
        return impWalk;
    }

    public BufferedImage[] loadImpAttack() {
        if (impAttack != null) return impAttack;
        impAttack = loadImpStrip("imp_attack.png", 17);
        return impAttack;
    }

    public BufferedImage[] loadImpHurt() {
        if (impHurt != null) return impHurt;
        impHurt = loadImpStrip("imp_hurt.png", 11);
        return impHurt;
    }

    public BufferedImage[] loadImpDeath() {
        if (impDeath != null) return impDeath;
        impDeath = loadImpStrip("imp_death.png", 15);
        return impDeath;
    }

    public BufferedImage[] loadTheEyeIdle() {
        if (theEyeIdle != null) return theEyeIdle;
        theEyeIdle = loadEnemySheet("/Enemies/TheEye/eye_idle.png", 40);
        return theEyeIdle;
    }

    public BufferedImage[] loadTheEyeAttack() {
        if (theEyeAttack != null) return theEyeAttack;
        theEyeAttack = loadEnemySheet("/Enemies/TheEye/eye_attack.png", 49);
        return theEyeAttack;
    }

    public BufferedImage[] loadTheEyeDeath() {
        if (theEyeDeath != null) return theEyeDeath;
        theEyeDeath = loadEnemySheet("/Enemies/TheEye/eye_death.png", 29);
        return theEyeDeath;
    }

    public BufferedImage[] loadPoisonSkullIdle() {
        if (poisonSkullIdle != null) return poisonSkullIdle;
        poisonSkullIdle = loadEnemySheet("/Enemies/PoisonSkull/poison_skull_idle.png", 26);
        return poisonSkullIdle;
    }

    public BufferedImage[] loadPoisonSkullWalk() {
        if (poisonSkullWalk != null) return poisonSkullWalk;
        poisonSkullWalk = loadEnemySheet("/Enemies/PoisonSkull/poison_skull_walk.png", 16);
        return poisonSkullWalk;
    }

    public BufferedImage[] loadPoisonSkullAttack() {
        if (poisonSkullAttack != null) return poisonSkullAttack;
        poisonSkullAttack = loadEnemySheet("/Enemies/PoisonSkull/poison_skull_attack.png", 31);
        return poisonSkullAttack;
    }

    public BufferedImage[] loadPoisonSkullHurt() {
        if (poisonSkullHurt != null) return poisonSkullHurt;
        poisonSkullHurt = loadEnemySheet("/Enemies/PoisonSkull/poison_skull_hurt.png", 11);
        return poisonSkullHurt;
    }

    public BufferedImage[] loadPoisonSkullDeath() {
        if (poisonSkullDeath != null) return poisonSkullDeath;
        poisonSkullDeath = loadEnemySheet("/Enemies/PoisonSkull/poison_skull_death.png", 21);
        return poisonSkullDeath;
    }

    public BufferedImage[] loadWraithIdle() {
        if (wraithIdle != null) return wraithIdle;
        wraithIdle = loadEnemySheet("/Enemies/Wraith/wraith_idle.png", 20);
        return wraithIdle;
    }

    public BufferedImage[] loadWraithWalk() {
        if (wraithWalk != null) return wraithWalk;
        wraithWalk = loadEnemySheet("/Enemies/Wraith/wraith_walk.png", 16);
        return wraithWalk;
    }

    public BufferedImage[] loadWraithAtk1() {
        if (wraithAtk1 != null) return wraithAtk1;
        wraithAtk1 = loadEnemySheet("/Enemies/Wraith/wraith_atk1.png", 19);
        return wraithAtk1;
    }

    public BufferedImage[] loadWraithAtk2() {
        if (wraithAtk2 != null) return wraithAtk2;
        wraithAtk2 = loadEnemySheet("/Enemies/Wraith/wraith_atk2.png", 19);
        return wraithAtk2;
    }

    public BufferedImage[] loadWraithAtk3() {
        if (wraithAtk3 != null) return wraithAtk3;
        wraithAtk3 = loadEnemySheet("/Enemies/Wraith/wraith_atk3.png", 43);
        return wraithAtk3;
    }

    public BufferedImage[] loadWraithDeath() {
        if (wraithDeath != null) return wraithDeath;
        wraithDeath = loadEnemySheet("/Enemies/Wraith/wraith_death.png", 41);
        return wraithDeath;
    }


    public BufferedImage[] loadSporeMushroomIdle() {
        if (sporeMushroomIdle == null) sporeMushroomIdle = loadEnemySheet("/Enemies/SporeMushroom/idle.png", 4);
        return sporeMushroomIdle;
    }

    public BufferedImage[] loadSporeMushroomMove() {
        if (sporeMushroomMove == null) sporeMushroomMove = loadEnemySheet("/Enemies/SporeMushroom/move.png", 12);
        return sporeMushroomMove;
    }

    public BufferedImage[] loadSporeMushroomAttack() {
        if (sporeMushroomAttack == null) sporeMushroomAttack = loadEnemySheet("/Enemies/SporeMushroom/attack.png", 11);
        return sporeMushroomAttack;
    }

    public BufferedImage[] loadSporeMushroomHurt() {
        if (sporeMushroomHurt == null) sporeMushroomHurt = loadEnemySheet("/Enemies/SporeMushroom/hurt.png", 5);
        return sporeMushroomHurt;
    }

    public BufferedImage[] loadSporeMushroomDeath() {
        if (sporeMushroomDeath == null) sporeMushroomDeath = loadEnemySheet("/Enemies/SporeMushroom/death.png", 9);
        return sporeMushroomDeath;
    }

    public BufferedImage[] loadGoblinDaggerIdle() {
        if (goblinDaggerIdle == null) goblinDaggerIdle = loadEnemySheet("/Enemies/GoblinDagger/idle.png", 4);
        return goblinDaggerIdle;
    }

    public BufferedImage[] loadGoblinDaggerRun() {
        if (goblinDaggerRun == null) goblinDaggerRun = loadEnemySheet("/Enemies/GoblinDagger/run.png", 12);
        return goblinDaggerRun;
    }

    public BufferedImage[] loadGoblinDaggerAttack() {
        if (goblinDaggerAttack == null) goblinDaggerAttack = loadEnemySheet("/Enemies/GoblinDagger/attack.png", 11);
        return goblinDaggerAttack;
    }

    public BufferedImage[] loadGoblinDaggerHurt() {
        if (goblinDaggerHurt == null) goblinDaggerHurt = loadEnemySheet("/Enemies/GoblinDagger/hurt.png", 5);
        return goblinDaggerHurt;
    }

    public BufferedImage[] loadGoblinDaggerDeath() {
        if (goblinDaggerDeath == null) goblinDaggerDeath = loadEnemySheet("/Enemies/GoblinDagger/death.png", 9);
        return goblinDaggerDeath;
    }

    public BufferedImage[] loadOrcBruteIdle() {
        if (orcBruteIdle == null) orcBruteIdle = loadEnemySheet("/Enemies/OrcBrute/idle.png", 4);
        return orcBruteIdle;
    }

    public BufferedImage[] loadOrcBruteWalk() {
        if (orcBruteWalk == null) orcBruteWalk = loadEnemySheet("/Enemies/OrcBrute/walk.png", 12);
        return orcBruteWalk;
    }

    public BufferedImage[] loadOrcBruteAttack() {
        if (orcBruteAttack == null) orcBruteAttack = loadEnemySheet("/Enemies/OrcBrute/attack.png", 11);
        return orcBruteAttack;
    }

    public BufferedImage[] loadOrcBruteHurt() {
        if (orcBruteHurt == null) orcBruteHurt = loadEnemySheet("/Enemies/OrcBrute/hurt.png", 5);
        return orcBruteHurt;
    }

    public BufferedImage[] loadOrcBruteDeath() {
        if (orcBruteDeath == null) orcBruteDeath = loadEnemySheet("/Enemies/OrcBrute/death.png", 9);
        return orcBruteDeath;
    }

    public BufferedImage[] loadWillOWispIdle() {
        if (willOWispIdle == null) willOWispIdle = loadEnemySheet("/Enemies/WillOWisp/idle.png", 12);
        return willOWispIdle;
    }

    public BufferedImage[] loadWillOWispFly() {
        if (willOWispFly == null) willOWispFly = loadEnemySheet("/Enemies/WillOWisp/fly.png", 12);
        return willOWispFly;
    }

    public BufferedImage[] loadWillOWispAttack() {
        if (willOWispAttack == null) willOWispAttack = loadEnemySheet("/Enemies/WillOWisp/attack.png", 11);
        return willOWispAttack;
    }

    public BufferedImage[] loadWillOWispHurt() {
        if (willOWispHurt == null) willOWispHurt = loadEnemySheet("/Enemies/WillOWisp/hurt.png", 5);
        return willOWispHurt;
    }

    public BufferedImage[] loadWillOWispDeath() {
        if (willOWispDeath == null) willOWispDeath = loadEnemySheet("/Enemies/WillOWisp/death.png", 9);
        return willOWispDeath;
    }

    public BufferedImage[] loadAshKnightIdle() {
        if (ashKnightIdle == null) ashKnightIdle = loadEnemySheet("/Enemies/AshKnight/idle.png", 4);
        return ashKnightIdle;
    }

    public BufferedImage[] loadAshKnightWalk() {
        if (ashKnightWalk == null) ashKnightWalk = loadEnemySheet("/Enemies/AshKnight/walk.png", 12);
        return ashKnightWalk;
    }

    public BufferedImage[] loadAshKnightAttack() {
        if (ashKnightAttack == null) ashKnightAttack = loadEnemySheet("/Enemies/AshKnight/attack.png", 11);
        return ashKnightAttack;
    }

    public BufferedImage[] loadAshKnightCharge() {
        if (ashKnightCharge == null) ashKnightCharge = loadEnemySheet("/Enemies/AshKnight/charge.png", 12);
        return ashKnightCharge;
    }

    public BufferedImage[] loadAshKnightLeap() {
        if (ashKnightLeap == null) ashKnightLeap = loadEnemySheet("/Enemies/AshKnight/leap.png", 12);
        return ashKnightLeap;
    }

    public BufferedImage[] loadAshKnightHurt() {
        if (ashKnightHurt == null) ashKnightHurt = loadEnemySheet("/Enemies/AshKnight/hurt.png", 5);
        return ashKnightHurt;
    }

    public BufferedImage[] loadAshKnightDeath() {
        if (ashKnightDeath == null) ashKnightDeath = loadEnemySheet("/Enemies/AshKnight/death.png", 9);
        return ashKnightDeath;
    }


    public BufferedImage[] loadCaveBatIdleFly() {
        if (caveBatIdleFly == null) caveBatIdleFly = loadEnemySheet("/Enemies/CaveBat/idle_fly.png", 18);
        return caveBatIdleFly;
    }
    public BufferedImage[] loadCaveBatFly() {
        if (caveBatFly == null) caveBatFly = loadEnemySheet("/Enemies/CaveBat/fly.png", 16);
        return caveBatFly;
    }
    public BufferedImage[] loadCaveBatAttack1() {
        if (caveBatAttack1 == null) caveBatAttack1 = loadEnemySheet("/Enemies/CaveBat/attack1.png", 17);
        return caveBatAttack1;
    }
    public BufferedImage[] loadCaveBatAttack2() {
        if (caveBatAttack2 == null) caveBatAttack2 = loadEnemySheet("/Enemies/CaveBat/attack2.png", 21);
        return caveBatAttack2;
    }
    public BufferedImage[] loadCaveBatHurt() {
        if (caveBatHurt == null) caveBatHurt = loadEnemySheet("/Enemies/CaveBat/hurt.png", 7);
        return caveBatHurt;
    }
    public BufferedImage[] loadCaveBatDie() {
        if (caveBatDie == null) caveBatDie = loadEnemySheet("/Enemies/CaveBat/die.png", 15);
        return caveBatDie;
    }
    public BufferedImage[] loadCaveBatSleep() {
        if (caveBatSleep == null) caveBatSleep = loadEnemySheet("/Enemies/CaveBat/sleep.png", 8);
        return caveBatSleep;
    }
    public BufferedImage[] loadCaveBatWakeUp() {
        if (caveBatWakeUp == null) caveBatWakeUp = loadEnemySheet("/Enemies/CaveBat/wake_up.png", 19);
        return caveBatWakeUp;
    }

    public BufferedImage[] loadBloodEyeFlight() {
        if (bloodEyeFlight == null) bloodEyeFlight = loadEnemySheet("/Enemies/BloodEye/flight.png", 16);
        return bloodEyeFlight;
    }
    public BufferedImage[] loadBloodEyeAttack() {
        if (bloodEyeAttack == null) bloodEyeAttack = loadEnemySheet("/Enemies/BloodEye/attack.png", 15);
        return bloodEyeAttack;
    }
    public BufferedImage[] loadBloodEyeTakeHit() {
        if (bloodEyeTakeHit == null) bloodEyeTakeHit = loadEnemySheet("/Enemies/BloodEye/take_hit.png", 7);
        return bloodEyeTakeHit;
    }
    public BufferedImage[] loadBloodEyeDeath() {
        if (bloodEyeDeath == null) bloodEyeDeath = loadEnemySheet("/Enemies/BloodEye/death.png", 7);
        return bloodEyeDeath;
    }

    public BufferedImage[] loadIceGhostIdleFly() {
        if (iceGhostIdleFly == null) iceGhostIdleFly = loadEnemySheet("/Enemies/IceGhost/idle_fly.png", 16);
        return iceGhostIdleFly;
    }
    public BufferedImage[] loadIceGhostFly() {
        if (iceGhostFly == null) iceGhostFly = loadEnemySheet("/Enemies/IceGhost/fly.png", 16);
        return iceGhostFly;
    }
    public BufferedImage[] loadIceGhostSpawn() {
        if (iceGhostSpawn == null) iceGhostSpawn = loadEnemySheet("/Enemies/IceGhost/spawn.png", 21);
        return iceGhostSpawn;
    }
    public BufferedImage[] loadIceGhostAttack1() {
        if (iceGhostAttack1 == null) iceGhostAttack1 = loadEnemySheet("/Enemies/IceGhost/attack1.png", 19);
        return iceGhostAttack1;
    }
    public BufferedImage[] loadIceGhostAttack2() {
        if (iceGhostAttack2 == null) iceGhostAttack2 = loadEnemySheet("/Enemies/IceGhost/attack2.png", 27);
        return iceGhostAttack2;
    }
    public BufferedImage[] loadIceGhostHurt() {
        if (iceGhostHurt == null) iceGhostHurt = loadEnemySheet("/Enemies/IceGhost/hurt.png", 7);
        return iceGhostHurt;
    }
    public BufferedImage[] loadIceGhostDie() {
        if (iceGhostDie == null) iceGhostDie = loadEnemySheet("/Enemies/IceGhost/die.png", 23);
        return iceGhostDie;
    }

    public BufferedImage[] loadForestGoblinIdle() {
        if (forestGoblinIdle == null) forestGoblinIdle = loadEnemySheet("/Enemies/ForestGoblin/idle.png", 8);
        return forestGoblinIdle;
    }
    public BufferedImage[] loadForestGoblinRun() {
        if (forestGoblinRun == null) forestGoblinRun = loadEnemySheet("/Enemies/ForestGoblin/run.png", 16);
        return forestGoblinRun;
    }
    public BufferedImage[] loadForestGoblinAttack() {
        if (forestGoblinAttack == null) forestGoblinAttack = loadEnemySheet("/Enemies/ForestGoblin/attack.png", 15);
        return forestGoblinAttack;
    }
    public BufferedImage[] loadForestGoblinTakeHit() {
        if (forestGoblinTakeHit == null) forestGoblinTakeHit = loadEnemySheet("/Enemies/ForestGoblin/take_hit.png", 7);
        return forestGoblinTakeHit;
    }
    public BufferedImage[] loadForestGoblinDeath() {
        if (forestGoblinDeath == null) forestGoblinDeath = loadEnemySheet("/Enemies/ForestGoblin/death.png", 7);
        return forestGoblinDeath;
    }

    public BufferedImage[] loadToxicMushroomIdle() {
        if (toxicMushroomIdle == null) toxicMushroomIdle = loadEnemySheet("/Enemies/ToxicMushroom/idle.png", 8);
        return toxicMushroomIdle;
    }
    public BufferedImage[] loadToxicMushroomRun() {
        if (toxicMushroomRun == null) toxicMushroomRun = loadEnemySheet("/Enemies/ToxicMushroom/run.png", 16);
        return toxicMushroomRun;
    }
    public BufferedImage[] loadToxicMushroomAttack() {
        if (toxicMushroomAttack == null) toxicMushroomAttack = loadEnemySheet("/Enemies/ToxicMushroom/attack.png", 15);
        return toxicMushroomAttack;
    }
    public BufferedImage[] loadToxicMushroomTakeHit() {
        if (toxicMushroomTakeHit == null) toxicMushroomTakeHit = loadEnemySheet("/Enemies/ToxicMushroom/take_hit.png", 7);
        return toxicMushroomTakeHit;
    }
    public BufferedImage[] loadToxicMushroomDeath() {
        if (toxicMushroomDeath == null) toxicMushroomDeath = loadEnemySheet("/Enemies/ToxicMushroom/death.png", 7);
        return toxicMushroomDeath;
    }

    public BufferedImage[] loadSkeletonShieldIdle() {
        if (skeletonShieldIdle == null) skeletonShieldIdle = loadEnemySheet("/Enemies/SkeletonShield/idle.png", 8);
        return skeletonShieldIdle;
    }
    public BufferedImage[] loadSkeletonShieldWalk() {
        if (skeletonShieldWalk == null) skeletonShieldWalk = loadEnemySheet("/Enemies/SkeletonShield/walk.png", 8);
        return skeletonShieldWalk;
    }
    public BufferedImage[] loadSkeletonShieldAttack() {
        if (skeletonShieldAttack == null) skeletonShieldAttack = loadEnemySheet("/Enemies/SkeletonShield/attack.png", 15);
        return skeletonShieldAttack;
    }
    public BufferedImage[] loadSkeletonShieldShield() {
        if (skeletonShieldShield == null) skeletonShieldShield = loadEnemySheet("/Enemies/SkeletonShield/shield.png", 8);
        return skeletonShieldShield;
    }
    public BufferedImage[] loadSkeletonShieldTakeHit() {
        if (skeletonShieldTakeHit == null) skeletonShieldTakeHit = loadEnemySheet("/Enemies/SkeletonShield/take_hit.png", 7);
        return skeletonShieldTakeHit;
    }
    public BufferedImage[] loadSkeletonShieldDeath() {
        if (skeletonShieldDeath == null) skeletonShieldDeath = loadEnemySheet("/Enemies/SkeletonShield/death.png", 7);
        return skeletonShieldDeath;
    }

    public BufferedImage[] loadUndeadWarriorIdle() {
        if (undeadWarriorIdle == null) undeadWarriorIdle = loadEnemySheet("/Enemies/UndeadWarrior/idle.png", 20);
        return undeadWarriorIdle;
    }
    public BufferedImage[] loadUndeadWarriorIdleAlt() {
        if (undeadWarriorIdleAlt == null) undeadWarriorIdleAlt = loadEnemySheet("/Enemies/UndeadWarrior/idle_alt.png", 68);
        return undeadWarriorIdleAlt;
    }
    public BufferedImage[] loadUndeadWarriorWalk() {
        if (undeadWarriorWalk == null) undeadWarriorWalk = loadEnemySheet("/Enemies/UndeadWarrior/walk.png", 16);
        return undeadWarriorWalk;
    }
    public BufferedImage[] loadUndeadWarriorAttack() {
        if (undeadWarriorAttack == null) undeadWarriorAttack = loadEnemySheet("/Enemies/UndeadWarrior/attack.png", 49);
        return undeadWarriorAttack;
    }
    public BufferedImage[] loadUndeadWarriorDeath() {
        if (undeadWarriorDeath == null) undeadWarriorDeath = loadEnemySheet("/Enemies/UndeadWarrior/death.png", 27);
        return undeadWarriorDeath;
    }

    public BufferedImage[] loadShadowCultistIdle() {
        if (shadowCultistIdle == null) shadowCultistIdle = loadEnemySheet("/Enemies/ShadowCultist/idle.png", 16);
        return shadowCultistIdle;
    }
    public BufferedImage[] loadShadowCultistWalk() {
        if (shadowCultistWalk == null) shadowCultistWalk = loadEnemySheet("/Enemies/ShadowCultist/walk.png", 20);
        return shadowCultistWalk;
    }
    public BufferedImage[] loadShadowCultistSpawn() {
        if (shadowCultistSpawn == null) shadowCultistSpawn = loadEnemySheet("/Enemies/ShadowCultist/spawn.png", 7);
        return shadowCultistSpawn;
    }
    public BufferedImage[] loadShadowCultistEscape() {
        if (shadowCultistEscape == null) shadowCultistEscape = loadEnemySheet("/Enemies/ShadowCultist/escape.png", 15);
        return shadowCultistEscape;
    }
    public BufferedImage[] loadShadowCultistAttack1() {
        if (shadowCultistAttack1 == null) shadowCultistAttack1 = loadEnemySheet("/Enemies/ShadowCultist/attack1.png", 25);
        return shadowCultistAttack1;
    }
    public BufferedImage[] loadShadowCultistAttack2() {
        if (shadowCultistAttack2 == null) shadowCultistAttack2 = loadEnemySheet("/Enemies/ShadowCultist/attack2.png", 35);
        return shadowCultistAttack2;
    }
    public BufferedImage[] loadShadowCultistHurt() {
        if (shadowCultistHurt == null) shadowCultistHurt = loadEnemySheet("/Enemies/ShadowCultist/hurt.png", 7);
        return shadowCultistHurt;
    }
    public BufferedImage[] loadShadowCultistDie() {
        if (shadowCultistDie == null) shadowCultistDie = loadEnemySheet("/Enemies/ShadowCultist/die.png", 21);
        return shadowCultistDie;
    }

    public BufferedImage[] loadBringerOfDeathIdle() {
        if (bringerOfDeathIdle == null) bringerOfDeathIdle = loadEnemySheet("/Enemies/BringerOfDeath/idle.png", 16);
        return bringerOfDeathIdle;
    }
    public BufferedImage[] loadBringerOfDeathWalk() {
        if (bringerOfDeathWalk == null) bringerOfDeathWalk = loadEnemySheet("/Enemies/BringerOfDeath/walk.png", 16);
        return bringerOfDeathWalk;
    }
    public BufferedImage[] loadBringerOfDeathAttack() {
        if (bringerOfDeathAttack == null) bringerOfDeathAttack = loadEnemySheet("/Enemies/BringerOfDeath/attack.png", 19);
        return bringerOfDeathAttack;
    }
    public BufferedImage[] loadBringerOfDeathCast() {
        if (bringerOfDeathCast == null) bringerOfDeathCast = loadEnemySheet("/Enemies/BringerOfDeath/cast.png", 17);
        return bringerOfDeathCast;
    }
    public BufferedImage[] loadBringerOfDeathSpell() {
        if (bringerOfDeathSpell == null) bringerOfDeathSpell = loadEnemySheet("/Enemies/BringerOfDeath/spell.png", 31);
        return bringerOfDeathSpell;
    }
    public BufferedImage[] loadBringerOfDeathHurt() {
        if (bringerOfDeathHurt == null) bringerOfDeathHurt = loadEnemySheet("/Enemies/BringerOfDeath/hurt.png", 5);
        return bringerOfDeathHurt;
    }
    public BufferedImage[] loadBringerOfDeathDeath() {
        if (bringerOfDeathDeath == null) bringerOfDeathDeath = loadEnemySheet("/Enemies/BringerOfDeath/death.png", 19);
        return bringerOfDeathDeath;
    }

    public BufferedImage[] loadRiftPortal() {
        if (riftPortal != null) return riftPortal;

        String path = "/VFX/rift_portal.png";
        int cols = 10;
        int rows = 9;
        int totalFrames = cols * rows;
        BufferedImage[] frames = new BufferedImage[totalFrames];

        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }

            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / cols;
            int fh = sheet.getHeight() / rows;
            int index = 0;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    if (index >= totalFrames) {
                        break;
                    }
                    frames[index++] = sheet.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        riftPortal = frames;
        return frames;
    }


    private BufferedImage[] loadHorizontalStrip(String path, int totalFrames) {
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / totalFrames;
            int fh = sheet.getHeight();
            for (int col = 0; col < totalFrames; col++) {
                frames[col] = sheet.getSubimage(col * fw, 0, fw, fh);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadObeliskIdle() {
        if (obeliskIdle == null) obeliskIdle = loadHorizontalStrip("/NPC/obelisk_idle_400x800_26f.png", 26);
        return obeliskIdle;
    }

    public BufferedImage[] loadObeliskCollapse() {
        if (obeliskCollapse == null) obeliskCollapse = loadHorizontalStrip("/NPC/obelisk_shatter_400x800_35f.png", 35);
        return obeliskCollapse;
    }

    public BufferedImage[] loadDoorBlacksmith() {
        if (doorBlacksmith == null) doorBlacksmith = loadHorizontalStrip("/NPC/door_blacksmith_10f.png", 10);
        return doorBlacksmith;
    }

    private static BufferedImage[] slaveMerchantFrames;
    public BufferedImage[] loadSlaveMerchant() {
        if (slaveMerchantFrames != null) return slaveMerchantFrames;
        slaveMerchantFrames = loadSpriteStrip(new String[] { "/NPC/slave_merchant_8f.png" }, 0, 0, 8);
        return slaveMerchantFrames;
    }

    public BufferedImage[] loadFoxTraveler() {
        if (foxTraveler == null) foxTraveler = loadHorizontalStrip("/NPC/fox_traveler_20f.png", 20);
        return foxTraveler;
    }

    public BufferedImage[] loadPotionSeller() {
        if (potionSeller == null) potionSeller = loadHorizontalStrip("/NPC/potion_seller_26f.png", 26);
        return potionSeller;
    }

    public BufferedImage[] loadJewelerDoor() {
        if (jewelerDoor == null) jewelerDoor = loadHorizontalStrip("/NPC/jeweler_door_10f.png", 10);
        return jewelerDoor;
    }

    public BufferedImage[] loadPotionDoor() {
        if (potionDoor == null) potionDoor = loadHorizontalStrip("/NPC/potion_door_10f.png", 10);
        return potionDoor;
    }



    public BufferedImage[] loadPortalAppear() {
        if (portalAppear == null) portalAppear = loadHorizontalStrip("/VFX/portal_open_eclipse.png", 69);
        return portalAppear;
    }

    public BufferedImage[] loadPortalLoop() {
        if (portalLoop == null) portalLoop = loadHorizontalStrip("/VFX/portal_idle_eclipse.png", 110);
        return portalLoop;
    }

    public BufferedImage[] loadPortalCollapse() {
        if (portalCollapse == null) portalCollapse = loadHorizontalStrip("/VFX/portal_close_eclipse.png", 107);
        return portalCollapse;
    }

    public BufferedImage[] loadPlayerTeleportIn() {
        if (playerTeleportIn == null) {
            playerTeleportIn = loadHorizontalStrip("/VFX/player_cube_teleport_54f.png", 54);
        }
        return playerTeleportIn;
    }

    public BufferedImage[] loadPlayerTeleportOut() {
        if (playerTeleportOut == null) {
            BufferedImage[] inFrames = loadPlayerTeleportIn();
            playerTeleportOut = new BufferedImage[inFrames.length];
            for (int i = 0; i < inFrames.length; i++) {
                playerTeleportOut[i] = inFrames[inFrames.length - 1 - i];
            }
        }
        return playerTeleportOut;
    }

    public BufferedImage[] loadLevelUpVfx() {
        if (levelUpVfx != null) return levelUpVfx;

        String path = "/VFX/level_up_vfx_11x13_136f.png";
        int cols = 11;
        int rows = 13;
        int totalFrames = 136;
        BufferedImage[] frames = new BufferedImage[totalFrames];

        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / cols;
            int fh = sheet.getHeight() / rows;
            int index = 0;
            for (int row = 0; row < rows && index < totalFrames; row++) {
                for (int col = 0; col < cols && index < totalFrames; col++) {
                    frames[index++] = sheet.getSubimage(col * fw, row * fh, fw, fh);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        levelUpVfx = frames;
        return frames;
    }


    private BufferedImage[] loadGridSpriteSheet(String path, int cols, int rows, int totalFrames) {
        BufferedImage[] frames = new BufferedImage[totalFrames];
        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("Không tìm thấy file: " + path);
                return frames;
            }
            BufferedImage sheet = ImageIO.read(is);
            int fw = sheet.getWidth() / cols;
            int fh = sheet.getHeight() / rows;
            int index = 0;
            for (int row = 0; row < rows && index < totalFrames; row++) {
                for (int col = 0; col < cols && index < totalFrames; col++) {
                    BufferedImage sub = sheet.getSubimage(col * fw, row * fh, fw, fh);
                    BufferedImage copy = new BufferedImage(fw, fh, BufferedImage.TYPE_INT_ARGB);
                    java.awt.Graphics2D g2 = copy.createGraphics();
                    g2.drawImage(sub, 0, 0, null);
                    g2.dispose();
                    frames[index++] = copy;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return frames;
    }

    private BufferedImage[] loadGridChunks(String[] paths, int[] cols, int[] rows, int[] counts) {
        int total = 0;
        for (int c : counts) total += c;
        BufferedImage[] all = new BufferedImage[total];
        int pos = 0;
        for (int i = 0; i < paths.length; i++) {
            BufferedImage[] part = loadGridSpriteSheet(paths[i], cols[i], rows[i], counts[i]);
            System.arraycopy(part, 0, all, pos, counts[i]);
            pos += counts[i];
        }
        return all;
    }

    public BufferedImage[] loadEtherealWhipCast() {
        if (etherealWhipCast != null) return etherealWhipCast;
        etherealWhipCast = loadGridSpriteSheet("/VFX/Vasavi/vasavi_cast_192x272_16f.png", 4, 4, 16);
        return etherealWhipCast;
    }

    public BufferedImage[] loadEtherealWhipLaunch() {
        if (etherealWhipLaunch != null) return etherealWhipLaunch;
        etherealWhipLaunch = loadGridSpriteSheet("/VFX/Vasavi/vasavi_launch_192x272_8f.png", 4, 2, 8);
        return etherealWhipLaunch;
    }

    public BufferedImage[] loadEtherealWhipDecay() {
        if (etherealWhipDecay != null) return etherealWhipDecay;
        etherealWhipDecay = loadGridSpriteSheet("/VFX/Vasavi/vasavi_decay_192x272_64f.png", 8, 8, 64);
        return etherealWhipDecay;
    }

    public BufferedImage[] loadEnumaElishCast() {
        if (enumaElishCast != null) return enumaElishCast;
        enumaElishCast = loadGridSpriteSheet("/VFX/EnumaElish/ea_cast_440x180_257f.png", 16, 17, 257);
        return enumaElishCast;
    }

    public BufferedImage[] loadEnumaElishBeam() {
        if (enumaElishBeam != null) return enumaElishBeam;
        enumaElishBeam = loadGridSpriteSheet("/VFX/EnumaElish/ea_anime_beam_880x540_68f.png", 8, 9, 68);
        return enumaElishBeam;
    }

    public BufferedImage[] loadEnumaElishDecay() {
        if (enumaElishDecay != null) return enumaElishDecay;
        enumaElishDecay = loadGridSpriteSheet("/VFX/EnumaElish/ea_decay_440x180_40f.png", 8, 5, 40);
        return enumaElishDecay;
    }

    public BufferedImage[] loadEnumaElishGunOverride() {
        if (enumaElishGunOverride != null) return enumaElishGunOverride;
        enumaElishGunOverride = loadGridSpriteSheet("/VFX/EnumaElish/ea_gun_override_440x180_12f.png", 4, 3, 12);
        return enumaElishGunOverride;
    }

    public BufferedImage[] loadPlayerPotionHeal() {
        if (playerPotionHeal != null) return playerPotionHeal;
        playerPotionHeal = loadGridSpriteSheet("/player/player_healing_35f.png", 7, 5, 35);
        return playerPotionHeal;
    }

    private static void safeLoad(Runnable task) {
        try {
            task.run();
        } catch (Throwable ignored) {
        }
    }

    public static void preloadAll() {
        GetImageClass loader = new GetImageClass();
        safeLoad(() -> loader.loadPlayerIdle());
        safeLoad(() -> loader.loadPlayerIdleToWalk());
        safeLoad(() -> loader.loadPlayerWalk());
        safeLoad(() -> loader.loadPlayerJump());
        safeLoad(() -> loader.loadPlayerFall());
        safeLoad(() -> loader.loadPlayerDoubleJump());
        safeLoad(() -> loader.loadPlayerAtk());
        safeLoad(() -> loader.loadPlayerRollLanding());
        safeLoad(() -> loader.loadRunStart());
        safeLoad(() -> loader.loadRunStop());
        safeLoad(() -> loader.loadRunTurn());
        safeLoad(() -> loader.loadRun());
        safeLoad(() -> loader.loadAerialDashSmoke());
        safeLoad(() -> loader.loadAerialDash());
        safeLoad(() -> loader.loadAerialDashFx());
        safeLoad(() -> loader.loadPlayerBackDodge());
        safeLoad(() -> loader.loadPlayerSlide());
        safeLoad(() -> loader.loadPlayerAtkNo1());
        safeLoad(() -> loader.loadPlayerAtk2());
        safeLoad(() -> loader.loadPlayerAtk3());
        safeLoad(() -> loader.loadPlayerAirAtk1());
        safeLoad(() -> loader.loadPlayerAirAtk2());
        safeLoad(() -> loader.loadPlayerDodgeAtk1());
        safeLoad(() -> loader.loadPlayerDodgeAtk2());
        safeLoad(() -> loader.loadDodgeAtk1Smoke());
        safeLoad(() -> loader.loadPlayerAtk2x1());
        safeLoad(() -> loader.loadPlayerAtk2x2());
        safeLoad(() -> loader.loadJumpSmokeFx());
        safeLoad(() -> loader.loadHitVFXShine());
        safeLoad(() -> loader.loadRatIdle());
        safeLoad(() -> loader.loadRatRun());
        safeLoad(() -> loader.loadRatAttackBite());
        safeLoad(() -> loader.loadRatHurt());
        safeLoad(() -> loader.loadRatDeath());
        safeLoad(() -> loader.loadSlimeIdle());
        safeLoad(() -> loader.loadSlimeRun());
        safeLoad(() -> loader.loadSlimeAttack());
        safeLoad(() -> loader.loadSlimeHurt());
        safeLoad(() -> loader.loadSlimeDeath());
        safeLoad(() -> loader.loadBushIdle());
        safeLoad(() -> loader.loadBushRun());
        safeLoad(() -> loader.loadBushAttack());
        safeLoad(() -> loader.loadBushHurt());
        safeLoad(() -> loader.loadBushDeath());
        safeLoad(() -> loader.loadMushroomIdle());
        safeLoad(() -> loader.loadMushroomRun());
        safeLoad(() -> loader.loadMushroomAttack());
        safeLoad(() -> loader.loadMushroomHurt());
        safeLoad(() -> loader.loadMushroomDeath());
        safeLoad(() -> loader.loadMushroomStun());
        safeLoad(() -> loader.loadGolemIdle());
        safeLoad(() -> loader.loadGolemWalk());
        safeLoad(() -> loader.loadGolemAttack());
        safeLoad(() -> loader.loadGolemHurt());
        safeLoad(() -> loader.loadGolemDeath());
        safeLoad(() -> loader.loadBossIdle());
        safeLoad(() -> loader.loadBossWalk());
        safeLoad(() -> loader.loadBossAttack());
        safeLoad(() -> loader.loadBossSpellCast());
        safeLoad(() -> loader.loadBossHurt());
        safeLoad(() -> loader.loadBossDeath());
        safeLoad(() -> loader.loadBossBullet());
        safeLoad(() -> loader.loadBossBulletDecay());
        safeLoad(() -> loader.loadBossBlock());
        safeLoad(() -> loader.loadBossCounter());
        safeLoad(() -> loader.loadShadowDemonIdle());
        safeLoad(() -> loader.loadShadowDemonRun());
        safeLoad(() -> loader.loadShadowDemonCombo());
        safeLoad(() -> loader.loadShadowDemonHit());
        safeLoad(() -> loader.loadShadowDemonDeath());
        safeLoad(() -> loader.loadSpearKnightIdle());
        safeLoad(() -> loader.loadSpearKnightRun());
        safeLoad(() -> loader.loadSpearKnightAtk1());
        safeLoad(() -> loader.loadSpearKnightAtk2());
        safeLoad(() -> loader.loadSpearKnightSpellCast());
        safeLoad(() -> loader.loadSpearKnightHit());
        safeLoad(() -> loader.loadSpearKnightDeath());
        safeLoad(() -> loader.loadDjuac2P1Idle());
        safeLoad(() -> loader.loadDjuac2P1Walk());
        safeLoad(() -> loader.loadDjuac2P1Atk());
        safeLoad(() -> loader.loadDjuac2P1ShieldPulse());
        safeLoad(() -> loader.loadDjuac2P1ToP2Break());
        safeLoad(() -> loader.loadDjuac2P2Idle());
        safeLoad(() -> loader.loadDjuac2P2Walk());
        safeLoad(() -> loader.loadDjuac2P2Atk());
        safeLoad(() -> loader.loadDjuac2P2Hurt());
        safeLoad(() -> loader.loadDjuac2P2Death());
        safeLoad(() -> loader.loadWolfIdle());
        safeLoad(() -> loader.loadWolfRun());
        safeLoad(() -> loader.loadWolfAtkSingle());
        safeLoad(() -> loader.loadWolfAtkDouble());
        safeLoad(() -> loader.loadWolfAtkBite());
        safeLoad(() -> loader.loadWolfHurt());
        safeLoad(() -> loader.loadWolfDeath());
        safeLoad(() -> loader.loadSmoke2Platformer());
        safeLoad(() -> loader.loadHitFx01());
        safeLoad(() -> loader.loadHitFx02());
        safeLoad(() -> loader.loadPlayerNormalHit());
        safeLoad(() -> loader.loadNecroBlaster());
        safeLoad(() -> loader.loadNecroSwing());
        safeLoad(() -> loader.loadNecroHit());
        safeLoad(() -> loader.loadFlameFx());
        safeLoad(() -> loader.loadCampfireFx());
        safeLoad(() -> loader.loadPlayerDead());
        safeLoad(() -> loader.loadLightBlasterProjectile());
        safeLoad(() -> loader.loadLightBlasterHit());
        safeLoad(() -> loader.loadDarkBlisterProjectile());
        safeLoad(() -> loader.loadEtherealWhipCast());
        safeLoad(() -> loader.loadEtherealWhipLaunch());
        safeLoad(() -> loader.loadEtherealWhipDecay());
        safeLoad(() -> loader.loadEnumaElishCast());
        safeLoad(() -> loader.loadEnumaElishBeam());
        safeLoad(() -> loader.loadEnumaElishDecay());
        safeLoad(() -> loader.loadEnumaElishGunOverride());
        safeLoad(() -> loader.loadDarkVFX2());
        safeLoad(() -> loader.loadPlayerHealing());
        safeLoad(() -> loader.loadPlayerPotionHeal());
        safeLoad(() -> loader.loadBloodFrenzy());
        safeLoad(() -> loader.loadShieldTrigger());
        safeLoad(() -> loader.loadDarkSpell02());
        safeLoad(() -> loader.loadBlacksmith());
        safeLoad(() -> loader.loadChronoClock());
        safeLoad(() -> loader.loadChronusCycle());
        safeLoad(() -> loader.loadJeweler());
        safeLoad(() -> loader.loadRainSplash());
        safeLoad(() -> loader.loadStatusStun());
        safeLoad(() -> loader.loadStatusNature());
        safeLoad(() -> loader.loadStatusPoison());
        safeLoad(() -> loader.loadFireFistLoop());
        safeLoad(() -> loader.loadFireFistDecay());
        safeLoad(() -> loader.loadVineWhip());
        safeLoad(() -> loader.loadTutorialNpc());
        safeLoad(() -> loader.loadStatusBurn());
        safeLoad(() -> loader.loadStatusFrozen());
        safeLoad(() -> loader.loadStatusHeal());
        safeLoad(() -> loader.loadStatusBuff());
        safeLoad(() -> loader.loadStatusCurse());
        safeLoad(() -> loader.loadStatusJudgment());
        safeLoad(() -> loader.loadHitVFX1());
        safeLoad(() -> loader.loadHitVFX2());
        safeLoad(() -> loader.loadHitVFX3());
        safeLoad(() -> loader.loadDarkBiteVfx());
        safeLoad(() -> loader.loadStatusFrozenShatter());
        safeLoad(() -> loader.loadImpIdle());
        safeLoad(() -> loader.loadImpWalk());
        safeLoad(() -> loader.loadImpAttack());
        safeLoad(() -> loader.loadImpHurt());
        safeLoad(() -> loader.loadImpDeath());
        safeLoad(() -> loader.loadTheEyeIdle());
        safeLoad(() -> loader.loadTheEyeAttack());
        safeLoad(() -> loader.loadTheEyeDeath());
        safeLoad(() -> loader.loadPoisonSkullIdle());
        safeLoad(() -> loader.loadPoisonSkullWalk());
        safeLoad(() -> loader.loadPoisonSkullAttack());
        safeLoad(() -> loader.loadPoisonSkullHurt());
        safeLoad(() -> loader.loadPoisonSkullDeath());
        safeLoad(() -> loader.loadWraithIdle());
        safeLoad(() -> loader.loadWraithWalk());
        safeLoad(() -> loader.loadWraithAtk1());
        safeLoad(() -> loader.loadWraithAtk2());
        safeLoad(() -> loader.loadWraithAtk3());
        safeLoad(() -> loader.loadWraithDeath());
        safeLoad(() -> loader.loadRiftPortal());
        safeLoad(() -> loader.loadObeliskIdle());
        safeLoad(() -> loader.loadObeliskCollapse());
        safeLoad(() -> loader.loadDoorBlacksmith());
        safeLoad(() -> loader.loadJewelerDoor());
        safeLoad(() -> loader.loadFoxTraveler());
        safeLoad(() -> loader.loadPotionSeller());
        safeLoad(() -> loader.loadPortalAppear());
        safeLoad(() -> loader.loadPortalLoop());
        safeLoad(() -> loader.loadPortalCollapse());
        safeLoad(() -> loader.loadPlayerTeleportIn());
        safeLoad(() -> loader.loadPlayerTeleportOut());
        safeLoad(() -> loader.loadLevelUpVfx());
    }
}