package font;

import java.awt.Font;
import java.io.InputStream;

/** Original game typography; Lato is reserved for the bottom-left gameplay hints. */
public final class Fonts {
    public static Font font1;
    public static Font font2;
    static { loadFonts(); }
    private static final Font HINT_BODY = loadHint("/font/Lato-Regular.ttf", Font.PLAIN);
    private static final Font HINT_BOLD = loadHint("/font/Lato-Bold.ttf", Font.BOLD);
    public Fonts() { loadFonts(); }
    public static synchronized void loadFonts() {
        if (font1 != null && font2 != null) return;
        try (InputStream text = Fonts.class.getResourceAsStream("/font/SVN-Determination-Sans.otf");
             InputStream title = Fonts.class.getResourceAsStream("/font/AncientModernTales-a7Po.ttf")) {
            font1 = Font.createFont(Font.TRUETYPE_FONT, text).deriveFont(Font.PLAIN, 14f);
            font2 = Font.createFont(Font.TRUETYPE_FONT, title).deriveFont(Font.PLAIN, 22f);
        } catch (Exception error) {
            font1 = new Font("Arial", Font.PLAIN, 14);
            font2 = new Font("Arial", Font.BOLD, 22);
        }
    }
    public static Font body(float size) { return font1.deriveFont(Font.PLAIN, size); }
    public static Font bold(float size) { return font1.deriveFont(Font.BOLD, size); }
    public static Font heading(float size) { return font2.deriveFont(size); }
    public static Font hintBody(float size) { return HINT_BODY.deriveFont(size); }
    public static Font hintBold(float size) { return HINT_BOLD.deriveFont(size); }
    private static Font loadHint(String path, int style) {
        try (InputStream input = Fonts.class.getResourceAsStream(path)) {
            if (input != null) return Font.createFont(Font.TRUETYPE_FONT, input);
        } catch (Exception error) { System.err.println("Font fallback: " + path); }
        return new Font("SansSerif", style, 14);
    }
}
