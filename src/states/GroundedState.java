package states;

import entities.*;
import states.*;

public abstract class GroundedState extends State {
    public GroundedState(Entity e) {
        super(e);
    }

    @Override
    public void update() {
        if (e.abletotransition && e.wantToAtk() == true) {
            e.changeState(e.atkno1state);
            return;
        }
        if (e.abletotransition && e.wantToAirSlam() == true) {
            e.changeState(e.atkstate);
            return;
        }
        if (e.abletodash && e.wantToDash() == true) {
            e.changeState(e.slidestate);
            return;
        }
        if (e.abletotransition && e.wantToBackDodge() == true) {
            e.changeState(e.backdodgestate);
            return;
        }
        if (e.ableToMove) {
            e.ableToMove();
        }
        e.abletodoublejump = true;
        e.coyoteTimer = e.coyoteTimeMax;
        if (this.e.abletojump == true && e.wantToJump() == true) {
            e.changeState(e.jumpstate);
            return;
        }
        if (e.wantToRun() && e.abletorun && e.currentstate != e.runstate
        && e.currentstate != e.runstartstate && e.currentstate != e.runturnstate) {
            e.changeState(e.runstartstate);
            return;
        }
        if (!e.ableToMove) {
            e.speed = 0;
        } else if (e.currentstate == e.runstate || e.currentstate == e.runstartstate) {
            e.speed = e.runspeed;
        } else if (e.currentstate == e.runstopstate || e.currentstate == e.walktoidlestate) {
            e.speed = 0;
        } else {
            e.speed = e.walkspeed;
        }
        if (!e.isGrounded() && e.currentstate != e.hitstate) {
            e.changeState(e.fallstate);
        }
    }
}
