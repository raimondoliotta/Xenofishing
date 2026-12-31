package test;

import fishing.BossSprites;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import junit.framework.TestCase;
import partita.Boss;

/** Story #14: ogni boss ha il suo sprite, appeso alla lenza, e la sua ombra sott'acqua. */
public class BossSpritesTest extends TestCase {

    private static final int W = 2 * BossSprites.WIDTH;
    private static final int H = 2 * BossSprites.HEIGHT;

    private interface Drawing {
        void draw(Graphics2D g);
    }

    private static BufferedImage image(Drawing drawing) {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        drawing.draw(g);
        g.dispose();
        return img;
    }

    private static int[] pixels(BufferedImage img) {
        return img.getRGB(0, 0, W, H, null, 0, W);
    }

    private static long opaque(int[] pixels) {
        return Arrays.stream(pixels).filter(pixel -> pixel != 0).count();
    }

    public void testEveryBossHasItsOwnSpriteAttachedToTheLine() {
        Set<Integer> images = new HashSet<>();
        for (Boss boss : Boss.values()) {
            BufferedImage img = image(g -> BossSprites.drawOnLine(g, boss, W / 4, H / 2));
            int[] pixels = pixels(img);
            for (int pixel : pixels) assertTrue(pixel >>> 24 == 0 || pixel >>> 24 == 255);
            assertTrue("molto piu' grande di un pesce normale", opaque(pixels) > 60 * 40);
            assertTrue(boss.getDisplayName(), images.add(Arrays.hashCode(pixels)));
            boolean attached = false;
            for (int y = H / 2 - 2; y <= H / 2 + 2; y++) {
                for (int x = W / 4 - 2; x <= W / 4 + 2; x++) attached |= img.getRGB(x, y) != 0;
            }
            assertTrue("Lenza staccata da " + boss.getDisplayName(), attached);
        }
        assertEquals(Boss.values().length, images.size());
    }

    public void testShadowHasTheShapeOfTheBossAndTurns() {
        for (Boss boss : Boss.values()) {
            int[] sprite = pixels(image(g -> BossSprites.drawOnLine(g, boss, W / 4, H / 2)));
            BufferedImage left = image(g -> BossSprites.drawShadow(g, boss, W / 2, H / 2, -1));
            BufferedImage right = image(g -> BossSprites.drawShadow(g, boss, W / 2, H / 2, 1));
            assertEquals(opaque(sprite), opaque(pixels(left)));
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) assertEquals(left.getRGB(x, y), right.getRGB(W - 1 - x, y));
            }
            assertEquals("di fronte non si vede", 0,
                    opaque(pixels(image(g -> BossSprites.drawShadow(g, boss, W / 2, H / 2, 0)))));
        }
    }
}
