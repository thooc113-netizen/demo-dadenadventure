package font;

import java.awt.Font;
import java.io.InputStream;

public class Fonts {
    public static Font font1;
    public static Font font2;
    public static Font font3;
    public static Font font4;
    public static Font font5;
    public static Font font6;

    private static boolean loaded = false;

    public Fonts() {
        loadFonts();
    }

    public static void loadFonts() {
        if (loaded && font1 != null && font2 != null && font3 != null
        && font4 != null && font5 != null && font6 != null) {
            return;
        }
        font1 = loadSafe("/font/SVN-Determination-Sans.otf", new Font("Arial", Font.PLAIN, 14), 14f);
        font2 = loadSafe("/font/AncientModernTales-a7Po.ttf", new Font("Arial", Font.BOLD, 22), 22f);
        font3 = loadSafe("/font/OldeTome.ttf", font2.deriveFont(Font.BOLD, 24f), 24f);
        font4 = loadSafe("/font/Cursed Gothika.ttf", font2.deriveFont(Font.BOLD, 22f), 22f);
        font5 = loadSafe("/font/upheavtt.ttf", new Font("Monospaced", Font.BOLD, 24), 24f);
        font6 = loadSafe("/font/OrbitlyFreeRegular-pgnOD.otf", font5.deriveFont(Font.BOLD, 88f), 88f);
        loaded = true;
    }

    private static Font loadSafe(String path, Font fallback, float defaultSize) {
        try (InputStream is = Fonts.class.getResourceAsStream(path)) {
            if (is != null) {
                return Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(Font.PLAIN, defaultSize);
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    public static Font get(Font base, int style, float size) {
        if (!loaded) loadFonts();
        Font f = (base != null) ? base : (font1 != null ? font1 : new Font("Arial", style, (int) size));
        return f.deriveFont(style, size);
    }
}
