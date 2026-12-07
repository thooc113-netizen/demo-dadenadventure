package Map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.PotionShopEntrance;
import entities.BringerOfDeath;
import entities.Dummy;
import main.gamepanel;

public class TrainingArenaMap extends Map {
    public TrainingArenaMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.bgmPath = "/Music/town.mp3";
        this.name = "Training Room";
        this.mapWidth = 38;
        this.mapHeight = 20;

        this.spawnX = 512;
        this.spawnY = 768;

        this.useDarkness = true;
        initLights();

        this.tmxPath = "/Map/TrainingArena/TrainingArena.tmx";
        this.groundTilesetPath = "/Map/PotionHome/TX Tileset Ground_Wood_Interior.png";
        this.foreTilesetPath   = "/Map/TrainingGround/fore_DarkForest.png";
        this.propsTilesetPath  = "/Map/TrainingGround/TX Village Props.png";
        this.props2TilesetPath = "/Map/TrainingGround/TX Village Props_2.png";
        this.props3TilesetPath = "/Map/TrainingGround/TX Village Props_3.png";
        this.props4TilesetPath = "/Map/TrainingGround/TX Village Props_4.png";
        this.props5TilesetPath = "/Map/TrainingGround/Cave_Background_Tileset.png";
        this.props6TilesetPath = "/Map/PotionHome/Interior_Props.png";

        this.background = new BufferedImage[4];
        this.parallaxFactors = new double[] { 0.05, 0.12, 0.25, 0.25 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 0.25f, 1.0f };

        this.firefly = false;
        this.fallingLeaves = false;
        this.voidSpores = false;
        this.rain = false;
        this.embers = false;

        loadBackGround();
    }

    @Override
    public void initLights() {
        super.initLights();
        if (baseDarkness == null) return;
        Graphics2D gBase = baseDarkness.createGraphics();
        gBase.setComposite(AlphaComposite.Src);
        LinearGradientPaint cozyRoom = new LinearGradientPaint(
        0, 0, 0, lightMapH,
        new float[] { 0.0f, 1.0f },
        new Color[] { new Color(10, 14, 18, 115), new Color(6, 9, 14, 138) });
        gBase.setPaint(cozyRoom);
        gBase.fillRect(0, 0, lightMapW, lightMapH);
        gBase.dispose();
    }

    @Override
    public void punchLightHoleAddition(Graphics2D g, BufferedImage Darkness) {
        punchLightHole(g, (928 - gp.cameraX) / LIGHT_SCALE, (384 - gp.cameraY) / LIGHT_SCALE, 96);
        punchLightHole(g, (1504 - gp.cameraX) / LIGHT_SCALE, (384 - gp.cameraY) / LIGHT_SCALE, 96);

        punchLightHole(g, (704 - gp.cameraX) / LIGHT_SCALE, (576 - gp.cameraY) / LIGHT_SCALE, 80);
        punchLightHole(g, (1728 - gp.cameraX) / LIGHT_SCALE, (576 - gp.cameraY) / LIGHT_SCALE, 80);

        punchLightHole(g, (416 - gp.cameraX) / LIGHT_SCALE, (544 - gp.cameraY) / LIGHT_SCALE, 72);
        punchLightHole(g, (2016 - gp.cameraX) / LIGHT_SCALE, (544 - gp.cameraY) / LIGHT_SCALE, 72);

        punchLightHole(g, (1180 - gp.cameraX) / LIGHT_SCALE, (740 - gp.cameraY) / LIGHT_SCALE, 130);
    }

    @Override
    public void drawAdditiveGlowAddition() {
        float pulse = 0.95f + 0.05f * (float) Math.sin(atmosphereTick * 2.4);
        Color warmGlow = new Color(255, 205, 125);
        Color windowGlow = new Color(150, 225, 195);

        addGlowWorld(928, 384, 240, warmGlow, 0.72f * pulse);
        addGlowWorld(1504, 384, 240, warmGlow, 0.72f * pulse);
        addGlowWorld(704, 576, 200, windowGlow, 0.55f);
        addGlowWorld(1728, 576, 200, windowGlow, 0.55f);
        addGlowWorld(416, 544, 175, new Color(255, 155, 55), 0.75f * pulse);
        addGlowWorld(2016, 544, 175, new Color(255, 155, 55), 0.75f * pulse);
    }

    @Override
    public void onEnterMap() {
        PotionShopEntrance exitDoor = new PotionShopEntrance(512, 768, playstate.player, gp, () -> {
            TrainingGroundMap back = new TrainingGroundMap(playstate, gp);
            playstate.changeMapWithTransition(back, 1536, 12480);
        });
        exitDoor.name = "Return to Training Ground";
        playstate.vfxlist.add(exitDoor);

        super.onEnterMap();
        spawnMob();
    }

    @Override
    public void spawnMob() {
        Dummy dummy = new Dummy(gp, 1050, 720, 100, 120, true);
        dummy.stats.rawBaseMaxHp = 10000000;
        dummy.stats.basemaxhp = 10000000;
        dummy.stats.hp = 10000000;
        playstate.enemyList.add(dummy);
        playstate.enemyList.add(new BringerOfDeath(gp, 1050, 720, 100, 120, 1));

    }
}
