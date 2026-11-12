package Skill;

import entities.Playertest;

public class NecroBall extends ActiveSkill{
    public NecroBall(Playertest p){
        super(p);
        this.name = "NecroBall";
    }
    @Override
    public void activate(Playertest p) {
        if(conditionChecker()){
            p.changeState(p.necroblaster);
            this.cooldownTimer = this.baseCooldown;
        }
    }
    
    public boolean conditionChecker(){
        return(this.cooldownTimer <= 0);
    }
  
}