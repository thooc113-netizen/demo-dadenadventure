package entities;

import GameStates.PlayState;
import states.DarkBlist;
import main.gamepanel;

public class Enemy extends Entity {
    public enum EnemyTier {
        NORMAL,
        DEFECTIVE,
        ELITE,
        BOSS
    }

    public EnemyTier tier = EnemyTier.NORMAL;
    public int idlecounter;
    public final int patrolradius = 200;
    public final int tracingradius = 500;
    public Playertest p;
    public int tracingXdistant;
    public int tracingYdistant;

    public Enemy(gamepanel gp, int x, int y, int width, int height) {
        super(gp, x, y, width, height);
        this.abletotransition = false;
        GetImageClass imageLoader = new GetImageClass();
        this.darkblist = new DarkBlist(this, imageLoader.loadNecroSwing(), imageLoader.loadDarkBlisterProjectile());
    }

    @Override
    public void ableToMove() {
        if (currentstate == walkstate) {
            int targetX = x;
            if (facingleft)
                targetX -= speed;
            else
                targetX += speed;
            this.x = checkHorizontalPrediction(targetX);
        }
    }

    @Override
    public void update() {
        super.update();
        if (gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            p = ps.player;
        }
        if (p != null) {
            tracingXdistant = this.x - p.x;
            tracingYdistant = this.y - p.y;
        }
        if(currentstate != deadstate)
        patrol();
    }

    @Override
    public boolean wantToMove() {
        return true;
    }

    public void tracing() {
        if(currentstate == atkno1state) return;
        if (this.x <= p.x) {
            if (this.x <= p.x - p.collisionbox.width)
                this.facingleft = false;
            if (this.collisionbox.intersects(p.collisionbox)) {
                changeState(atkno1state);
            } else if (this.x < p.x) {
                changeState(walkstate);
            } else
                changeState(idlestate);
        } else if (this.x > p.x) {
            if (this.x >= p.x + p.collisionbox.width)
                this.facingleft = true;
            if (this.collisionbox.intersects(p.collisionbox)) {
                changeState(atkno1state);
            } else if(this.x >= p.x){
                changeState(walkstate);
            }
            else
                changeState(idlestate);
        }

    }

    public void patrol() {
        if (!isGrounded())
            return;
        if (idlecounter > 0)
            idlecounter--;
        if (tracingXdistant * tracingXdistant + tracingYdistant * tracingYdistant <= tracingradius * tracingradius
                && p != null) {
            tracing();
        } else if (((this.x < this.spawnX - this.patrolradius + Math.random() * 100 - 50 && facingleft)
                || (this.x > this.spawnX + this.patrolradius + Math.random() * 100 - 50 && !facingleft))
                && currentstate != idlestate) {
            idlecounter = (int) (Math.random() * 60 + 30);
            changeState(idlestate);
        }

        else if (currentstate == idlestate && idlecounter == 0) {
            changeState(walkstate);
            this.facingleft = !facingleft;
        }

    }

}
