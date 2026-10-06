package states;

import entities.*;
import states.*;

public abstract class AirBorneState extends State {
    public AirBorneState(Entity e) {
        super(e);
    }

    @Override
    public void update() {
        if(e.currentstate != e.jumpstate && e.currentstate != e.hitstate){
        if (e.isGrounded() == true) {
            e.verticalvelocity = 0;
            if(e.rolllandingstate != null)
            e.changeState(e.rolllandingstate);
            else e.changeState(e.idlestate);
            return;
        }
    }
        if (e.wantToDash() == true && e.abletoairdash == true) {
            e.changeState(e.airdashstate);
            return;
        }
        if (e.wantToAtk() == true) {
            e.changeState(e.airatkno1state);
            return;
        }
        e.ableToMove();
        if(e.verticalvelocity < 50)
        e.verticalvelocity += e.gravitational_force;
        e.y += e.verticalvelocity;
        if (e.wantToJump() == true && e.abletodoublejump == true && e.currentstate != e.jumpstate) {
            e.changeState(e.doublejumpstate);
            return;
        }
    }
}