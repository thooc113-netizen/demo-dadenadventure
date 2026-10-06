package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashSet;

import GameStates.PlayState;
import main.*;
import states.*;
import tiles.TileManager;

public abstract class Entity {
    // ==========================================
    // 1. THÔNG SỐ VẬT LÝ (HỘP SẮT ĐỨNG IM)
    // ==========================================
    public int x; // Tọa độ cạnh TRÁI của hộp
    public int y; // Tọa độ ĐÁY (bàn chân) của hộp
    public int width; // Chiều rộng hộp
    public int height; // Chiều cao hộp
    public Rectangle collisionbox = new Rectangle();

    public int gravitational_force = 1;
    public int speed;
    public final int walkspeed = 3;
    public final int runspeed = 10;
    public int verticalvelocity = 0;
    public int jumpforce = 25;
    public int knockbackVelocity = 0;
    public boolean knockedup = false;

    // ==========================================
    // 2. THÔNG SỐ ĐỒ HỌA (HÌNH ẢNH DÁN VÀO HỘP)
    // ==========================================
    public int scale = 2;
    public int spriteOffsetX = 0; // Dịch ảnh sang trái/phải
    public int spriteOffsetY = 0; // Dịch ảnh lên/xuống
    public boolean facingleft;

    // ==========================================
    // 3. THÔNG SỐ CHỈ SỐ & TRẠNG THÁI
    // ==========================================
    public gamepanel gp;
    public int hitrange;
    public int basedamage;
    public int basemaxhp;
    public int hp;
    public int invinciblecounter;
    public int flashcounter;

    public State currentstate;
    public IdleState idlestate;
    public WalkState walkstate;
    public JumpState jumpstate;
    public IdleToWalkState idletowalkstate;
    public WalkToIdleState walktoidlestate;
    public FallState fallstate;
    public RollLandingState rolllandingstate;
    public RunStartState runstartstate;
    public RunState runstate;
    public RunStopState runstopstate;
    public DoubleJumpState doublejumpstate;
    public RunTurnState runturnstate;
    public AtkState atkstate;
    public AirDashState airdashstate;
    public BackDodgeState backdodgestate;
    public SlideState slidestate;
    public AtkNo1State atkno1state;
    public AtkNo2State atkno2state;
    public AtkNo12State atkno12state;
    public AtkNo22State atkno22state;
    public AtkNo3State atkno3state;
    public AirAtkNo1State airatkno1state;
    public AirAtkNo2State airatkno2state;
    public DodgeAtkNo2State dodgeatkno2state;
    public DodgeAtkNo1State dodgeatkno1state;
    public HitState hitstate;
    public DeadState deadstate;

    public boolean abletojump = true;
    public boolean abletodash = true;
    public boolean abletotransition = true;
    public boolean abletorun = true;
    public boolean abletodoublejump = true;
    public boolean abletoairdash = true;
    public boolean isinvincible = false;
    public boolean active = true;
    public boolean showhitbox;
    public boolean showcollisionbox;

    public BufferedImage[] aerialdash_fxFrames;
    public BufferedImage[] aerialdash_fxsmokeFrames;
    public BufferedImage[] backdodgeatk_fxsmokeFrames;
    public BufferedImage[] jumpsmoke_fxFrames;
    public BufferedImage[] hit_vfxFrames;

    public HealthBar healthbar;
    public HashSet<Entity> hitlist = new HashSet<>();

    public Entity(gamepanel gp, int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.gp = gp;
        changeState(fallstate);
        healthbar = new HealthBar(this, gp);
    }

    public void takeDamage(int dmg, Entity attacker) {
        this.flashcounter = 4;
        this.gp.shaketimer = 4;

        if (attacker != null) {
            // Lực văng ngang
            if (attacker.x > this.x)
                this.knockbackVelocity = -attacker.currentstate.knockbackintensity;
            else
                this.knockbackVelocity = attacker.currentstate.knockbackintensity;

            // Lực hất tung
            if (attacker.currentstate.knockbackintensitybutvertical > 0) {
                this.verticalvelocity = -Math.abs(attacker.currentstate.knockbackintensitybutvertical);
                this.knockedup = true;
            }

            if (attacker instanceof Playertest) {
                this.gp.cameraShakeIntensity = attacker.currentstate.shakeintensity;
                if (hit_vfxFrames != null) {
                    int drawx = (2 * collisionbox.x + collisionbox.width) / 2
                            - (attacker.hit_vfxFrames[0].getWidth() * scale) / 2;
                    int drawy = (2 * collisionbox.y + collisionbox.height) / 2
                            - (attacker.hit_vfxFrames[0].getHeight() * scale) / 2;
                    int centerX = (2 * collisionbox.x + collisionbox.width) / 2;
                    int centerY = (2 * collisionbox.y + collisionbox.height) / 2;
                    VFXDraw hit = new VFXDraw(0, 0, drawx, drawy, attacker.hit_vfxFrames, this, gp);
                    hit.enterfacingleft = attacker.facingleft;
                    generateSparkPartical(60, centerX, centerY, attacker.facingleft, 15);
                    hit.speed = 2;
                    ((PlayState) gp.smg.currentstate).vfxlist.add(hit);
                }
            }
        }

        this.hp -= dmg;
        if (this.hp <= 0) {
            if (deadstate != null)
                changeState(deadstate);
            return;
        }
        changeState(hitstate);
    }

    public void generateSparkPartical(int ammount, double x, double y, boolean isfacingleft, int life) {
        Color color = null;
        for (int i = 0; i < ammount; i++) {
            double vx = (Math.random() - 0.5) * 6;
            if (isfacingleft) {
                vx -= 4;
            } else {
                vx += 4;
            }

            double vy = -((Math.random() * 12)-2);
            int reallife = life + (int) (Math.random() * life);
            if (i % 4 == 0)
                color = java.awt.Color.ORANGE;
            else if (i % 4 == 1)
                color = java.awt.Color.YELLOW;
            else if (i % 4 == 2)
                color = java.awt.Color.RED;
            else if (i % 4 == 3)
                color = java.awt.Color.white;
            Particle p = new Particle(x, y, vx, vy, reallife, color, gp);
            ((PlayState) gp.smg.currentstate).particlelist.add(p);
        }
    }

    public void ableToMove() {
    }

    public void update() {
        int preX = this.x, preY = this.y;
        isFacingLeft();
        if (flashcounter > 0)
            flashcounter--;
        if (knockbackVelocity != 0) {
            this.x += knockbackVelocity;
            if (knockbackVelocity > 0)
                knockbackVelocity -= 1;
            else if (knockbackVelocity < 0)
                knockbackVelocity += 1;
        }
        if (knockedup) {
            this.y += verticalvelocity;
        }
        if (currentstate != null) {
            currentstate.update();
        }
        int nowX = this.x, nowY = this.y;
        this.x = preX;
        this.y = preY;
        this.y = checkVerticalPrediction(nowY);
        this.x = checkHorizontalPrediction(nowX);
        syncCollisionBox();
        healthbar.update();
    }

    public void syncCollisionBox() {
        collisionbox.x = this.x;
        collisionbox.y = this.y - this.height;
        collisionbox.width = this.width;
        collisionbox.height = this.height;
    }

    public int checkHorizontalPrediction(int targetX) {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize * tm.scale;

        // Quét khoảng trống từ đỉnh hộp tới đáy hộp
        int topRow = (this.y - this.height + 4) / realTileSize;
        int bottomRow = (this.y - 4) / realTileSize;

        if (targetX < this.x) { // Di chuyển sang TRÁI
            int leftCol = targetX / realTileSize;
            if (leftCol >= 0 && (tm.tile[tm.mapTilenum[topRow][leftCol]].collision
                    || tm.tile[tm.mapTilenum[bottomRow][leftCol]].collision)) {
                // Va chạm! Trả về tọa độ sát vách tường trái
                return (leftCol + 1) * realTileSize;
            }
        } else if (targetX > this.x) { // Di chuyển sang PHẢI
            int rightCol = (targetX + this.width) / realTileSize;
            if (rightCol < 50 && (tm.tile[tm.mapTilenum[topRow][rightCol]].collision
                    || tm.tile[tm.mapTilenum[bottomRow][rightCol]].collision)) {
                // Va chạm! Trả về tọa độ sát vách tường phải
                return rightCol * realTileSize - this.width;
            }
        }
        return targetX; // An toàn, đi tiếp
    }

    public int checkVerticalPrediction(int targetY) {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize * tm.scale;

        // Quét từ cạnh trái hộp sang cạnh phải hộp
        int leftCol = (this.x + 2) / realTileSize;
        int rightCol = (this.x + this.width - 2) / realTileSize;

        if (targetY > this.y) { // Đang RƠI XUỐNG
            int bottomRow = targetY / realTileSize;
            if (bottomRow < 50 && (tm.tile[tm.mapTilenum[bottomRow][leftCol]].collision
                    || tm.tile[tm.mapTilenum[bottomRow][rightCol]].collision)) {
                // Va chạm mặt đất!
                this.verticalvelocity = 0;
                this.knockedup = false; // Tắt trạng thái trên không
                return bottomRow * realTileSize;
            }
        } else if (targetY < this.y) { // Đang BAY LÊN (Đụng trần)
            int topRow = (targetY - this.height) / realTileSize;
            if (topRow >= 0 && (tm.tile[tm.mapTilenum[topRow][leftCol]].collision
                    || tm.tile[tm.mapTilenum[topRow][rightCol]].collision)) {
                // Đụng trần nhà! Rơi ngược xuống
                this.verticalvelocity = 0;
                return (topRow + 1) * realTileSize + this.height;
            }
        }
        return targetY; // An toàn, bay tiếp
    }

    public void changeState(State newState) {
        hitlist.clear();
        if (currentstate == newState && currentstate != hitstate)
            return;
        if (currentstate != null)
            currentstate.exit();
        currentstate = newState;
        if (currentstate != null)
            currentstate.enter();
    }

    public void draw(Graphics g) {
        healthbar.draw(g);
        if (currentstate == null)
            return;
        BufferedImage frameToDraw = currentstate.getCurrentFrame();
        if (frameToDraw == null)
            return;

        int drawWidth = frameToDraw.getWidth() * scale;
        int drawHeight = frameToDraw.getHeight() * scale;

        int drawX = (this.x - gp.cameraX) + (currentstate.xOffset * scale) + spriteOffsetX;

        int drawY = (this.y - gp.cameraY) - drawHeight + (currentstate.yOffset * scale) + spriteOffsetY;

        if (facingleft) {
            g.drawImage(frameToDraw, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.drawImage(frameToDraw, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);
        }

        if (showcollisionbox)
            drawCollisionBox(g);
        if (showhitbox)
            drawHitBox(g);
    }

    public void drawCollisionBox(Graphics g) {
        g.setColor(java.awt.Color.RED);
        int screenx = collisionbox.x - gp.cameraX;
        int screeny = collisionbox.y - gp.cameraY;
        g.drawRect(screenx, screeny, collisionbox.width, collisionbox.height);
    }

    public void drawHitBox(Graphics g) {
        g.setColor(java.awt.Color.GREEN);
        Rectangle hit = currentstate.hitbox;
        if (hit == null)
            return;
        g.drawRect(hit.x - gp.cameraX, hit.y - gp.cameraY, hit.width, hit.height);
    }

    public int closestGrounded() {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize * tm.scale;

        // Lấy tọa độ cột ở GIỮA hộp va chạm để dò mặt đất chính xác nhất
        int currentCol = (this.x + (this.width / 2)) / realTileSize;

        // Bắt đầu dò từ gót chân hiện tại (this.y) trở xuống
        int currentYgrid = this.y / realTileSize;

        for (int i = currentYgrid; i < 50; i++) {
            // Quét xem gạch có cản đường không
            if (tm.tile[tm.mapTilenum[i][currentCol]].collision == true) {
                return i * realTileSize;
            }
        }

        // Nếu không có mặt đất (rơi tự do ra ngoài map), trả về đáy bản đồ
        return 49 * realTileSize;
    }

    public boolean wantToMove() {
        return false;
    }

    public boolean wantToRun() {
        return false;
    }

    public boolean wantToJump() {
        return false;
    }

    public boolean wantToAtk() {
        return false;
    }

    public boolean wantToAirSlam() {
        return false;
    }

    public boolean wantToBackDodge() {
        return false;
    }

    public boolean wantToDash() {
        return false;
    }

    public void isFacingLeft() {
    }

    // isGrounded / WallCollision cũ giờ có thể bỏ hoặc giữ để State check
    public boolean isGrounded() {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int ts = tm.tilesize * tm.scale;
        int bottomRow = (this.y + 1) / ts;
        int leftCol = (this.x + 2) / ts;
        int rightCol = (this.x + this.width - 2) / ts;
        if (bottomRow >= 50 || leftCol < 0 || rightCol >= 50)
            return false;
        return (tm.tile[tm.mapTilenum[bottomRow][leftCol]].collision
                || tm.tile[tm.mapTilenum[bottomRow][rightCol]].collision);
    }
}