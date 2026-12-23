package test;

import facade.GameFacade;
import fishing.FishingPanel;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;

/** Apertura del Fishdex durante la pesca: tasto F, pulsante e schede delle zone. */
public class FishdexPanelTest extends TestCase {
    private GameFacade facade;
    private FishingPanel panel;

    @Override protected void setUp() throws Exception {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        SwingUtilities.invokeAndWait(() -> {
            panel = new FishingPanel(facade, new FakeGameClock(), () -> 1500);
            panel.setSize(480, 270);
        });
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private void key(String action) { panel.getActionMap().get(action).actionPerformed(null); }

    private void click(int x, int y) {
        for (int id : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            panel.dispatchEvent(new MouseEvent(panel, id, 0, 0, x, y, 1, false, MouseEvent.BUTTON1));
        }
    }

    private int[] draw() {
        BufferedImage screen = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = screen.createGraphics();
        panel.paint(g);
        g.dispose();
        return screen.getRGB(0, 0, 480, 270, null, 0, 480);
    }

    public void testKeyDoesNothingBeforeVenny() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            int[] sea = draw();
            key("fishdex");
            assertFalse(facade.isPaused());
            assertTrue(Arrays.equals(sea, draw()));
        });
    }

    public void testFishdexPausesFishingAndCloses() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            facade.giveFishdex();
            int[] sea = draw();
            click(425, 45);
            assertTrue(facade.isPaused());
            int[] first = draw();
            assertFalse(Arrays.equals(sea, first));
            click(180, 52); // Scheda della Barriera di Cobalto.
            assertFalse(Arrays.equals(first, draw()));
            key("map");
            key("pause");
            assertTrue("mappa e pausa sono ignorate", facade.isPaused());
            click(240, 246);
            assertFalse(facade.isPaused());
            assertTrue("il clic di chiusura non lancia", panel.getMinigame().canCast());
            assertTrue(Arrays.equals(sea, draw()));
        });
    }

    public void testFishdexRespectsExistingPause() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            facade.giveFishdex();
            key("pause");
            key("fishdex");
            key("fishdex");
            assertTrue(facade.isPaused());
        });
    }
}
