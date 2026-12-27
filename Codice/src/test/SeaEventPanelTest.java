package test;

import facade.GameFacade;
import fishing.CalmSea;
import fishing.FishingMinigame;
import fishing.FishingPanel;
import fishing.SeaEventGenerator;
import fishing.SuddenTide;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
<<<<<<< HEAD
=======
import menu.PauseMenu;
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652

public class SeaEventPanelTest extends TestCase {
    private static final int GREEN = 0x6EFBAE;
    private final BufferedImage screen = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
    private FakeGameClock clock;
    private FakePercent percent;
    private FishingPanel panel;

    @Override protected void setUp() throws Exception {
        GameFacade.resetInstance();
        GameFacade facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        clock = new FakeGameClock();
        percent = new FakePercent(0);
        SwingUtilities.invokeAndWait(() -> {
<<<<<<< HEAD
            panel = new FishingPanel(facade, clock, () -> 1500,
=======
            panel = new FishingPanel(facade, clock, () -> 1500, new PauseMenu(),
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
                    new SeaEventGenerator(percent));
            panel.setSize(480, 270);
        });
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private void drawAfter(long ms) {
        clock.advance(ms);
        Graphics2D g = screen.createGraphics();
        panel.paint(g);
        g.dispose();
    }

    public void testDrawnTargetMatchesHitArea() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FishingMinigame game = panel.getMinigame();
            panel.onLeftPress();
            drawAfter(1000);
            panel.onLeftPress();
            drawAfter(750);
            assertTrue(game.isStriking());
            assertTrue(game.seaEvent() instanceof SuddenTide);
            assertEquals(84, game.targetWidth());
            for (int x = 0; x < 300; x++) {
                if (Math.abs(x - game.markerPosition()) <= 2) continue; // La linea copre la barra.
                boolean green = x >= game.targetStart() && x < game.targetStart() + game.targetWidth();
                assertEquals("Pixel " + x, green, (screen.getRGB(90 + x, 227) & 0xFFFFFF) == GREEN);
            }
        });
    }

    public void testMessageAppearsOnlyDuringEvent() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            drawAfter(0);
            int calm = plaques();
            panel.onLeftPress();
            drawAfter(0);
            assertTrue(panel.getMinigame().seaEvent() instanceof SuddenTide);
            assertTrue(plaques() > calm);
        });
    }

    // Pixel del bordo delle targhette, nella fascia sotto il nome della zona.
    private int plaques() {
        int count = 0;
        for (int y = 35; y < 58; y++) {
            for (int x = 10; x < 230; x++) {
                if ((screen.getRGB(x, y) & 0xFFFFFF) == 0xFFCD67) count++;
            }
        }
        return count;
    }

    public void testPanelWithoutGeneratorSeaIsCalm() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
<<<<<<< HEAD
            FishingPanel calm = new FishingPanel(GameFacade.getInstance(), clock, () -> 1500);
=======
            FishingPanel calm = new FishingPanel(GameFacade.getInstance(), clock, () -> 1500, new PauseMenu());
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
            FishingMinigame game = calm.getMinigame();
            for (int cast = 0; cast < 20; cast++) {
                calm.onLeftPress(); // Lancia.
                assertTrue(game.isCasting());
                assertTrue(game.seaEvent() instanceof CalmSea);
                calm.onLeftPress(); // Ferma la barra.
                calm.onLeftPress(); // Tira troppo presto.
            }
        });
    }
}
