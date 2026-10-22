package tiles;

import main.gamepanel;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.imageio.ImageIO;

public class TileManager {
    gamepanel gp;
    public Tile[] tile;
    
    // [0] = BackProps, [1] = Ground, [2] = FrontProps
    public int[][][] mapLayers; 
    
    public int originalTileSize = 32; 
    public int scale = 2; 
    public int tilesize = originalTileSize * scale; // = 128
    public int maxWorldCol = 50;
    public int maxWorldRow = 50;

    public TileManager(gamepanel gp) {
        this.gp = gp;
        this.mapLayers = new int[3][maxWorldRow][maxWorldCol];
        this.tile = new Tile[2000];
        this.tile[0] = new Tile(null);
        this.tile[0].collision = false;
    }

    public int loadTilesetImage(String filepath, int startIndex, boolean hasCollision) {
        try {
            BufferedImage spriteSheet = ImageIO.read(getClass().getResourceAsStream(filepath));
            int cols = spriteSheet.getWidth() / originalTileSize;
            int rows = spriteSheet.getHeight() / originalTileSize;

            int index = startIndex;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    BufferedImage subImg = spriteSheet.getSubimage(
                            c * originalTileSize,
                            r * originalTileSize,
                            originalTileSize,
                            originalTileSize);
                    tile[index+1] = new Tile(subImg);
                    tile[index+1].collision = hasCollision;
                    index++;
                }
            }
            return index;
        } catch (Exception e) {
            e.printStackTrace();
            return startIndex;
        }
    }

    public void loadLayerCSV(String filePath, int layerIndex, int offset) {
    try {
        InputStream is = getClass().getResourceAsStream(filePath);
        BufferedReader br = new BufferedReader(new InputStreamReader(is));

        int row = 0;
        String line;
        while (row < maxWorldRow && (line = br.readLine()) != null) {
            String[] numbers = line.split(",");
            for (int col = 0; col < maxWorldCol && col < numbers.length; col++) {
                int rawVal = Integer.parseInt(numbers[col].trim());
                
                if (rawVal == -1) {
                    mapLayers[layerIndex][row][col] = 0;
                } else {
                    mapLayers[layerIndex][row][col] = rawVal + 1 + offset;
                }
            }
            row++;
        }
        br.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    public void drawLayer(Graphics g, int layerIndex) {
        for (int row = 0; row < maxWorldRow; row++) {
            for (int col = 0; col < maxWorldCol; col++) {
                int tileNum = mapLayers[layerIndex][row][col];
                
                if (tileNum >= 0 && tileNum < tile.length && tile[tileNum] != null) {
                    int drawX = col * tilesize - gp.cameraX;
                    int drawY = row * tilesize - gp.cameraY;

                    if (drawX + tilesize > 0 && drawX < gp.width &&
                        drawY + tilesize > 0 && drawY < gp.height) {
                        g.drawImage(tile[tileNum].tileimage, drawX, drawY, tilesize, tilesize, null);
                    }
                }
            }
        }
    }
}