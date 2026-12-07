package pet;

import entities.GetImageClass;
import entities.Playertest;
import entities.SoundURL;
import main.gamepanel;

public class Cooper extends Pet {
    private int soundCooldown = 0;
    private int ambientSoundTimer = 180;

    public Cooper() {
        super();
        initCooper();
    }

    public Cooper(Playertest owner, gamepanel gp) {
        super(owner, gp);
        initCooper();
    }

    private void initCooper() {
        this.name = "Cooper";
        this.scale = 1;
        this.frameSpeed = 3;
        this.autoBuff = true;
        this.buffDuration = 20 * 60;
        this.buffMaxCooldown = 60 * 60;

        this.normalstate = GetImageClass.loadCooperFly();
        this.reststate = GetImageClass.loadCooperIdle();
        this.normalToRestState = GetImageClass.loadCooperFlyToRest();
        this.restToNormalState = GetImageClass.loadCooperRestToFly();
    }

    private void playCooperSound(int soundId, int cooldownTicks) {
        gamepanel panel = (this.gp != null) ? this.gp : (this.owner != null ? this.owner.gp : null);
        if (panel != null && soundCooldown <= 0) {
            panel.playSound(soundId);
            soundCooldown = cooldownTicks;
        }
    }

    private void playPopSound(int soundId) {
        gamepanel panel = (this.gp != null) ? this.gp : (this.owner != null ? this.owner.gp : null);
        if (panel != null) {
            panel.playSound(soundId);
        }
    }

    @Override
    public void setState(petstate newState) {
        if (newState == null || this.currentState == newState) return;
        super.setState(newState);

        switch (newState) {
            case REST_TO_NORMAL -> {
                playCooperSound(SoundURL.COOPER_REST_TO_FLY, 75);
                ambientSoundTimer = 260;
            }
            case NORMAL_TO_REST -> {
                playCooperSound(SoundURL.COOPER_FLY_TO_REST, 75);
                ambientSoundTimer = 260;
            }
            case NORMAL -> {
                playCooperSound(SoundURL.COOPER_FLY, 90);
                ambientSoundTimer = 300;
            }
            case REST -> {
                playCooperSound(SoundURL.COOPER_REST, 90);
                ambientSoundTimer = 320;
            }
        }
    }

    @Override
    public void updateLogic() {
        if (soundCooldown > 0) soundCooldown--;
        super.updateLogic();

        if (!active) return;

        if (frameTick == 0) {
            if (currentState == petstate.REST_TO_NORMAL) {
                if (frameIndex == 14) playPopSound(SoundURL.COOPER_POP_1);
                else if (frameIndex == 20) playPopSound(SoundURL.COOPER_POP_2);
                else if (frameIndex == 26) playPopSound(SoundURL.COOPER_POP_3);
                else if (frameIndex == 32) playPopSound(SoundURL.COOPER_POP_4);
                else if (frameIndex == 38) playPopSound(SoundURL.COOPER_POP_5);
                else if (frameIndex == 44) playPopSound(SoundURL.COOPER_POP_1);
                else if (frameIndex == 50) playPopSound(SoundURL.COOPER_POP_3);
                else if (frameIndex == 56) playPopSound(SoundURL.COOPER_POP_4);
                else if (frameIndex == 62) playPopSound(SoundURL.COOPER_POP_5);
            } else if (currentState == petstate.NORMAL_TO_REST) {
                if (frameIndex == 4) playPopSound(SoundURL.COOPER_POP_5);
                else if (frameIndex == 10) playPopSound(SoundURL.COOPER_POP_3);
                else if (frameIndex == 16) playPopSound(SoundURL.COOPER_POP_2);
                else if (frameIndex == 22) playPopSound(SoundURL.COOPER_POP_1);
            } else if (currentState == petstate.REST) {
                if (frameIndex == 13) playPopSound(SoundURL.COOPER_POP_1);
            }
        }

        if (ambientSoundTimer > 0) {
            ambientSoundTimer--;
        } else {
            if (currentState == petstate.NORMAL) {
                playCooperSound(SoundURL.COOPER_FLY, 120);
                ambientSoundTimer = 360;
            } else if (currentState == petstate.REST) {
                playCooperSound(SoundURL.COOPER_REST, 120);
                ambientSoundTimer = 420;
            } else {
                ambientSoundTimer = 180;
            }
        }
    }

    @Override
    public void buff(Playertest target) {
        if (!active || target == null || target.stats == null || target.stats.hp <= 0) return;

        if (target.statusmng != null && target.statusmng.heal != null) {
            target.statusmng.trigger(target.statusmng.heal, buffDuration);
        }

        onBuff(target);
        this.buffCooldown = this.buffMaxCooldown;
        this.buffEffectTimer = 24;
    }

    @Override
    protected void onBuff(Playertest target) {
    }
}
