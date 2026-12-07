package Map;

import entities.*;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import NPC.Obelisk;
import entities.Broco;
import entities.Bush;
import entities.Golem;
import entities.Imp;
import entities.Mushroom;
import entities.PoisonSkull;
import entities.SilverWolf;
import entities.Slime;
import entities.TheEye;
import main.gamepanel;

public class SunsetValleyMap extends Map {

    private static final String TMX_PATH = "/Map/SunsetValley/TrainingGround.tmx";
    private static final String GROUND_TILESET_PATH = "/Map/SunsetValley/TX Tileset Ground_DarkForest.png";
    private static final String FORE_TILESET_PATH = "/Map/SunsetValley/fore_DarkForest.png";
    private static final String PROPS_TILESET_PATH = "/Map/SunsetValley/TX Village Props.png";
    private static final String PROPS2_TILESET_PATH = "/Map/SunsetValley/TX Village Props_2.png";
    private static final String PROPS3_TILESET_PATH = "/Map/SunsetValley/TX Village Props_3.png";
    private static final String[] BG_PATHS = {
        "/Map/SunsetValley/sky.png",
        "/Map/SunsetValley/far-clouds.png",
        "/Map/SunsetValley/near-clouds.png",
        "/Map/SunsetValley/far-mountains.png",
        "/Map/SunsetValley/mountains.png",
        "/Map/SunsetValley/trees.png"
    };

    public SunsetValleyMap(PlayState playstate, gamepanel gp) {
        super(playstate, gp);
        this.bgmPath = "/Music/sunset_valley.mp3"; // [MỚI] Nhạc nền cố định của SunsetValleyMap
        this.name = "Sunset Valley";
        this.mapWidth = 200;
        this.mapHeight = 250;
        this.spawnX = 1536;
        this.spawnY = 13600;

        this.useDarkness = false;
        initLights();

        this.tmxPath = TMX_PATH;
        this.groundTilesetPath = GROUND_TILESET_PATH;
        this.foreTilesetPath = FORE_TILESET_PATH;
        this.propsTilesetPath = PROPS_TILESET_PATH;
        this.props2TilesetPath = PROPS2_TILESET_PATH;
        this.props3TilesetPath = PROPS3_TILESET_PATH;

        this.background = new BufferedImage[6];
        this.parallaxFactors = new double[] { 0.01, 0.04, 0.08, 0.14, 0.22, 0.32 };
        this.parallaxAlphas  = new float[]  { 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f };

        this.beamOriginX = 1400;
        this.beamOriginY = 12360;
        bakeLightBeamCache();

        this.firefly = true;
        this.fireflytick = 16;
        this.voidSpores = false;
        this.rain = false;
        this.embers = false;
        this.fallingLeaves = true;
        this.leafTick = 14;

        this.dropQualityBonus = 1.30;
        this.dropItemPool = new int[] { 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 90, 91, 92, 93, 94, 95, 96, 42, 43, 48, 49, 53, 54, 55, 56, 60, 61, 65, 66, 70, 71, 75, 76, 202, 203, 207, 212, 216, 221, 227 , 232 };
        loadBackGround();
    }

    @Override
    public void onEnterMap() {
        // Obelisk quay về TrainingGround tại điểm spawn (col 19, ground row 214 -> y=13696)
        Obelisk backAtSpawn = new Obelisk(0, 0, 1216, 13632 - 127, playstate.player, gp, () -> new SunsetValleySpawnMap(playstate, gp));
        playstate.vfxlist.add(backAtSpawn);

        // Obelisk quay về TrainingGround tại đỉnh phía đông (col 183, ground row 207 -> y=13248)
        Obelisk backAtEnd = new Obelisk(0, 0, 11712, 13248 - 127, playstate.player, gp, () -> new SunsetValleyStage2Map(playstate, gp));
        playstate.vfxlist.add(backAtEnd);

        super.onEnterMap();
    }

    @Override
    public void loadBackGround() {
        for (int i = 0; i < BG_PATHS.length; i++) {
            try (var is = getClass().getResourceAsStream(BG_PATHS[i])) {
                if (is != null) {
                    background[i] = ImageIO.read(is);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void spawnMob() {
        // Quai thuong (scale 0.85x), cang ve cuoi map cang day dac — KHONG spawn Boss
        spawnNormal(new GoblinDagger(gp, 2900, 13800, 54, 92, 6), 0.85);
        spawnNormal(new ShadowCultist(gp, 3600, 13800, 56, 104, 6), 0.85);
        spawnNormal(new GoblinDagger(gp, 4350, 13800, 54, 92, 7), 0.85);
        spawnNormal(new GoblinDagger(gp, 5150, 13800, 54, 92, 7), 0.85);
        spawnNormal(new Imp(gp, 6000, 13450, 56, 70, 7), 0.85);
        spawnNormal(new ShadowCultist(gp, 6750, 13568, 56, 104, 7), 0.85);
        spawnNormal(new GoblinDagger(gp, 7500, 13500, 54, 92, 8), 0.85);
        spawnNormal(new BloodEye(gp, 8100, 13180, 64, 58, 8), 0.85);
        // Mat do day dan ve cuoi thung lung
        spawnNormal(new GoblinDagger(gp, 8700, 13830, 54, 92, 8), 0.82);
        spawnNormal(new ShadowCultist(gp, 9100, 13824, 56, 104, 8), 0.82);
        spawnNormal(new GoblinDagger(gp, 9550, 13806, 54, 92, 8), 0.82);
        spawnNormal(new TheEye(gp, 9950, 13020, 72, 76, 8), 0.82);
        spawnNormal(new GoblinDagger(gp, 10350, 13818, 54, 92, 9), 0.82);
        spawnNormal(new Imp(gp, 10700, 12950, 56, 70, 9), 0.82);
        spawnNormal(new ShadowCultist(gp, 10886, 13824, 56, 104, 9), 0.82);
        // 1 Elite duy nhat canh cong Obelisk cuoi map
        playstate.enemyList.add(new SpearKnight(gp, 11576, 13088, 90, 156, 10));
    }
}
