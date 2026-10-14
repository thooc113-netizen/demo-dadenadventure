package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.lang.foreign.PaddingLayout;
import java.util.HashSet;

import GameStates.PlayState;
import main.*;
import states.*;
import tiles.TileManager;
public class EntityStats {
    public int level;
    public int hitrange;
    public int basedamage;
    public int basemaxhp;
    public int hp;
    public int stamina;
    public int basestamina;
    public int invinciblecounter;
    public int flashcounter;
    public int staminarecoverspeed;// higher mean slower;
    public double defmod = 1; // chạy từ 0.0 đến 1.0 (chỉ số miễn thương)  dmg = basedmg * defmod;

}
