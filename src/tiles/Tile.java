package tiles;

import GameStates.*;
import main.*;
import states.*;

import java.awt.Graphics;

import entities.*;
import java.awt.image.BufferedImage;

public class Tile {
    public int width;
    public int height;
    public BufferedImage tileimage;
    public boolean collision = false;
    public Tile(BufferedImage image){
        this.tileimage = image;
    }
}
