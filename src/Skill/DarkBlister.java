package Skill;

import entities.Playertest;

public class DarkBlister extends ActiveSkill{
    public DarkBlister(Playertest p){
        super(p);
        this.name = "DarkBlister";
    }
    

    @Override
    public void activate(Playertest p) {
        if(conditionChecker()){
            p.changeState(p.darkblist);
            this.cooldownTimer = this.baseCooldown;
        }
    }
    
    public boolean conditionChecker(){
        return(this.cooldownTimer <= 0);
    }
  
}