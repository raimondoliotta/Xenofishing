package test;

import facade.GameFacade;
import fishing.FishingMinigame;
import fishing.FishingPanel;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import partita.Zone;

public class TravelMapTest extends TestCase {
    private final FakeGameClock clock = new FakeGameClock();
    private GameFacade facade;
    private FishingPanel panel;
    private FishingMinigame first;

    @Override protected void setUp() throws Exception {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        facade.giveFishdex();
        facade.getCurrentGame().setLevel(1);
        SwingUtilities.invokeAndWait(() -> {
            panel = new FishingPanel(facade, clock, () -> 1000);
            panel.setSize(480, 270);
            first = panel.getMinigame();
        });
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private void map() { panel.getActionMap().get("map").actionPerformed(null); }

    private void click(int x, int y) {
        for (int type : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            panel.dispatchEvent(new MouseEvent(panel, type, 0, 0, x, y, 1, false, MouseEvent.BUTTON1));
        }
    }

    private BufferedImage draw() {
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try { panel.paint(g); } finally { g.dispose(); }
        return image;
    }

    public void testClickDoesNotCast() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            click(340, 20);
            draw();
            click(360, 40);
            assertEquals(Zone.BARRIERA_DI_COBALTO, facade.getCurrentGame().getZone());
            FishingMinigame next = panel.getMinigame();
            assertNotSame(first, next);
            assertTrue(next.canCast());
            assertNull(next.species());
            draw();
            click(310, 170);
            assertTrue(next.isCasting());
        });
    }

    public void testResizeMarkerAndBadge() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.enablePracticeZones();
            panel.setSize(1440, 810);
            map();
            draw();
            click(166 * 3, 198 * 3);
            assertEquals(Zone.OCEANO_FLUORESCENTE, facade.getCurrentGame().getZone());
            map();
            click(387 * 3, 200 * 3);
            assertEquals(Zone.GRANDE_GOLA_BLU, facade.getCurrentGame().getZone());
            map();
            click(190 * 3, 100 * 3);
            assertEquals(Zone.FOSSA_DELLE_NEBBIE, facade.getCurrentGame().getZone());
            assertTrue(panel.getMinigame().canCast());
        });
    }

    public void testLockedCurrentAndEmptyClicksKeepMapOpen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            map();
            click(104, 182);
            click(102, 41);
            click(240, 30); // Spazio libero sopra la bussola.
            assertSame(first, panel.getMinigame());
            assertEquals(Zone.FOSSA_DELLE_NEBBIE, facade.getCurrentGame().getZone());
            assertTrue(first.isPaused());
            click(240, 235);
            assertTrue(first.canCast());
        });
    }

    public void testPauseBeforeMap() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            facade.pauseGame();
            map();
            click(297, 93);
            assertSame(first, panel.getMinigame());
            map();
            assertTrue(first.isPaused());
            facade.resumeGame();
            assertTrue(first.canCast());
        });
    }

    public void testActiveCastIsReadOnly() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.onLeftPress();
            clock.advance(250);
            int marker = first.markerPosition();
            map();
            clock.advance(4000);
            click(360, 40);
            assertSame(first, panel.getMinigame());
            map();
            assertTrue(first.isCasting());
            assertEquals(marker, first.markerPosition());
            panel.onLeftPress();
            map();
            clock.advance(4000);
            click(360, 40);
            map();
            assertSame(first, panel.getMinigame());
            clock.advance(1000);
            draw();
            assertTrue(first.isStriking());
            long remaining = first.remainingMs();
            map();
            clock.advance(6000);
            click(297, 93);
            click(240, 235);
            assertSame(first, panel.getMinigame());
            assertEquals(remaining, first.remainingMs());
            assertEquals(0, first.attempts());
        });
    }

    public void testCompassAndBoatReturnToPreviousSea() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            facade.registerCatch("Pesce lanterna");
            map();
            click(360, 40);
            FishingMinigame barrier = panel.getMinigame();
            map();
            click(240, 135);
            draw();
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            assertEquals(Zone.BARRIERA_DI_COBALTO, facade.getDockedFrom());
            assertNull(panel.getMinigame());
            assertFalse(facade.isPaused());
            click(180, 90);
            panel.onLeftPress();
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            click(420, 220);
            click(297, 93);
            draw();
            assertEquals(Zone.BARRIERA_DI_COBALTO, facade.getCurrentGame().getZone());
            assertNotSame(barrier, panel.getMinigame());
            assertTrue(panel.getMinigame().canCast());
            assertNull(facade.getDockedFrom());
            assertTrue(facade.getCurrentGame().getFishdex().isCaught("Pesce lanterna"));
        });
    }

    public void testBaseLabelAndMapRespectCampaignLocks() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            facade.getCurrentGame().setLevel(0);
            map();
            click(237, 180);
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            click(420, 220);
            draw();
            click(297, 93);
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            click(240, 235);
            assertFalse(facade.isPaused());
            assertNull(panel.getMinigame());
            map();
            click(190, 100);
            assertEquals(Zone.FOSSA_DELLE_NEBBIE, facade.getCurrentGame().getZone());
            assertTrue(panel.getMinigame().canCast());
        });
    }

    public void testSmallTopButtonsAndPracticeAfterResize() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.enablePracticeZones();
            panel.setSize(1440, 810);
            map();
            click(237 * 3, 136 * 3);
            draw();
            click(375 * 3, 15 * 3); // Fishdex in alto a destra.
            draw();
            assertTrue(facade.isPaused());
            click(240 * 3, 240 * 3);
            assertFalse(facade.isPaused());
            click(445 * 3, 15 * 3);
            assertTrue(facade.isPaused());
            click(420 * 3, 220 * 3);
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            click(445 * 3, 15 * 3);
            assertFalse(facade.isPaused());
            map();
            click(267 * 3, 205 * 3);
            assertEquals(Zone.GRANDE_GOLA_BLU, facade.getCurrentGame().getZone());
            assertEquals(520L, panel.getMinigame().strikeSweepMs());
            map();
            click(237 * 3, 136 * 3);
            panel.getActionMap().get("zone3").actionPerformed(null);
            assertEquals(Zone.OCEANO_FLUORESCENTE, facade.getCurrentGame().getZone());
        });
    }

    public void testCompassCannotInterruptFishing() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.onLeftPress();
            clock.advance(340);
            int marker = first.markerPosition();
            map();
            clock.advance(5000);
            click(237, 136);
            assertSame(first, panel.getMinigame());
            assertTrue(first.isPaused());
            map();
            assertEquals(marker, first.markerPosition());
            assertTrue(first.isCasting());
            assertEquals(Zone.FOSSA_DELLE_NEBBIE, facade.getCurrentGame().getZone());
        });
    }

    public void testMooredBoatReopensMapWithoutSailing() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            map();
            click(237, 136);
            panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_MOVED, 0, 0, 420, 220, 0, false));
            draw();
            click(420, 220); // Scafo della barca del menu.
            draw();
            assertTrue(facade.isPaused());
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            assertNull(panel.getMinigame());
            click(360, 40);
            assertEquals(Zone.BARRIERA_DI_COBALTO, facade.getCurrentGame().getZone());
            assertTrue(panel.getMinigame().canCast());
        });
    }

    public void testBoatAtScaledSizeAndReturnToPier() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.setSize(1280, 720);
            map();
            click(640, 360);
            click(433 * 1280 / 480, 216 * 720 / 270);
            assertTrue(facade.isPaused());
            click(240 * 1280 / 480, 238 * 720 / 270);
            assertFalse(facade.isPaused());
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            click(420 * 1280 / 480, 222 * 720 / 270);
            click(190 * 1280 / 480, 100 * 720 / 270);
            assertEquals(Zone.FOSSA_DELLE_NEBBIE, facade.getCurrentGame().getZone());
            assertTrue(panel.getMinigame().canCast());
        });
    }

    public void testMooredBoatIgnoresWaterAndPause() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            map();
            click(237, 136);
            click(376, 213); // Acqua fra il pontile e la barca.
            assertFalse(facade.isPaused());
            click(445, 15);
            assertTrue(facade.isPaused());
            click(420, 220);
            click(445, 15);
            assertFalse(facade.isPaused());
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            click(421, 188); // Indicatore sopra la barca.
            assertTrue(facade.isPaused());
            map();
            assertFalse(facade.isPaused());
        });
    }

    public void testOldBaseControlsLeaveThePierUntouched() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            map();
            click(237, 136);
            // Vecchi pulsanti in basso, cartello e barca della schermata precedente.
            for (int[] point : new int[][]{{90,233}, {200,233}, {300,233}, {375,233}, {380,60}, {410,140}}) {
                click(point[0], point[1]);
                assertFalse(facade.isPaused());
                assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
                assertNull(panel.getMinigame());
            }
        });
    }

    public void testMenuBackgroundIsVisibleOnArrivalAndAnimated() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            map();
            click(237, 136);
            BufferedImage firstFrame = draw();
            assertEquals(0x1e144a, firstFrame.getRGB(5, 5) & 0xFFFFFF);
            assertTrue("Il pontile deve restare visibile", (firstFrame.getRGB(26, 225) >> 16 & 255)
                    > (firstFrame.getRGB(26, 225) & 255));
            int[] water = firstFrame.getRGB(370, 152, 108, 104, null, 0, 108);
            clock.advance(200);
            panel.onFrame();
            int[] later = draw().getRGB(370, 152, 108, 104, null, 0, 108);
            assertFalse(java.util.Arrays.equals(water, later));
            click(445, 15);
            BufferedImage paused = draw();
            clock.advance(600);
            panel.onFrame();
            assertTrue(java.util.Arrays.equals(paused.getRGB(370, 152, 108, 104, null, 0, 108),
                    draw().getRGB(370, 152, 108, 104, null, 0, 108)));
        });
    }

    public void testFishdexButtonReturnsToBaseWithoutOpeningMap() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            map();
            click(237, 136);
            panel.setSize(1280, 720);
            click(1000, 40);
            assertTrue(facade.isPaused());
            panel.getActionMap().get("fishdex").actionPerformed(null);
            assertFalse(facade.isPaused());
            assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
            click(1184, 40);
            assertTrue(facade.isPaused());
            click(1184, 40);
            assertFalse(facade.isPaused());
        });
    }
}
