package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import main.gamepanel;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;

public class Dummy extends Entity {
    public boolean infiniteHp = false;

    public BufferedImage[] loadDummyIdle() {
        BufferedImage[] frames = new BufferedImage[1];
        try {
            frames[0] = ImageIO.read(getClass().getResourceAsStream("/Enemies/dummy/IDLE.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadDummyHit() {
        return Enemy.loadSheet("/Enemies/dummy/HIT.png", 7);
    }

    public BufferedImage[] loadDummyDead() {
        return Enemy.loadSheet("/Enemies/dummy/BREAKING.png", 9);
    }

    public Dummy(gamepanel gp, int x, int y, int width, int height) {
        this(gp, x, y, width, height, false);
    }

    public Dummy(gamepanel gp, int x, int y, int width, int height, boolean infiniteHp) {
        super(gp, x, y, width, height);
        this.infiniteHp = infiniteHp;
        BufferedImage[] idle = loadDummyIdle();
        idlestate = new IdleState(this, idle);
        fallstate = new FallState(this, idle);
        hitstate = new HitState(this, Enemy.safeFallback(loadDummyHit(), idle));
        deadstate = new DeadState(this, Enemy.safeFallback(loadDummyDead(), idle));

        this.scale = 3;
        this.width = 100;
        this.height = 120;
        this.stats.basemaxhp = infiniteHp ? 1000000 : 200;
        this.stats.hp = stats.basemaxhp;
        this.showcollisionbox = false;
        this.fleshnotsolid = false;
        changeState(idlestate);
    }

    @Override
    public void takeDamage(int dmg, Entity attacker, boolean spark, boolean needvfx) {
        super.takeDamage(dmg, attacker, spark, needvfx);
        if (infiniteHp && this.stats != null) {
            this.stats.hp = this.stats.basemaxhp;
            this.stats.energyshield = this.stats.maxenergyshield;
            this.active = true;
            if (this.currentstate == this.deadstate) {
                changeState(this.hitstate != null ? this.hitstate : this.idlestate);
            }
        }
    }

    @Override
    public void update() {
        super.update();
        if (infiniteHp && this.stats != null) {
            if (this.stats.hp < this.stats.basemaxhp) {
                this.stats.hp = this.stats.basemaxhp;
            }
            this.active = true;
            if (this.currentstate == this.deadstate) {
                changeState(this.idlestate);
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
    }
}
