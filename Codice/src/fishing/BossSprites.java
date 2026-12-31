package fishing;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.Map;
import partita.Boss;

/** Un foglio 2 x 2, un boss per mare (US-14). Si carica alla prima sfida, non all'avvio della pesca. */
public final class BossSprites {
    public static final int WIDTH = 120;
    public static final int HEIGHT = 80;
    private static final int SHADOW = 0x9608294F;

    // I boss guardano a sinistra. Le coordinate della bocca sono sulla griglia 120 x 80.
    private record Sprite(BufferedImage image, BufferedImage shadow, int hookX, int hookY) {}
    private static final Map<Boss, Sprite> SPRITES = load();

    private BossSprites() {}

    private static Map<Boss, Sprite> load() {
        BufferedImage sheet;
        try {
            sheet = FishingAssets.loadImage("pesca/boss.png");
        } catch (IOException error) {
            throw new UncheckedIOException("Impossibile caricare gli sprite dei boss", error);
        }
        // Va bene anche un foglio piu' grande, con le stesse proporzioni.
        if (sheet.getWidth() < 2 * WIDTH || sheet.getWidth() * HEIGHT != sheet.getHeight() * WIDTH) {
            throw new IllegalStateException("Formato non valido per pesca/boss.png");
        }

        Map<Boss, Sprite> sprites = new EnumMap<>(Boss.class);
        add(sprites, sheet, Boss.SILURO_DELLE_NEBBIE, 0, 0, 4, 48);
        add(sprites, sheet, Boss.SQUALO_DI_COBALTO,   1, 0, 12, 47);
        add(sprites, sheet, Boss.CELACANTO_AL_NEON,   0, 1, 5, 47);
        add(sprites, sheet, Boss.LEVIATANO_ABISSALE,  1, 1, 10, 49);
        return sprites;
    }

    private static void add(Map<Boss, Sprite> sprites, BufferedImage sheet, Boss boss,
                            int column, int row, int mouthX, int mouthY) {
        int width = sheet.getWidth() / 2;
        int height = sheet.getHeight() / 2;
        BufferedImage image = FishSprites.render(
                sheet.getSubimage(column * width, row * height, width, height), WIDTH, HEIGHT);
        sprites.put(boss, new Sprite(image, shadowOf(image), mouthX, mouthY));
    }

    private static BufferedImage shadowOf(BufferedImage image) {
        BufferedImage shadow = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (image.getRGB(x, y) != 0) shadow.setRGB(x, y, SHADOW);
            }
        }
        return shadow;
    }

    /** Il boss catturato, con la bocca nel punto indicato. */
    public static void drawOnLine(Graphics2D g, Boss boss, int x, int y) {
        Sprite sprite = SPRITES.get(boss);
        g.drawImage(sprite.image(), x - sprite.hookX(), y - sprite.hookY(), null);
    }

    /**
     * La sagoma sott'acqua, centrata nel punto indicato.
     *
     * @param side verso del nuoto, da -1 (sinistra) a 1 (destra); in mezzo il boss si sta girando
     */
    public static void drawShadow(Graphics2D g, Boss boss, double x, double y, double side) {
        if (Math.abs(side) < .05) return; // Di fronte la sagoma e' troppo sottile.
        Graphics2D water = (Graphics2D) g.create();
        water.translate(Math.round(x), Math.round(y));
        water.scale(-side, 1);
        water.drawImage(SPRITES.get(boss).shadow(), -WIDTH / 2, -HEIGHT / 2, null);
        water.dispose();
    }
}
