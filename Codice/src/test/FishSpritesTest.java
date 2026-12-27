package test;

import facade.GameFacade;
import fishing.FishSprites;
import fishing.FishingMinigame;
import fishing.FishingPanel;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import partita.Fishdex;
import partita.Zone;

/** Gli sprite devono essere riconoscibili e restare associati alla specie estratta. */
public class FishSpritesTest extends TestCase {
    private final FakeGameClock clock = new FakeGameClock();
    private GameFacade facade;

    @Override protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        facade.giveFishdex();
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private BufferedImage sprite(String name, boolean onLine) {
        BufferedImage img = new BufferedImage(100, 86, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        if (onLine) FishSprites.drawOnLine(g, name, 32, 43);
        else FishSprites.drawInDex(g, name, 50, 43);
        g.dispose();
        return img;
    }

    public void testEverySpeciesHasTwoDistinctTransparentSprites() {
        Fishdex dex = facade.getCurrentGame().getFishdex();
        for (boolean onLine : new boolean[]{true, false}) {
            Set<Integer> images = new HashSet<>();
            for (String name : dex.getCaught().keySet()) {
                BufferedImage img = sprite(name, onLine);
                int[] pixels = img.getRGB(0, 0, 100, 86, null, 0, 100);
                int count = 0;
                for (int pixel : pixels) {
                    int alpha = pixel >>> 24;
                    assertTrue(alpha == 0 || alpha == 255);
                    if (alpha == 255) count++;
                }
                assertTrue(name, count > 100 && count < 84 * 56);
                assertTrue(name, images.add(Arrays.hashCode(pixels)));
                if (onLine) {
                    boolean attached = false;
                    for (int y = 41; y <= 45; y++) {
                        for (int x = 30; x <= 34; x++) attached |= img.getRGB(x, y) != 0;
                    }
                    assertTrue("Lenza staccata da " + name, attached);
                }
            }
            assertEquals(16, images.size());
        }
    }

    private BufferedImage screen(FishingPanel panel) {
        BufferedImage img = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        panel.paint(g);
        g.dispose();
        return img;
    }

    private void assertVisible(BufferedImage expected, BufferedImage screen, int x, int y) {
        for (int row = 0; row < expected.getHeight(); row++) {
            for (int col = 0; col < expected.getWidth(); col++) {
                int pixel = expected.getRGB(col, row);
                if (pixel != 0) assertEquals(pixel, screen.getRGB(x + col, y + row));
            }
        }
    }

    public void testOnlyDiscoveredSpeciesAppearInTheFishdex() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fishdex dex = facade.getCurrentGame().getFishdex();
            for (Zone z : FishingFixtures.ZONES) {
                facade.getCurrentGame().setZone(z);
                FishingPanel panel = new FishingPanel(facade, clock, () -> 0);
                panel.setSize(480, 270);
                panel.getActionMap().get("fishdex").actionPerformed(null);
                BufferedImage locked = screen(panel);
                var species = dex.getSection(z).getChildren();
                String last = species.get(3).getName();
                dex.registerCatch(last);
                BufferedImage first = screen(panel);
                assertVisible(sprite(last, false), first, 79 - 50, 129 - 43);
                assertFalse(Arrays.equals(locked.getRGB(28, 91, 103, 116, null, 0, 103),
                        first.getRGB(28, 91, 103, 116, null, 0, 103)));
                assertTrue(Arrays.equals(locked.getRGB(135, 91, 317, 116, null, 0, 317),
                        first.getRGB(135, 91, 317, 116, null, 0, 317)));
                for (var entry : species) dex.registerCatch(entry.getName());
                BufferedImage full = screen(panel);
                for (int i = 0; i < species.size(); i++) {
                    assertVisible(sprite(species.get(i).getName(), false), full, 29 + 107 * i, 86);
                }
                panel.getActionMap().get("fishdex").actionPerformed(null);
            }
        });
    }

    public void testLineShowsTheSpeciesRegisteredByTheMinigame() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Zone z : FishingFixtures.ZONES) {
                facade.getCurrentGame().setZone(z);
                FishingPanel panel = new FishingPanel(facade, clock, () -> 0);
                panel.setSize(480, 270);
                panel.onLeftPress();
                panel.onLeftPress();
                screen(panel);
                FishingMinigame game = panel.getMinigame();
                for (int hit = 0; hit < 3; hit++) {
                    for (int i = 0; i < 160; i++) {
                        clock.advance(10);
                        game.frame();
                        int dx = game.markerPosition() - game.targetStart();
                        if (dx >= 0 && dx < game.targetWidth()) {
                            panel.onLeftPress();
                            break;
                        }
                    }
                }
                assertTrue(game.isShowingCatch());
                assertTrue(facade.getCurrentGame().getFishdex().isCaught(game.species()));
                assertVisible(sprite(game.species(), true), screen(panel), 330 - 32, 163 - 43);
            }
        });
    }
}
