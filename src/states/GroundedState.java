package states;

import entities.*;
import states.*;

public abstract class GroundedState extends State {
    public GroundedState(Entity e) {
        super(e);
    }

    @Override
    public void update() {
        if(e.wantToRealeaseSoul() && ((Playertest)e).SoulReleased == false){
            e.changeState(e.soulrelease);
            return;
        }
        if (e.wantToUseNo1Skill()) {
            e.changeState(e.necroblaster);
            return;
        }
        if (e.wantToUseNo2Skill()) {
            e.changeState(e.lightblaster);
            return;
        }
        if (e.wantToUseNo3Skill()) {
            e.changeState(e.darkblist);
            return;
        }
        if (e.wantToAtk() == true) {
            e.changeState(e.atkno1state);
            return;
        }
        if (e.wantToAirSlam() == true) {
            e.changeState(e.atkstate);
            return;
        }
        if (e.wantToDash() == true) {
            e.changeState(e.slidestate);
            return;
        }
        if (e.wantToBackDodge() == true) {
            e.changeState(e.backdodgestate);
            return;
        }
        e.ableToMove();
        e.abletodoublejump = true;
        if (this.e.abletojump == true && e.wantToJump() == true) {
            e.changeState(e.jumpstate);
            return;
        }
        if (e.wantToRun() == true && e.abletorun == true && e.currentstate != e.runstate) {
            e.changeState(e.runstartstate);
            return;
        }
        if (e.currentstate == e.runstate)
            e.speed = e.runspeed;
        else
            e.speed = e.walkspeed;
        if (!e.isGrounded() && e.currentstate != e.hitstate) {
            e.changeState(e.fallstate);
        }
        // else if(e.ableToDash == true && e.wantToDash ==
        // true)e.changeState(dashstate)
    }
}