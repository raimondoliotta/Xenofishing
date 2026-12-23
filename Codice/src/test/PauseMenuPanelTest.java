package test;

import facade.GameFacade;
import fishing.FishingMinigame;
import fishing.FishingPanel;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import menu.MainMenu;
import menu.PauseKeys;
import menu.PauseMenu;

/** Story #18: tasti fissi e pulsante fisso del menu di pausa durante la pesca. */
public class PauseMenuPanelTest extends TestCase {
    private final BufferedImage screen = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
    private final FakeGameClock clock = new FakeGameClock();
    private FishingPanel panel;
    private FishingMinigame game;
    private PauseMenu pause;
    private boolean pauseScreenShown;

    @Override protected void setUp() throws Exception {
        GameFacade.resetInstance();
        GameFacade facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        pauseScreenShown = false;
        MainMenu menu = new MainMenu() {
            @Override public void showPauseMenu() { pauseScreenShown = true; }
            @Override public void hidePauseMenu() { pauseScreenShown = false; }
            // Come il MainMenu vero: il Fishdex e' quello della pesca.
            @Override public void showFishdex() { panel.openFishdex(); }
        };
        pause = menu.getPauseMenu();
        SwingUtilities.invokeAndWait(() -> {
            panel = new FishingPanel(facade, clock, () -> 1500, pause);
            panel.setSize(480, 270);
            game = panel.getMinigame();
        });
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private void pressPauseKey() {
        panel.getActionMap().get(PauseKeys.PRESS).actionPerformed(null);
    }

    private void releasePauseKey() {
        panel.getActionMap().get(PauseKeys.RELEASE).actionPerformed(null);
    }

    private void fishdexKey() {
        panel.getActionMap().get("fishdex").actionPerformed(null);
    }

    private int[] pixels() {
        BufferedImage image = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
        return image.getRGB(0, 0, 480, 270, null, 0, 480);
    }

    private void drawAfter(long time) {
        clock.advance(time);
        Graphics2D g = screen.createGraphics();
        panel.paint(g);
        g.dispose();
    }

    private void mouse(int action, int x, int y) {
        panel.dispatchEvent(new MouseEvent(panel, action, clock.nowMs(), 0, x, y, 1, false,
                MouseEvent.BUTTON1));
    }

    private void click(int x, int y) {
        mouse(MouseEvent.MOUSE_PRESSED, x, y);
        mouse(MouseEvent.MOUSE_RELEASED, x, y);
    }

    public void testPAndEscAreFixedPauseKeys() {
        InputMap keys = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        for (String key : new String[] {"P", "ESCAPE"}) {
            assertEquals(PauseKeys.PRESS, keys.get(KeyStroke.getKeyStroke("pressed " + key)));
            assertEquals(PauseKeys.RELEASE, keys.get(KeyStroke.getKeyStroke("released " + key)));
        }
    }

    public void testPauseKeyOpensPauseScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            pressPauseKey();
            assertTrue(pause.isOpen());
            assertTrue(game.isPaused());
            assertTrue(pauseScreenShown);
            releasePauseKey();
            pressPauseKey();
            assertFalse(pause.isOpen());
            assertFalse(game.isPaused());
            assertFalse(pauseScreenShown);
        });
    }

    public void testHudButtonOpensPauseScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            click(420, 20); // targhetta "P PAUSA", sempre in alto a destra
            assertTrue(pause.isOpen());
            assertTrue(game.isPaused());
            assertTrue(pauseScreenShown);
        });
    }

    public void testPauseKeyIgnoredWhileMapOpen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.getActionMap().get("map").actionPerformed(null);
            pressPauseKey();
            assertFalse(pause.isOpen());
            releasePauseKey();
            panel.getActionMap().get("map").actionPerformed(null);
            assertFalse(game.isPaused());
            pressPauseKey();
            assertTrue(pause.isOpen());
        });
    }

    public void testFocusLostOpensPauseScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.onFocusLost();
            assertTrue(pause.isOpen());
            assertTrue(game.isPaused());
            assertTrue(pauseScreenShown);
        });
    }

    public void testFishdexButtonOpensFishingFishdex() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GameFacade.getInstance().giveFishdex();
            int[] sea = pixels();
            pressPauseKey();
            releasePauseKey();
            pause.getFishdexButton().click();
            assertFalse(pause.isOpen());
            assertFalse(pauseScreenShown);
            assertTrue("il Fishdex tiene ferma la pesca", game.isPaused());
            assertFalse("si vede il Fishdex", Arrays.equals(sea, pixels()));

            fishdexKey(); // F lo chiude, come quando lo si apre durante la pesca
            assertFalse("chiudendo il Fishdex si torna a pescare", game.isPaused());
            assertTrue(Arrays.equals(sea, pixels()));
            pressPauseKey();
            assertTrue("la pausa si riapre con un solo P", pause.isOpen());
        });
    }

    public void testPauseKeyIgnoredWhileFishdexOpen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GameFacade.getInstance().giveFishdex();
            fishdexKey();
            pressPauseKey();
            releasePauseKey();
            click(420, 20); // dove c'era la targhetta "P PAUSA", ora coperta dal Fishdex
            assertFalse(pause.isOpen());
            assertFalse(pauseScreenShown);
            assertTrue(game.isPaused());
            fishdexKey();
            assertFalse(game.isPaused());
        });
    }

    public void testFocusLostKeepsFishdexOpen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GameFacade.getInstance().giveFishdex();
            fishdexKey();
            panel.onFocusLost();
            assertFalse("il menu di pausa non copre il Fishdex", pause.isOpen());
            assertFalse(pauseScreenShown);
            assertTrue(game.isPaused());
            fishdexKey();
            assertFalse(game.isPaused());
        });
    }

    public void testTimeFrozenWhilePaused() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // Lancio, attesa del morso e 400 ms di cattura, come in FishingPanelTest.
            click(320, 180);
            drawAfter(1000);
            click(320, 180);
            drawAfter(1500);
            assertTrue(game.isStriking());
            drawAfter(400);

            pressPauseKey();
            releasePauseKey();
            clock.advance(5000);
            pause.getContinueButton().click();

            assertEquals(2800L, game.remainingMs());
            assertEquals(0, game.attempts());
        });
    }
}
