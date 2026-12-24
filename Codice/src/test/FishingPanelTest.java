package test;

import facade.GameFacade;
import fishing.CastQuality;
import fishing.FishingMinigame;
import fishing.FishingPanel;
import fishing.FishingResult;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import menu.MainMenu;
import partita.Zone;

public class FishingPanelTest extends TestCase {
    private final BufferedImage screen = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
    private final FakeGameClock clock = new FakeGameClock();
    private FishingPanel panel;
    private FishingMinigame game;

    @Override protected void setUp() throws Exception {
        GameFacade.resetInstance();
        GameFacade facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        SwingUtilities.invokeAndWait(() -> {
            panel = new FishingPanel(facade, clock, () -> 1500);
            panel.setSize(480, 270);
            game = panel.getMinigame();
        });
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private void draw() {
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

    private int trackColor(int x) {
        return screen.getRGB(x, 227) & 0xFFFFFF;
    }

    private void drawAfter(long time) {
        clock.advance(time);
        draw();
    }

    private void bite() {
        click(320, 180);
        drawAfter(1000);
        click(320, 180);
        drawAfter(1500);
        assertTrue(game.isStriking());
    }

    private void tryCatch(boolean hit) {
        for (int i = 0; i < 40; i++) {
            drawAfter(40);
            int offset = game.markerPosition() - game.targetStart();
            if (hit == (offset >= 0 && offset < game.quality().targetWidth())) {
                // Il punto del clic sullo schermo non deve decidere la cattura.
                click(90 + game.targetStart() + 8, 227);
                draw();
                return;
            }
        }
        fail("La linea non ha attraversato la barra");
    }

    public void testCastBarThenWaitThenCatchBar() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(Zone.FOSSA_DELLE_NEBBIE, GameFacade.getInstance().getCurrentGame().getZone());
            click(320, 180);
            drawAfter(800);
            assertEquals(0xFF7F72, trackColor(120));
            assertEquals(0xFFCD67, trackColor(240));
            assertEquals(0x6EFBAE, trackColor(325));
            assertEquals(0xFFFFFF, trackColor(340));
            click(320, 180);
            assertEquals(CastQuality.OTTIMO, game.quality());
            drawAfter(1499);
            assertFalse(game.isStriking());
            assertFalse(trackColor(325) == 0x6EFBAE);
            drawAfter(1);
            int oldStart = game.targetStart();
            assertEquals(0x6EFBAE, trackColor(90 + oldStart));
            assertEquals(0xFF7F72, trackColor(90 + oldStart - 1));
            drawAfter(320);
            assertEquals(0xFFFFFF, trackColor(240));
            tryCatch(true);
            assertTrue(oldStart != game.targetStart());
            for (int x = 0; x < 300; x++) {
                if (Math.abs(x - game.markerPosition()) <= 2) continue; // La linea copre la barra.
                boolean green = x >= game.targetStart() && x < game.targetStart() + game.quality().targetWidth();
                assertEquals(green ? 0x6EFBAE : 0xFF7F72, trackColor(90 + x));
            }
            assertEquals(0x6EFBAE, screen.getRGB(196, 198) & 0xFFFFFF);
            tryCatch(false);
            assertEquals(0xFF7F72, screen.getRGB(215, 198) & 0xFFFFFF);
            tryCatch(true);
            tryCatch(false);
            assertEquals(2, game.hits());
            assertEquals(4, game.attempts());
            assertFalse(GameFacade.getInstance().getCurrentGame().getFishdex().isCaught(game.species()));
            tryCatch(true);
            assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
            assertTrue(GameFacade.getInstance().continueGame().getFishdex().isCaught(game.species()));
        });
    }

    private void checkClickAfterCatch(int x, int y) {
        draw();
        int[] ready = screen.getRGB(64, 206, 352, 51, null, 0, 352);
        bite();
        tryCatch(true);
        tryCatch(true);
        tryCatch(true);
        String species = game.species();
        assertTrue(game.isShowingCatch());
        click(x, y);
        drawAfter(10000);
        assertTrue(game.result().isEmpty());
        assertTrue(game.canCast());
        assertFalse(game.isCasting());
        assertTrue(java.util.Arrays.equals(ready, screen.getRGB(64, 206, 352, 51, null, 0, 352)));
        assertTrue(GameFacade.getInstance().getCurrentGame().getFishdex().isCaught(species));
        click(x, y);
        draw();
        assertTrue(game.isCasting());
        assertEquals(0, game.markerPosition());
    }

    public void testClickOnResultReturnsToReadyBeforeCasting() throws Exception {
        SwingUtilities.invokeAndWait(() -> checkClickAfterCatch(240, 230));
    }

    public void testClickOnSeaReturnsToReadyBeforeCasting() throws Exception {
        SwingUtilities.invokeAndWait(() -> checkClickAfterCatch(330, 165));
    }

    public void testHeldButtonDoesNotStopCast() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            mouse(MouseEvent.MOUSE_PRESSED, 300, 180);
            drawAfter(1500);
            mouse(MouseEvent.MOUSE_PRESSED, 300, 180);
            mouse(MouseEvent.MOUSE_RELEASED, 300, 180);
            assertTrue(game.isCasting());
            assertNull(game.quality());
        });
    }

    public void testMissOnRedAndRecast() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            bite();
            tryCatch(false);
            tryCatch(false);
            assertTrue(game.isStriking());
            tryCatch(false);
            assertEquals(FishingResult.MISSED, game.result().orElseThrow());
            click(240, 230);
            assertTrue(game.isCasting());
            assertTrue(game.result().isEmpty());
        });
    }

    public void testPauseButtonDoesNotPull() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            bite();
            drawAfter(400);
            click(420, 20);
            assertTrue(game.isPaused());
            clock.advance(5000);
            click(310, 170);
            click(420, 20);
            assertEquals(2800L, game.remainingMs());
            assertEquals(0, game.attempts());
            drawAfter(2800);
            assertEquals(1, game.attempts());
            drawAfter(3200);
            drawAfter(3200);
            assertEquals(FishingResult.TOO_LATE, game.result().orElseThrow());
        });
    }

    public void testClicksFollowPanelSize() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (int[] size : new int[][] {{2560, 1440}, {1280, 720}, {640, 360}}) {
                panel.setSize(size[0], size[1]);
                int x = 420 * size[0] / 480;
                int y = 20 * size[1] / 270;
                click(x, y); // targhetta "P PAUSA"
                assertTrue(size[0] + "x" + size[1], game.isPaused());
                click(x, y);
                assertFalse(size[0] + "x" + size[1], game.isPaused());
            }
        });
    }

    public void testLateClickOnFloatDoesNotRecast() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            bite();
            for (int i = 0; i < 3; i++) drawAfter(3200);
            click(330, 165);
            assertEquals(FishingResult.TOO_LATE, game.result().orElseThrow());
            click(240, 230);
            assertTrue(game.isCasting());
        });
    }

    public void testMapPreservesRemainingTimeAndConsumesCloseClick() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            bite();
            tryCatch(true);
            drawAfter(600);
            int start = game.targetStart();
            int marker = game.markerPosition();
            click(340, 20);
            draw();
            assertTrue(game.isPaused());
            clock.advance(9000);
            click(240, 235);
            assertFalse(game.isPaused());
            assertEquals(2600L, game.remainingMs());
            assertEquals(1, game.attempts());
            assertEquals(1, game.hits());
            assertEquals(start, game.targetStart());
            assertEquals(marker, game.markerPosition());
            assertTrue(game.result().isEmpty());
            tryCatch(true);
            tryCatch(true);
            assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
        });
    }

    public void testPauseFreezesLaunchMarker() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            click(300, 170);
            drawAfter(560);
            click(420, 20);
            drawAfter(7600);
            click(420, 20);
            draw();
            assertEquals(175, game.markerPosition());
            click(300, 170);
            assertEquals(CastQuality.BUONO, game.quality());
        });
    }

    public void testMapRespectsExistingPause() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            click(420, 20);
            panel.getActionMap().get("map").actionPerformed(null);
            draw();
            panel.getActionMap().get("map").actionPerformed(null);
            assertTrue(game.isPaused());
            click(420, 20);
            assertTrue(game.canCast());
        });
    }

    public void testIntroAndContinueOpenFishing() {
        GameFacade facade = GameFacade.getInstance();
        int[] opened = {0};
        MainMenu menu = new MainMenu() {
            @Override public boolean showOverwriteConfirm() { return true; }
            @Override public void showFishing() { opened[0]++; }
            @Override public void showIntro(intro.Intro intro) {
                intro.pressSkip();
                for (String line : intro.getDialoghi()) intro.pressEnter();
            }
        };
        menu.getNewGameButton().click();
        assertEquals(1, opened[0]);
        assertNotNull(facade.getCurrentGame());
        menu.getContinueButton().click();
        assertEquals(2, opened[0]);
    }
}
