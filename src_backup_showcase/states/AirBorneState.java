package states;

import GameStates.PlayState;
import entities.*;
import java.awt.image.BufferedImage;

public abstract class AirBorneState extends State {
    public AirBorneState(Entity e) {
        super(e);
    }

    protected void spawnLandingDust() {
        if (e == null || e.gp == null || e.gp.smg == null || !(e.gp.smg.currentstate instanceof PlayState ps)) return;
        BufferedImage[] dustFrames = new GetImageClass().loadJumpParticle();
        if (dustFrames == null || dustFrames.length == 0 || dustFrames[0] == null) return;
        int footX = (e.collisionbox != null) ? (e.collisionbox.x + e.collisionbox.width / 2) : e.centerX;
        int footY = (e.collisionbox != null) ? (e.collisionbox.y + e.collisionbox.height) : (e.y + e.height);
        VFXDraw dust = new VFXDraw(0, 40, footX, footY, dustFrames, e, e.gp);
        dust.ignoreEntityScale = true;
        dust.vfxscale = 1.0;
        dust.drawScale = 1.0;
        dust.anchorBottom = true;
        dust.speed = 1.0;
        ps.vfxlist.add(dust);
    }

    @Override
    public void update() {
        if (e.coyoteTimer > 0) {
            e.coyoteTimer--;
        }
        if (e.verticalvelocity < 50)
        e.verticalvelocity += e.gravitational_force;
        e.y += e.verticalvelocity;
        if (e.wantToJump() == true && e.abletojump == true && e.currentstate != e.jumpstate) {
            if (e.coyoteTimer > 0) {
                e.coyoteTimer = 0;
                e.changeState(e.jumpstate);
                return;
            }
            if (e.abletodoublejump == true) {
                e.changeState(e.doublejumpstate);
                return;
            }
        }
        if (e.currentstate != e.jumpstate && e.currentstate != e.hitstate) {
            if (e.isGrounded() == true) {
                e.verticalvelocity = 0;
                spawnLandingDust();
                if (e.rolllandingstate != null && e.abletotransition)
                e.changeState(e.rolllandingstate);
                else
                e.changeState(e.idlestate);
                return;
            }
        }
        if (e.wantToDash() == true && e.abletodash == true && e.abletoairdash == true) {
            e.changeState(e.airdashstate);
            return;
        }
        if (e.wantToAtk() == true && e.abletotransition == true) {
            e.changeState(e.airatkno1state);
            return;
        }
        if (e.ableToMove) {
            e.ableToMove();
        }
    }
}
