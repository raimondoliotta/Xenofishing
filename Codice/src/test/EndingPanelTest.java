package test;

import facade.GameFacade;
import finale.Ending;
import finale.EndingPanel;
import fishing.FishingPanel;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import menu.MainMenu;
import menu.VennyListener;
import partita.SpeciesCatalog;
import partita.Zone;

/** Story #17: Venny alla Palafitta e schermata del finale. */
public class EndingPanelTest extends TestCase {

    private GameFacade facade;
    private FishingPanel panel;
    private Ending shown;
    private boolean mainMenuShown;

    @Override
    protected void setUp() throws Exception {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        facade.giveFishdex();
        shown = null;
        mainMenuShown = false;
        MainMenu menu = new MainMenu() {
            @Override public void showEnding(Ending ending) { shown = ending; }
            @Override public void showMainMenu() { mainMenuShown = true; }
        };
        SwingUtilities.invokeAndWait(() -> {
            panel = new FishingPanel(facade, new FakeGameClock(), () -> 1000);
            panel.setSize(480, 270);
            panel.getVennyButton().subscribe(new VennyListener(menu));
        });
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    private static void click(JPanel target, int x, int y) {
        for (int type : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            target.dispatchEvent(new MouseEvent(target, type, 0, 0, x, y, 1, false, MouseEvent.BUTTON1));
        }
    }

    private static void draw(JPanel target) {
        BufferedImage image = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try { target.paint(g); } finally { g.dispose(); }
    }

    private void dock() {
        panel.getActionMap().get("map").actionPerformed(null);
        click(panel, 237, 136);
        assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
        draw(panel);
    }

    private void completeFishdex() {
        for (Zone zone : FishingFixtures.ZONES) {
            for (String species : SpeciesCatalog.forZone(zone)) facade.registerCatch(species);
        }
    }

    public void testVennyDoesNothingWithIncompleteFishdex() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            dock();
            click(panel, 150, 150);
            assertNull(shown);
        });
    }

    public void testVennyDoesNothingWhilePaused() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            completeFishdex();
            dock();
            facade.pauseGame();
            click(panel, 150, 150);
            assertNull(shown);
        });
    }

    public void testVennyStartsEndingAndEndReturnsToMenu() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            completeFishdex();
            dock();
            click(panel, 150, 150);
            assertNotNull(shown);
            EndingPanel ending = new EndingPanel(shown);
            ending.setSize(480, 270);
            for (int i = 0; i < 50 && !shown.isFinished(); i++) {
                assertFalse(mainMenuShown);
                draw(ending);
                click(ending, 240, 135);
            }
            assertTrue(shown.isFinished());
            assertTrue(mainMenuShown);
            assertTrue(facade.getCurrentGame().isRocketAssembled());
        });
    }
}
