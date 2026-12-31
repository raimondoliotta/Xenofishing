package fishing;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

/** Un foglio 4 x 4, una riga per mare. Le coordinate della bocca sono locali alla cella. */
public final class FishSprites {
    private static final int CELL_W = 384;
    private static final int CELL_H = 256;
    private static final int DEX_W = 84;
    private static final int DEX_H = 56;
    private static final int LINE_W = 60;
    private static final int LINE_H = 40;

    private record Sprite(BufferedImage dex, BufferedImage line, int hookX, int hookY) {}
    private static final Map<String, Sprite> SPRITES = load();

    private FishSprites() {}

    private static Map<String, Sprite> load() {
        BufferedImage sheet;
        try {
            sheet = FishingAssets.loadImage("pesca/specie.png");
        } catch (IOException error) {
            throw new UncheckedIOException("Impossibile caricare gli sprite di pesca", error);
        }
        if (sheet.getWidth() != 4 * CELL_W || sheet.getHeight() != 4 * CELL_H) {
            throw new IllegalStateException("Formato non valido per pesca/specie.png");
        }

        // Il nome identifica lo sprite anche se cambia l'ordine delle catture nel Fishdex.
        Map<String, Sprite> sprites = new HashMap<>();
        add(sprites, sheet, "Pesce lanterna",      0, 0, 101, 161);
        add(sprites, sheet, "Ghiozzo di nebbia",   1, 0,  55, 159);
        add(sprites, sheet, "Anguilla velata",     2, 0,  27, 154);
        add(sprites, sheet, "Sogliola di bruma",   3, 0,  46, 155);

        add(sprites, sheet, "Persico di cobalto", 0, 1,  41, 154);
        add(sprites, sheet, "Balestra corallino", 1, 1,  53, 150);
        add(sprites, sheet, "Sarago di cristallo",2, 1,  42, 150);
        add(sprites, sheet, "Cavalluccio indaco", 3, 1, 103,  80);

        add(sprites, sheet, "Razza fluorescente", 0, 2,  76, 130);
        add(sprites, sheet, "Triglia aurora",     1, 2,  24, 127);
        add(sprites, sheet, "Murena al neon",     2, 2,  85, 104);
        add(sprites, sheet, "Ago di luce",        3, 2,   9, 125);

        add(sprites, sheet, "Abissale blu",       0, 3,  51, 120);
        add(sprites, sheet, "Drago pelagico",     1, 3,  24, 125);
        add(sprites, sheet, "Chimera di vetro",   2, 3,  30, 151);
        add(sprites, sheet, "Vipera degli abissi",3, 3,  31, 100);
        return Map.copyOf(sprites);
    }

    private static void add(Map<String, Sprite> sprites, BufferedImage sheet, String name,
                            int column, int row, int mouthX, int mouthY) {
        BufferedImage cell = sheet.getSubimage(column * CELL_W, row * CELL_H, CELL_W, CELL_H);
        sprites.put(name, new Sprite(render(cell, DEX_W, DEX_H), render(cell, LINE_W, LINE_H),
                mouthX * LINE_W / CELL_W, mouthY * LINE_H / CELL_H));
    }

    // Campionamento al centro del pixel e trasparenza binaria sulla griglia logica 480 x 270.
    // Le due dimensioni sono calcolate una volta sola, mai nel ciclo di animazione.
    static BufferedImage render(BufferedImage source, int width, int height) {
        BufferedImage sprite = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = source.getRGB((2 * x + 1) * source.getWidth() / (2 * width),
                        (2 * y + 1) * source.getHeight() / (2 * height));
                if ((pixel >>> 24) >= 128) sprite.setRGB(x, y, pixel | 0xFF000000);
            }
        }
        return sprite;
    }

    private static Sprite sprite(String name) {
        Sprite sprite = SPRITES.get(name);
        if (sprite == null) throw new IllegalArgumentException("Sprite mancante per " + name);
        return sprite;
    }

    public static void drawOnLine(Graphics2D g, String name, int x, int y) {
        Sprite fish = sprite(name);
        g.drawImage(fish.line(), x - fish.hookX(), y - fish.hookY(), null);
    }

    public static void drawInDex(Graphics2D g, String name, int centerX, int centerY) {
        g.drawImage(sprite(name).dex(), centerX - DEX_W / 2, centerY - DEX_H / 2, null);
    }
}
