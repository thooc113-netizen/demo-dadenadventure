package entities;

import java.net.URL;
import javax.sound.sampled.Clip;

public class SoundURL {
     public static final int SWORD_SLASH_1       = 0;
     public static final int SWORD_SLASH_2       = 1;
     public static final int SWORD_SLASH_3       = 2;
     public static final int SWORD_SLASH_4       = 3;
     public static final int FINAL_SWORD_SLASH   = 4;
     public static final int SWING_SLASH         = 5;
     public static final int KNOCK_UP            = 6;
     public static final int SLAM_SFX            = 7;
     public static final int JUMP                = 8;
     public static final int JUMP_LAND           = 9;
     public static final int DASH                = 10;
     public static final int WALK                = 11;
     public static final int SKID                = 12;
     public static final int BACK_DODGE          = 13;
     public static final int BACK_DODGE_TOUCH    = 14;
     public static final int SLIDE               = 15;
     public static final int SOLID_HIT           = 16;
     public static final int FLESH_HIT           = 17;
     public static final int COIN_COLLECT        = 18;
     public static final int NECRO_BALL          = 19;
     public static final int SOUL_CHARGE         = 20;
     public static final int WHOOSH              = 21;
     public static final int PICK_SOUL_UP        = 22;
     public static final int ENERGY_INSERT       = 23;
     public static final int SOUL_RETURN         = 24;
     public static final int ENERGY_BELL         = 25;
     public static final int ENERGY_COLLECT      = 26;
     public static final int SOUL_COLLAPSE       = 27;
     public static final int LIGHT_SHOOT         = 28;

     // --- CAC SLOT SFX MOI (TU DIEN DUONG DAN FILE .WAV VAO RES/SFX/) ---
     public static final int CRIT_HIT            = 29; // Chi mang (Critical Hit)
     public static final int SHIELD_BLOCK        = 30; // Do don (Block)
     public static final int LEVEL_UP            = 31; // Len cap (Level Up)
     public static final int UI_CLICK            = 32; // Click nut / Chuyen tab UI
     public static final int UI_ERROR            = 33; // Loi / Thieu tai nguyen / Cuong hoa xit
     public static final int EQUIP_GEAR          = 34; // Mac / Thao trang bi
     public static final int ITEM_PICKUP         = 35; // Nhat vat pham / Trang bi
     public static final int GEM_PICKUP          = 36; // Nhat Gem tien te
     public static final int BLACKSMITH_FORGE    = 37; // Bua dap de (Cuong hoa / Tay luyen)
     public static final int BLACKSMITH_REPAIR   = 38; // Sua do / Nau do (Smelt)
     public static final int JEWELER_SOCKET      = 39; // Mo lo / Kham / Thao / Infuse ngoc
     public static final int BOOK_CONSUME        = 40; // Doc / Su dung SkillBook
     public static final int ENEMY_DEATH         = 41; // Quai chet
     public static final int PLAYER_DEATH        = 42; // Nguoi choi chet
     public static final int INVENTORY_OPEN      = 43; // Mo tui do / Tuong tac NPC
public static final int SWORD_SLASH_5          = 44;
     public static final int KEYSTONE_ABYSSAL_PACT  = 45;
     public static final int KEYSTONE_BLOOD_FRENZY  = 46;
     public static final int KEYSTONE_EMERG_SHIELD  = 47;
     public static final int KEYSTONE_EXECUTIONER   = 48;
     public static final int KEYSTONE_PHANTOM_STEP  = 49;
     public static final int KEYSTONE_SOUL_CRIT     = 50;
     public static final int KEYSTONE_SPELLWEAVER   = 51;
     public static final int KEYSTONE_TEMPEST       = 52;
     public static final int KEYSTONE_THORNS        = 53;
     public static final int KEYSTONE_EXPIRE        = 54;
     public static final int SHIELD_BREAK           = 55;
     public static final int PLAYER_HURT            = 56;
     public static final int SPELL_LIGHT_BLAST      = 57;
     public static final int SPELL_DARK_BLIST       = 58;
     public static final int NODE_UNLOCK            = 59;
     public static final int UI_CLOSE               = 60;
     public static final int TIME_STOP              = 61;
     public static final int BAT_ATTACK             = 62;
     public static final int RAT_ATTACK             = 63;
     public static final int SLIME_ATTACK           = 64;
     public static final int MIMIC_ATTACK           = 65;
     public static final int ENEMY_HURT             = 66;

     public URL[] soundURL = new URL[72];

     public SoundURL() {
          soundURL[0]  = getClass().getResource("/sfx/swordslash.wav");
          soundURL[1]  = getClass().getResource("/sfx/swordslash2.wav");
          soundURL[2]  = getClass().getResource("/sfx/swordslash3.wav");
          soundURL[3]  = getClass().getResource("/sfx/swordslash4.wav");
          soundURL[4]  = getClass().getResource("/sfx/finalswordslash.wav");
          soundURL[5]  = getClass().getResource("/sfx/swingslash.wav");
          soundURL[6]  = getClass().getResource("/sfx/knockup.wav");
          soundURL[7]  = getClass().getResource("/sfx/slamsfx.wav");
          soundURL[8]  = getClass().getResource("/sfx/jump.wav");
          soundURL[9]  = getClass().getResource("/sfx/jumpland.wav");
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
          soundURL[20] = getClass().getResource("/sfx/soulcharge.wav");
          soundURL[21] = getClass().getResource("/sfx/whoose.wav");
          soundURL[22] = getClass().getResource("/sfx/picksoulup.wav");
          soundURL[23] = getClass().getResource("/sfx/energyinsert.wav");
          soundURL[24] = getClass().getResource("/sfx/soulreturn.wav");
          soundURL[25] = getClass().getResource("/sfx/energybell.wav");
          soundURL[26] = getClass().getResource("/sfx/energycollect.wav");
          soundURL[27] = getClass().getResource("/sfx/soulcollapse.wav");
          soundURL[28] = getClass().getResource("/sfx/LightShoot.wav");

          // --- TU CHEN FILE .WAV CUA BAN VAO CAC DUONG DAN DUOI DAY ---
          soundURL[CRIT_HIT]          = getClass().getResource("/sfx/crit_hit.wav");
          soundURL[SHIELD_BLOCK]      = getClass().getResource("/sfx/shield_block.wav");
          soundURL[LEVEL_UP]          = getClass().getResource("/sfx/level_up.wav");
          soundURL[UI_CLICK]          = getClass().getResource("/sfx/ui_click.wav");
          soundURL[UI_ERROR]          = getClass().getResource("/sfx/ui_error.wav");
          soundURL[EQUIP_GEAR]        = getClass().getResource("/sfx/equip_gear.wav");
          soundURL[ITEM_PICKUP]       = getClass().getResource("/sfx/item_pickup.wav");
          soundURL[GEM_PICKUP]        = getClass().getResource("/sfx/gem_pickup.wav");
          soundURL[BLACKSMITH_FORGE]  = getClass().getResource("/sfx/anvil_forge.wav");
          soundURL[BLACKSMITH_REPAIR] = getClass().getResource("/sfx/anvil_repair.wav");
          soundURL[JEWELER_SOCKET]    = getClass().getResource("/sfx/gem_socket.wav");
          soundURL[BOOK_CONSUME]      = getClass().getResource("/sfx/book_use.wav");
          soundURL[ENEMY_DEATH]       = getClass().getResource("/sfx/enemy_death.wav");
          soundURL[PLAYER_DEATH]      = getClass().getResource("/sfx/player_death.wav");
          soundURL[INVENTORY_OPEN]    = getClass().getResource("/sfx/bag_open.wav");
          soundURL[SWORD_SLASH_5]          = getClass().getResource("/sfx/swordslash5.wav");
          soundURL[KEYSTONE_ABYSSAL_PACT]  = getClass().getResource("/sfx/keystone_abyssal.wav");
          soundURL[KEYSTONE_BLOOD_FRENZY]  = getClass().getResource("/sfx/keystone_bloodfrenzy.wav");
          soundURL[KEYSTONE_EMERG_SHIELD]  = getClass().getResource("/sfx/keystone_shield.wav");
          soundURL[KEYSTONE_EXECUTIONER]   = getClass().getResource("/sfx/keystone_executioner.wav");
          soundURL[KEYSTONE_PHANTOM_STEP]  = getClass().getResource("/sfx/keystone_phantom.wav");
          soundURL[KEYSTONE_SOUL_CRIT]     = getClass().getResource("/sfx/keystone_soulcrit.wav");
          soundURL[KEYSTONE_SPELLWEAVER]   = getClass().getResource("/sfx/keystone_spellweaver.wav");
          soundURL[KEYSTONE_TEMPEST]       = getClass().getResource("/sfx/keystone_tempest.wav");
          soundURL[KEYSTONE_THORNS]        = getClass().getResource("/sfx/keystone_thorns.wav");
          soundURL[KEYSTONE_EXPIRE]        = getClass().getResource("/sfx/keystone_expire.wav");
          soundURL[SHIELD_BREAK]           = getClass().getResource("/sfx/shield_break.wav");
          soundURL[PLAYER_HURT]            = getClass().getResource("/sfx/player_hurt.wav");
          soundURL[SPELL_LIGHT_BLAST]      = getClass().getResource("/sfx/spell_lightblast.wav");
          soundURL[SPELL_DARK_BLIST]       = getClass().getResource("/sfx/spell_darkblist.wav");
          soundURL[NODE_UNLOCK]            = getClass().getResource("/sfx/node_unlock.wav");
          soundURL[UI_CLOSE]               = getClass().getResource("/sfx/ui_close.wav");
          soundURL[TIME_STOP]              = getClass().getResource("/sfx/time_stop.wav");

          // Monster SFX
          soundURL[BAT_ATTACK]             = loadResource("/sfx/BAT_ATTACK.wav", "/sfx/bat_attack.wav");
          soundURL[RAT_ATTACK]             = loadResource("/sfx/RAT_ATTACK.wav", "/sfx/rat_attack.wav");
          soundURL[SLIME_ATTACK]           = loadResource("/sfx/SLIME_ATTACK.wav", "/sfx/slime_attack.wav");
          soundURL[MIMIC_ATTACK]           = loadResource("/sfx/MIMIC_ATTACK.wav", "/sfx/mimic_attack.wav");
          soundURL[ENEMY_HURT]             = loadResource("/sfx/ENEMY_HURT.wav", "/sfx/enemy_hurt.wav");
     }

     private URL loadResource(String... paths) {
          for (String path : paths) {
               URL u = getClass().getResource(path);
               if (u != null) return u;
          }
          return null;
     }
}
