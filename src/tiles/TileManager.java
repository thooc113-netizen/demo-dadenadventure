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
    
    // Mở rộng lên 5 layer (hoặc nhiều hơn tùy map của bạn)
    // Giữ nguyên quy ước: mapLayers[2] là layer chứa mặt đất chính để khớp với Entity.java
    public int[][][] mapLayers; 
    public int maxLayers = 5;
    
    public int originalTileSize = 32; 
    public int scale = 2; 
    public int tilesize = originalTileSize * scale;
    public int maxWorldCol = 50;
    public int maxWorldRow = 50;

    public TileManager(gamepanel gp) {
        this.gp = gp;
        this.mapLayers = new int[maxLayers][maxWorldRow][maxWorldCol];
        this.tile = new Tile[2500];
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

    /**
     * Đọc một Layer bất kỳ (theo tên Layer trong Tiled) từ file .tmx vào mapLayers[targetLayerIndex]
     */
    public void loadLayerFromTMX(String tmxFilePath, String tmxLayerName, int targetLayerIndex) {
        try {
            InputStream is = getClass().getResourceAsStream(tmxFilePath);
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

                            // Dùng Long để tránh tràn số khi Tiled bật bit flip (X/Y/Z), sau đó lọc lấy 29 bit GID gốc
                            long rawGid = Long.parseLong(numStr);
                            int gid = (int) (rawGid & 0x1FFFFFFFL);

                            mapLayers[targetLayerIndex][row][col] = gid;
                        }
                        row++;
                    }
                    break;
                }
            }
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Giữ lại hàm cũ nếu bạn vẫn muốn nạp file CSV rời ở các map thử nghiệm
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
                
                if (tileNum > 0 && tileNum < tile.length && tile[tileNum] != null) {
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