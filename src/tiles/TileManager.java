package tiles;

import GameStates.*;
import main.*;
import states.*;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import javax.imageio.ImageIO;

import entities.*;

public class TileManager {
    gamepanel gp;
    public Tile[] tile;
    public int[][] mapTilenum;
    public int tilesize = 128;
    public int scale = 1;

    public TileManager(gamepanel gp) {
        this.gp = gp;
        this.mapTilenum = new int[50][50];
        tile = new Tile[48];
    }

    public void loadMap(String filePath) {
        try {
            InputStream is = getClass().getResourceAsStream(filePath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            int col = 0;
            int row = 0;
            while (col < 50 && row < 50) {
                String line = br.readLine();
                if (line == null) {
                    break;
                }
                String[] numbers = line.split(",");

                while (col < 50 && col < numbers.length) {
                    int num = Integer.parseInt(numbers[col]);

                    mapTilenum[row][col] = num;
                    col++;
                }
                if (col == 50 || col == numbers.length) {
                    col = 0; 
                    row++; 
                }
            }

            br.close(); 

        } catch (Exception e) {
            System.out.println("loi r fix di thg ngu");
            e.printStackTrace();
        }
    }

    public void getTileImage(String filepath) {
        try {
            BufferedImage spriteSheet = ImageIO.read(getClass().getResourceAsStream(filepath));
            int cols = 8;
            int rows = 6;
            int tileSize = 128; 
            
            int currentTileIndex = 1;

            if (tile == null || tile.length < 50) {
                tile = new Tile[50];
            }

            tile[0] = new Tile(null); 
            tile[0].collision = false;

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (currentTileIndex >= 49) 
                        break;

                    BufferedImage image = spriteSheet.getSubimage(
                            j * tileSize,
                            i * tileSize,
                            tileSize,
                            tileSize);
                    tile[currentTileIndex] = new Tile(image);
                    tile[currentTileIndex].collision = true;
                    
                    currentTileIndex++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics g) {
        int col = 0;
        int row = 0;
        while (col < 50 && row < 50) {
            int tileNum = mapTilenum[row][col];
            if (tileNum >= 0 && tileNum < tile.length && tile[tileNum] != null) {
                int drawX = col * tilesize * scale - gp.cameraX;
                int drawY = row * tilesize * scale - gp.cameraY;
                Tile currenttile = tile[mapTilenum[row][col]];
                g.drawImage(currenttile.tileimage, drawX,
                        drawY, tilesize * scale, tilesize * scale, null);
            }
            col++;
            if (col == 50 || col == mapTilenum[row].length) {
                col = 0;
                row++;
            }
        }

    }
}
