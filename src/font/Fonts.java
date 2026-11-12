package font;

import java.awt.Font;
import java.io.InputStream;

public class Fonts{
    public static Font font1;
    public static Font font2;
    public Fonts(){
        loadFonts();
    }
    public static void loadFonts() {
        try {
            InputStream is1 = Fonts.class.getResourceAsStream("/font/SVN-Determination-Sans.otf");
            font1 = Font.createFont(Font.TRUETYPE_FONT, is1).deriveFont(Font.PLAIN, 14f);

            InputStream is3 = Fonts.class.getResourceAsStream("/font/AncientModernTales-a7Po.ttf");
            font2 = Font.createFont(Font.TRUETYPE_FONT, is3).deriveFont(Font.PLAIN, 22f);
        } catch (Exception e) {
            font1 = new Font("Arial", Font.PLAIN, 14);
            font2 = new Font("Arial", Font.BOLD, 22);
        }
    }
    

}