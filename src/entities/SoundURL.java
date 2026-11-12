package entities;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class SoundURL {
     Clip clip;
     public URL[] soundURL = new URL[50];

     public SoundURL() {
          soundURL[0] = getClass().getResource("/sfx/swordslash.wav");
          soundURL[1] = getClass().getResource("/sfx/swordslash2.wav");
          soundURL[2] = getClass().getResource("/sfx/swordslash3.wav");
          soundURL[3] = getClass().getResource("/sfx/swordslash4.wav");
          soundURL[4] = getClass().getResource("/sfx/finalswordslash.wav");
          soundURL[5] = getClass().getResource("/sfx/swingslash.wav");
          soundURL[6] = getClass().getResource("/sfx/knockup.wav");
          soundURL[7] = getClass().getResource("/sfx/slamsfx.wav");
          soundURL[8] = getClass().getResource("/sfx/jump.wav");
          soundURL[9] = getClass().getResource("/sfx/jumpland.wav");
          soundURL[10] = getClass().getResource("/sfx/dashsfx.wav");
          soundURL[11] = getClass().getResource("/sfx/walk.wav");
          soundURL[12] = getClass().getResource("/sfx/skid.wav");
          soundURL[13] = getClass().getResource("/sfx/backdodge.wav");
          soundURL[14] = getClass().getResource("/sfx/backdodgetouch.wav");
          soundURL[15] = getClass().getResource("/sfx/slidesfx.wav");
          soundURL[16] = getClass().getResource("/sfx/solidhit.wav");
          soundURL[17] = getClass().getResource("/sfx/fleshhit.wav");
          soundURL[18] = getClass().getResource("/sfx/coincollect.wav");
          soundURL[19] = getClass().getResource("/sfx/Necroball.wav");
          soundURL[21] = getClass().getResource("/sfx/whoose.wav");
          soundURL[20] = getClass().getResource("/sfx/soulcharge.wav");
          soundURL[22] = getClass().getResource("/sfx/picksoulup.wav");
          soundURL[23] = getClass().getResource("/sfx/energyinsert.wav");
          soundURL[24] = getClass().getResource("/sfx/soulreturn.wav");
          soundURL[25] = getClass().getResource("/sfx/energybell.wav");
          soundURL[26] = getClass().getResource("/sfx/energycollect.wav");
          soundURL[27] = getClass().getResource("/sfx/soulcollapse.wav");
          soundURL[28] = getClass().getResource("/sfx/LightShoot.wav");



     }
}
