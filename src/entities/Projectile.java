package entities;

import GameStates.PlayState;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import main.gamepanel;
import tiles.TileManager;

public class Projectile {
    public double x, y;
    public double vx, vy;
    public double accel = 1.03;
    public double maxSpeed = 28.0;
    public int width, height;
    public boolean facingleft;
    public Entity owner;
    public gamepanel gp;
    public boolean lit = true;
    public int lightradius = 120;

    public BufferedImage[] frames;
    public BufferedImage[] decayframes;
    public int frameIndex, frameTimer;
    public int frameDelay = 2;

    public boolean decaying = false;
    public int decayIndex = 0;
    public int decayTimer = 0;
    public int decayDelay = 2;
    public double scale = 1.0;
    public double decayScale = 1.0;
    public int stunDuration = 0;
    public int knockbackPower = 0;
    public int shakeDuration = 0;
    public int shakeIntensity = 0;

    public Color color = Color.WHITE;
    public Element element = Element.NONE;

    public int dmgmulti = 100;
    public int life = 120;
    public int pierce = 1;
    public int aoeRadius = 0;
    public int skillRank = 1;
    protected boolean decayBehaviorTriggered = false;
    public boolean active = true;
    public HashSet<Entity> hitlist = new HashSet<>();
    public Rectangle hitbox;
    public GetImageClass imageLoader = new GetImageClass();

    public Projectile(int x, int y, int width, int height, double speed, boolean facingleft, Entity owner, gamepanel gp) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.facingleft = facingleft;
        this.vx = facingleft ? -speed : speed;
        this.owner = owner;
        this.gp = gp;
        this.hitbox = new Rectangle(x, y, width, height);
        loadFrames();
        loadDecay();
    }

    public void loadFrames() {
    }

    public void loadDecay() {
    }

    public void setScale(double scale) {
        this.scale = scale;
        syncHitbox();
    }

    public void syncHitbox() {
        int scaledW = Math.max(1, (int) Math.round(width * scale));
        int scaledH = Math.max(1, (int) Math.round(height * scale));
        hitbox.x = (int) Math.round(x + width / 2.0 - scaledW / 2.0);
        hitbox.y = (int) Math.round(y + height / 2.0 - scaledH / 2.0);
        hitbox.width = scaledW;
        hitbox.height = scaledH;
    }

    public boolean checkTileCollision() {
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return false;
        TileManager tm = ps.tmg;
        if (tm == null || tm.mapLayers == null || tm.tile == null) return false;
        int ts = tm.tilesize;

        int leftCol = hitbox.x / ts;
        int rightCol = (hitbox.x + hitbox.width - 1) / ts;
        int topRow = hitbox.y / ts;
        int bottomRow = (hitbox.y + hitbox.height - 1) / ts;

        if (leftCol < 0 || rightCol >= tm.maxWorldCol || topRow < 0 || bottomRow >= tm.maxWorldRow) {
            return true;
        }

        for (int r = topRow; r <= bottomRow; r++) {
            for (int c = leftCol; c <= rightCol; c++) {
                int gid = tm.mapLayers[2][r][c];
                if (gid > 0 && gid < tm.tile.length && tm.tile[gid] != null && tm.tile[gid].collision) {
                    return true;
                }
            }
        }
        return false;
    }

    public void triggerDecay() {
        if (decaying) return;
        decaybehavior();
        if (decayframes == null || decayframes.length == 0) {
            active = false;
            return;
        }
        if (shakeDuration > 0 && shakeIntensity > 0 && gp != null) {
            gp.triggerCameraShake(Math.max(6, shakeDuration / 2), Math.max(5, shakeIntensity * 2 / 3), true, true);
        }
        decaying = true;
        vx = 0;
        vy = 0;
        decayIndex = 0;
        decayTimer = 0;
    }

    public void decaybehavior() {
        if (decayBehaviorTriggered || aoeRadius <= 0) return;
        decayBehaviorTriggered = true;
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return;

        int originX = (int) Math.round(x + width / 2.0);
        int originY = (int) Math.round(y + height / 2.0);
        int r2 = aoeRadius * aoeRadius;

        boolean hitAny = false;
        for (Entity target : ps.enemyList) {
            if (target instanceof Enemy enemy && enemy.active && enemy.stats != null && enemy.stats.hp > 0
            && enemy.currentstate != enemy.deadstate && enemy != owner) {
                int dx = enemy.centerX - originX;
                int dy = enemy.centerY - originY;
                if (dx * dx + dy * dy <= r2) {
                    decayonhit(enemy);
                    hitAny = true;
                }
            }
        }
        if (hitAny) {
            gp.triggerCameraShake(8, 8, true, true);
        }
    }

    protected void applySkillRankScaling(int skillId, int baseAoeRadius) {
        int rank = 1;
        if (skillId >= 0 && owner instanceof Playertest plr && plr.smng != null) {
            Skill.ActiveSkill sk = plr.smng.skillDatabase.get(skillId);
            if (sk != null) {
                rank = Math.max(1, sk.rank);
                this.dmgmulti = sk.syncedDmgPercent;
                this.pierce = sk.syncedPierce;
            }
        }
        this.skillRank = rank;
        this.aoeRadius = (int) Math.round(baseAoeRadius * getRankVisualScaleFactor());
    }

    protected double getRankVisualScaleFactor() {
        return 1.0 + Math.min(0.64, Math.max(0, skillRank - 1) * 0.08);
    }

    protected double getRankAoeDmgRatio(double baseRatio) {
        return baseRatio + Math.min(0.35, Math.max(0, skillRank - 1) * 0.04);
    }

    protected int getRankStatusDuration(int baseTicks) {
        return Math.max(15, (int) Math.round(baseTicks * (1.0 + Math.min(0.60, Math.max(0, skillRank - 1) * 0.06))));
    }

    public void decayonhit(Enemy target) {
    }

    public void update() {
        if (!active) return;

        if (decaying) {
            if (decayframes == null || decayframes.length == 0) {
                active = false;
                return;
            }
            if (++decayTimer >= decayDelay) {
                decayTimer = 0;
                decayIndex++;
                if (decayIndex >= decayframes.length) {
                    active = false;
                }
            }
            return;
        }

        if (accel > 1.0 && Math.abs(vx) > 0.01 && Math.abs(vx) < maxSpeed) {
            vx *= accel;
            if (Math.abs(vx) > maxSpeed) {
                vx = (vx > 0) ? maxSpeed : -maxSpeed;
            }
        }

        x += vx;
        y += vy;
        syncHitbox();

        if (checkTileCollision() || --life <= 0) {
            triggerDecay();
            return;
        }

        if (frames != null && frames.length > 0 && ++frameTimer >= frameDelay) {
            frameTimer = 0;
            frameIndex = (frameIndex + 1) % frames.length;
        }
    }

    public boolean canHit(Entity target) {
        return active
        && !decaying
        && target != owner
        && target.active
        && target.collisionbox != null
        && target.currentstate != target.deadstate
        && !(target instanceof DropItem)
        && !hitlist.contains(target);
    }

    public void onHit(Entity target) {
        hitlist.add(target);
        if (target != null) {
            if (knockbackPower > 0) {
                target.knockbackVelocity = this.facingleft ? -knockbackPower : knockbackPower;
            }
            if (stunDuration > 0 && target.statusmng != null && target.statusmng.stun != null) {
                target.statusmng.trigger(target.statusmng.stun, this.owner, stunDuration);
            }
        }
        if (shakeDuration > 0 && shakeIntensity > 0 && gp != null) {
            gp.triggerCameraShake(shakeDuration, shakeIntensity, true, true);
        }
        if (--pierce <= 0) {
            triggerDecay();
        }
    }

    public void draw(Graphics g) {
        if (!active) return;

        BufferedImage img = null;
        if (decaying) {
            if (decayframes != null && decayIndex < decayframes.length) {
                img = decayframes[decayIndex];
            }
        } else if (frames != null && frames.length > 0) {
            img = frames[frameIndex];
        }

        if (img == null) return;
        int screenX = (int) x - gp.cameraX;
        int screenY = (int) y - gp.cameraY;

        int drawW = (int) Math.round(width * scale);
        int drawH = (int) Math.round(height * scale);
        int drawX = screenX + width / 2 - drawW / 2;
        int drawY = screenY + height / 2 - drawH / 2;
        if (decaying) {
            double effectiveScale = (decayScale != 1.0) ? decayScale : scale;
            if (effectiveScale != 1.0) {
                drawW = (int) Math.round(img.getWidth() * effectiveScale);
                drawH = (int) Math.round(img.getHeight() * effectiveScale);
                drawX = screenX + width / 2 - drawW / 2;
                drawY = screenY + height / 2 - drawH / 2;
            }
        }
        if (facingleft) {
            g.drawImage(img, drawX + drawW, drawY, -drawW, drawH, null);
        } else {
            g.drawImage(img, drawX, drawY, drawW, drawH, null);
        }
    }
}
