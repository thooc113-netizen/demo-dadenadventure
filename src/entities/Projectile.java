package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import main.gamepanel;

public class Projectile {
    public double x, y;
    public double vx, vy;
    public int width, height;
    public boolean facingleft;
    public Entity owner;
    private final DamageCal.Attack attack;
    public gamepanel gp;
    public boolean lit = true;
    public int lightradius = 120;

    public BufferedImage[] frames;
    public int frameIndex, frameTimer;
    public int frameDelay = 2;
    public Color color = Color.WHITE;

    public int dmgmulti = 100;
    public int life = 120;
    public int pierce = 1;
    public boolean active = true;
    public HashSet<Entity> hitlist = new HashSet<>();
    public Rectangle hitbox;
    public GetImageClass imageLoader = new GetImageClass();

    public Projectile(int x, int y, int width, int height, double speed, boolean facingleft, BufferedImage[] frames, Entity owner, gamepanel gp) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.facingleft = facingleft;
        this.vx = facingleft ? -speed : speed;
        this.frames = frames;
        this.owner = owner;
        this.attack = DamageCal.Attack.capture(owner, owner.currentstate == null ? 1 : owner.currentstate.dmgmulti);
        this.gp = gp;
        this.hitbox = new Rectangle(x, y, width, height);
    }

    public DamageCal.Attack attack() { return attack.scaled(dmgmulti / 100.0); }

    public void syncHitbox() {
        hitbox.x = (int) x;
        hitbox.y = (int) y;
        hitbox.width = width;
        hitbox.height = height;
    }

    public void update() {
        x += vx;
        y += vy;
        syncHitbox();

        if (--life <= 0)
            active = false;

        if (frames != null && frames.length > 0 && ++frameTimer >= frameDelay) {
            frameTimer = 0;
            frameIndex = (frameIndex + 1) % frames.length;
        }
    }

    public boolean canHit(Entity target) {
        return active
                && target != owner
                && owner.isAlive()
                && target.canReceiveDamage()
                && target.collisionbox != null
                && target.currentstate != target.deadstate
                && !(target instanceof DropItem)
                && !hitlist.contains(target);
    }

    public void onHit(Entity target) {
        hitlist.add(target);
        if (--pierce <= 0)
            active = false;
    }

    public void draw(Graphics g) {
        if (frames == null || frames.length == 0 || !active)
            return;
        BufferedImage img = frames[frameIndex];
        if (img == null)
            return;
        int screenX = (int) x - gp.cameraX;
        int screenY = (int) y - gp.cameraY;

        if (facingleft) {
            g.drawImage(img, screenX + width, screenY, -width, height, null);
        } else {
            g.drawImage(img, screenX, screenY, width, height, null);
        }
    }
}