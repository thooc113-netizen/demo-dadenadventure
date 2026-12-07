package tiles;

import main.gamepanel;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class TileManager {
    gamepanel gp;
    public Tile[] tile;

    public int[][][] mapLayers;
    public int maxLayers = 12;

    public int originalTileSize = 32;
    public int scale = 2;
    public int tilesize = originalTileSize * scale;
    public int maxWorldCol = 50;
    public int maxWorldRow = 50;

    public TileManager(gamepanel gp) {
        this(gp, 50, 50);
    }

    public TileManager(gamepanel gp, int cols, int rows) {
        this.gp = gp;
        initForMap(cols, rows);
    }

    public void initForMap(int cols, int rows) {
        this.maxWorldCol = Math.max(1, cols);
        this.maxWorldRow = Math.max(1, rows);
        this.mapLayers = new int[maxLayers][maxWorldRow][maxWorldCol];
        this.tile = new Tile[6096];
        this.tile[0] = new Tile(null);
        this.tile[0].collision = false;
    }

    public int loadTilesetImage(String filepath, int startIndex, boolean hasCollision) {
        if (filepath == null || filepath.isEmpty()) return startIndex;
        try (InputStream is = getClass().getResourceAsStream(filepath)) {
            if (is == null) {
                System.err.println("Tileset not found: " + filepath);
                return startIndex;
            }
            BufferedImage spriteSheet = ImageIO.read(is);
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
                    tile[index + 1] = new Tile(subImg);
                    tile[index + 1].collision = hasCollision;
                    index++;
                }
            }
            return index;
        } catch (Exception e) {
            e.printStackTrace();
            return startIndex;
        }
    }

    public void loadLayerFromTMX(String tmxFilePath, String tmxLayerName, int targetLayerIndex) {
        if (tmxFilePath == null || tmxFilePath.isEmpty()) return;
        try (InputStream is = getClass().getResourceAsStream(tmxFilePath)) {
            if (is == null) {
                System.err.println("TMX not found: " + tmxFilePath);
                return;
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList layerNodes = doc.getElementsByTagName("layer");
            for (int i = 0; i < layerNodes.getLength(); i++) {
                Element layerElement = (Element) layerNodes.item(i);
                String name = layerElement.getAttribute("name");

                if (name.equalsIgnoreCase(tmxLayerName)) {
                    Element dataElement = (Element) layerElement.getElementsByTagName("data").item(0);
                    String csvContent = dataElement.getTextContent().trim();
                    String[] lines = csvContent.split("\\r?\\n");

                    int row = 0;
                    for (String line : lines) {
                        line = line.trim();
                        if (line.isEmpty()) continue;
                        if (row >= maxWorldRow) break;

                        String[] numbers = line.split(",");
                        for (int col = 0; col < maxWorldCol && col < numbers.length; col++) {
                            String numStr = numbers[col].trim();
                            if (numStr.isEmpty()) continue;

                            long rawGid = Long.parseLong(numStr);
                            int gid = (int) (rawGid & 0x1FFFFFFFL);

                            mapLayers[targetLayerIndex][row][col] = gid;
                        }
                        row++;
                    }
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void drawLayer(Graphics g, int layerIndex) {
        int startCol = Math.max(0, gp.cameraX / tilesize);
        int endCol = Math.min(maxWorldCol, (gp.cameraX + gp.width) / tilesize + 2);
        int startRow = Math.max(0, gp.cameraY / tilesize);
        int endRow = Math.min(maxWorldRow, (gp.cameraY + gp.height) / tilesize + 2);

        for (int row = startRow; row < endRow; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileNum = mapLayers[layerIndex][row][col];

                if (tileNum > 0 && tileNum < tile.length && tile[tileNum] != null) {
                    int drawX = col * tilesize - gp.cameraX;
                    int drawY = row * tilesize - gp.cameraY;
                    g.drawImage(tile[tileNum].tileimage, drawX, drawY, tilesize, tilesize, null);
                }
            }
        }
    }
}
