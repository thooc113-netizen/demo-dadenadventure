package Map;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.BlackSmith;
import NPC.Jeweler;
import NPC.Npc;
import entities.Bat;
import entities.Dummy;
import entities.GetImageClass;
import entities.Mimic;
import entities.Particle;
import entities.Rat;
import entities.Slime;
import entities.VFXDraw;
import entities.Particle.ThermalType;
import entities.Particle.particletype;
import main.gamepanel;

public class TrainingGroundMap extends Map {
    GetImageClass img = new GetImageClass();
    public VFXDraw flame;
    int count = 0;

    public TrainingGroundMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.layer2mapcsv = "/Map/TrainingGround/Mid.csv";
        this.layer2maptileset = "/Map/TrainingGround/TX Tileset Ground.png";
        this.layer1mapcsv = "/Map/TrainingGround/Props.csv";
        this.layer0mapcsv = "/Map/TrainingGround/Props.csv";
        this.layer0maptileset = "/Map/TrainingGround/TX Village Props.png";
        this.background = new BufferedImage[6];
        flame = new VFXDraw(0, 0, 2010, 1180, img.loadFlameFx(), playstate.player, gp);
        flame.loop = true;
        playstate.vfxlist.add(flame);
        this.firefly = true;
        this.fireflytick = 20;
        this.dropItemPool = new int[] {
            1, 2, 3, 4, 5, 6,   // Common Starter Gear
            9,                  // Uncommon Gale-Rune Longsword
            41,                 // Common Active SkillBook
            53, 54,             // Iron Scrap, Enhancement Stone
            69, 74              // Common Jade & Amber Gems
        };
        BlackSmith blacksmith = new BlackSmith(0 , 0 ,2119 , 1100+59 , playstate.player, gp );
        Jeweler thokimhoan = new Jeweler(0 , 0 ,2419 , 1100+59 , playstate.player, gp );
        playstate.vfxlist.add(blacksmith);
        playstate.vfxlist.add(thokimhoan);
        loadBackGround();
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        punchLightHole(g, (2050 - gp.cameraX) / LIGHT_SCALE, (1180 - gp.cameraY) / LIGHT_SCALE, 100);
    }

    @Override
    public void drawColorTintAddition(Graphics2D g) {
        drawColorTint(g, (2050 - gp.cameraX) / LIGHT_SCALE, (1200 - gp.cameraY) / LIGHT_SCALE, 100, Color.ORANGE);
    }

    @Override
    public void loadBackGround() {
        try {
            background[0] = ImageIO.read(getClass().getResourceAsStream("/ParralaxBg/sky.png"));
            background[1] = ImageIO.read(getClass().getResourceAsStream("/ParralaxBg/far-clouds.png"));
            background[2] = ImageIO.read(getClass().getResourceAsStream("/ParralaxBg/near-clouds.png"));
            background[3] = ImageIO.read(getClass().getResourceAsStream("/ParralaxBg/far-mountains.png"));
            background[4] = ImageIO.read(getClass().getResourceAsStream("/ParralaxBg/mountains.png"));
            background[5] = ImageIO.read(getClass().getResourceAsStream("/ParralaxBg/trees.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void spawnMob() {
        playstate.enemyList.add(new Dummy(gp, 560, 1120, 100, 120));
        playstate.enemyList.add(new Rat(gp, 720, 1120, 110, 60, 1));
        playstate.enemyList.add(new Slime(gp, 880, 1120, 80, 40, 1));
        playstate.enemyList.add(new Mimic(gp, 1040, 1120, 60, 40, 1));
        playstate.enemyList.add(new Bat(gp, 700, 920, 80, 55, 1));


        playstate.enemyList.add(new Dummy(gp, 2000, 800, 200, 200));
        playstate.enemyList.add(new Dummy(gp, 2200, 800, 200, 200));
        playstate.enemyList.add(new Dummy(gp, 2500, 800, 200, 200));
    }

    @Override
    public void update() {
        super.update();
        count++;
        if (count == 10) {
            int ammount = (int) (Math.random() * 8);
            for (int i = 0; i < ammount; i++) {
                Particle p = new Particle(2050 + (int) (Math.random() * 60 - 30),
                        1210 + (int) (Math.random() * 28 - 14), (int) (Math.random() * 8 - 4),
                        -(int) (Math.random() * 3) - 3, 60 + (int)((Math.random()*30)), Color.ORANGE, gp);
                p.gravity = false;
                p.lit = true;
                p.type = particletype.SPARK;
                p.particlesize = 4;
                p.thermalType = ThermalType.FIRE_SPARK;
                p.lightradius = 3+(int)(Math.random()*3);
                playstate.particlelist.add(p);
            }
            count = 0;
        }
    }
}
