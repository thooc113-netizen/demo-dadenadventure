package entities;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

class tuple {
    public int x, y;
    public int lit;
}

public class LightMatrix {
    public tuple[][] lightmatrix = new tuple[50][50];
    private static int[][] cachedCSV = null;

    public LightMatrix(int sx, int sy, boolean facingLeft, String filePath) {
        loadLayerCSV(filePath);

        for (int i = 0; i < 50; i++) {
            for (int j = 0; j < 50; j++) {
                lightmatrix[i][j] = new tuple();
                int colOffset = facingLeft ? (49 - j) * 5 : j * 5;
                lightmatrix[i][j].x = sx + colOffset;
                lightmatrix[i][j].y = sy + i * 5;
                lightmatrix[i][j].lit = cachedCSV[i][j];
            }
        }
    }

    public void loadLayerCSV(String filePath) {
        if (cachedCSV != null) return;
        cachedCSV = new int[50][50];

        try (InputStream is = getClass().getResourceAsStream(filePath)) {
            if (is == null) {
                System.err.println("ngu");
                return;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            int row = 0;
            String line;
            while (row < 50 && (line = br.readLine()) != null) {
                String[] numbers = line.split(",");
                for (int col = 0; col < 50 && col < numbers.length; col++) {
                    cachedCSV[row][col] = Integer.parseInt(numbers[col].trim());
                }
                row++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}