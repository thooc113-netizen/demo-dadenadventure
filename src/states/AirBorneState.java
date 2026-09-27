package states;
import entities.*;
import states.*;
public abstract class AirBorneState extends State {
    public AirBorneState(Entity e) {
        super(e);
    }

    @Override
    public void update() {
        if(e.wantToDash() == true && e.abletoairdash == true){
            e.changeState(e.airdashstate);
            return;
        }
        if(e.wantToAtk() == true){
            e.changeState(e.airatkno1state);
            return;
        }
        e.ableToMove();
        e.verticalvelocity += e.gravitational_force;
        e.y += e.verticalvelocity;
        if(e.wantToJump() == true && e.abletodoublejump == true && e.currentstate != e.jumpstate){
            e.changeState(e.doublejumpstate);
            return;
        }
        if(e.isGrounded() == true){
            e.verticalvelocity = 0;
            e.y = e.closestGrounded();
            e.changeState(e.rolllandingstate);
            return;
        }
        else{
        }
    }
}