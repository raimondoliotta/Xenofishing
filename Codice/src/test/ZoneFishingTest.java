package test;

import facade.GameFacade;
import fishing.FishingMinigame;
import fishing.FishingPanel;
import fishing.FishingResult;
import fishing.FishingSession;
import fishing.NewSpeciesNotifier;
import fishing.SeaEventGenerator;
import fishing.SpeciesSelector;
import fishing.ZoneDifficulty;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import partita.Zone;

public class ZoneFishingTest extends TestCase {
    private final FakeGameClock clock = new FakeGameClock();
    private final FakeCatchListener listener = new FakeCatchListener();
    private final BufferedImage screen = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
    private FishingMinigame game;
    private GameFacade facade;
    private int draws;

    @Override protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        facade.giveFishdex();
        FishingSession session = new FishingSession(Zone.GRANDE_GOLA_BLU);
        SpeciesSelector selector = new SpeciesSelector(session.getZone(), new Random() {
            @Override public int nextInt(int bound) { return draws++ % bound; }
        });
        session.subscribe(listener);
        game = new FishingMinigame(session, clock, SeaEventGenerator.alwaysCalm(),
                ZoneDifficulty.GOLA_BLU, selector);
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private void bite() {
        game.cast(0);
        game.pull();
        game.frame();
        assertTrue(game.isStriking());
    }

    // Raggiunge il pixel richiesto entro un ciclo completo della barra.
    private void clickAt(int pixel) {
        long sweep = game.strikeSweepMs();
        for (int i = 0; i <= 2 * sweep; i++) {
            game.frame();
            if (game.markerPosition() == pixel) {
                game.pull();
                return;
            }
            clock.advance(1);
        }
        fail("Pixel irraggiungibile: " + pixel);
    }

    public void testOneDrawPerCast() {
        game.pause();
        game.cast(100);
        assertEquals(0, draws);
        game.resume();
        bite();
        assertEquals("Abissale blu", game.species());
        for (int i = 0; i < 3; i++) {
            game.cast(0);
            clickAt(game.targetStart());
            assertEquals(1, draws);
        }
        game.cast(0);
        assertEquals(1, draws);
        game.dismissCatch();
        assertEquals(1, draws);
        game.cast(100);
        assertEquals(2, draws);
        assertEquals("Drago pelagico", game.species());
    }

    public void testExplicitCastDoesNotDraw() {
        game.cast("Chimera di vetro", 0);
        game.cast(0);
        assertEquals(0, draws);
        assertEquals("Chimera di vetro", game.species());
        game.pull();
        game.frame();
        for (int i = 0; i < 3; i++) clickAt(game.targetStart());
        assertEquals(1, listener.getReceived().size());
        assertEquals("Chimera di vetro", listener.getReceived().get(0).getSpecies());
        assertEquals(0, draws);
    }

    public void testExplicitForeignFishRejectedBeforeCast() {
        try {
            game.cast("Pesce lanterna", 0);
            fail("Specie della Fossa in una sessione della Grande Gola Blu");
        } catch (IllegalArgumentException expected) { }
        assertTrue(game.canCast());
        assertNull(game.species());
        assertEquals(0, draws);
        assertTrue(listener.getReceived().isEmpty());
        game.cast(0);
        assertEquals(1, draws);
        assertEquals("Abissale blu", game.species());
    }

    public void testSelectorMustMatchTheFishingZone() {
        try {
            new FishingMinigame(new FishingSession(Zone.GRANDE_GOLA_BLU), clock,
                    SeaEventGenerator.alwaysCalm(), ZoneDifficulty.GOLA_BLU,
                    new SpeciesSelector(Zone.BARRIERA_DI_COBALTO, new Random(11)));
            fail("Selettore di una zona diversa");
        } catch (IllegalArgumentException expected) { }
    }

    public void testFacadeDoesNotRegisterForeignFish() {
        FishingSession session = facade.startFishing(Zone.OCEANO_FLUORESCENTE, new NewSpeciesNotifier());
        try {
            session.catchFish("Abissale blu");
            fail("Specie di una zona diversa");
        } catch (IllegalArgumentException expected) {
            assertTrue(facade.getCurrentGame().getFishdex().isEmpty());
        }
    }

    public void testThirdHitRegistersOnce() {
        bite();
        clickAt(game.targetStart() - 1);
        clickAt(game.targetStart());
        clickAt(game.targetStart() + game.targetWidth());
        clickAt(game.targetStart() + game.targetWidth() - 1);
        assertEquals(2, game.hits());
        assertTrue(listener.getReceived().isEmpty());
        clickAt(game.targetStart());
        assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
        game.pull();
        assertEquals(1, listener.getReceived().size());
        assertEquals(Zone.GRANDE_GOLA_BLU, listener.getReceived().get(0).getZone());
        assertEquals("Abissale blu", listener.getReceived().get(0).getSpecies());
    }

    public void testMissRegistersNothing() {
        bite();
        clickAt(0);
        clickAt(0);
        clickAt(0);
        assertEquals(FishingResult.MISSED, game.result().orElseThrow());
        assertTrue(listener.getReceived().isEmpty());
    }

    private void draw(FishingPanel panel) {
        Graphics2D g = screen.createGraphics();
        try { panel.paint(g); } finally { g.dispose(); }
    }

    public void testGreenMatchesHitArea() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Zone z : FishingFixtures.ZONES) {
                facade.getCurrentGame().setZone(z);
                FishingPanel panel = new FishingPanel(facade, clock, () -> 0,
                        new SeaEventGenerator(() -> 0));
                panel.setSize(480, 270);
                panel.onLeftPress();
                panel.onLeftPress();
                draw(panel);
                FishingMinigame active = panel.getMinigame();
                int start = active.targetStart();
                int end = start + active.targetWidth();
                assertTrue(start >= 12 && end <= 288);
                for (int p = 3; p < 300; p++) {
                    int color = screen.getRGB(90 + p, 227) & 0xFFFFFF;
                    assertEquals(p >= start && p < end, color == 0x6EFBAE);
                }
                game = active;
                clickAt(start);
                assertEquals(1, game.hits());
            }
        });
    }

    private void key(FishingPanel panel, String stroke) {
        Object name = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke(stroke));
        assertNotNull(name);
        panel.getActionMap().get(name).actionPerformed(null);
    }

    public void testPracticeSwitchPreservesProgressAndCannotInterruptACast() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FishingPanel panel = new FishingPanel(facade, clock, () -> 0);
            panel.setSize(480, 270);
            assertNull(panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .get(KeyStroke.getKeyStroke("released 4")));
            panel.enablePracticeZones();
            key(panel, "released 4");
            game = panel.getMinigame();
            assertEquals(Zone.GRANDE_GOLA_BLU, facade.getCurrentGame().getZone());
            assertEquals(520L, game.strikeSweepMs());
            panel.onLeftPress();
            key(panel, "released 2");
            assertSame(game, panel.getMinigame());
            panel.onLeftPress();
            draw(panel);
            for (int n = 0; n < 3; n++) clickAt(game.targetStart());
            assertTrue(game.isShowingCatch());
            String caught = game.species();
            panel.onLeftPress();
            assertTrue(game.canCast());
            key(panel, "released F");
            key(panel, "released 3");
            assertSame(game, panel.getMinigame());
            key(panel, "released F");
            for (int type : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
                panel.dispatchEvent(new MouseEvent(panel, type, 0, 0, 160, 188, 1, false, MouseEvent.BUTTON1));
            }
            assertEquals(Zone.BARRIERA_DI_COBALTO, facade.getCurrentGame().getZone());
            assertEquals(600L, panel.getMinigame().strikeSweepMs());
            assertTrue(facade.getCurrentGame().getFishdex().isCaught(caught));
            assertEquals(1, facade.getCurrentGame().getFishdex().getCaughtCount());
            key(panel, "released 1");
            assertEquals(640L, panel.getMinigame().strikeSweepMs());
        });
    }

    public void testAllSpeciesCanBeCarriedOverToTheNextSession() {
        for (Zone z : FishingFixtures.ZONES) {
            FishingSession session = facade.startFishing(z, new NewSpeciesNotifier());
            for (var entry : facade.getCurrentGame().getFishdex().getSection(z).getChildren()) {
                session.catchFish(entry.getName());
                session.catchFish(entry.getName());
            }
        }
        var dex = facade.continueGame().getFishdex();
        assertTrue(dex.isComplete());
        assertEquals(16, dex.getCaughtCount());
        assertEquals(Zone.GRANDE_GOLA_BLU, facade.getCurrentGame().getZone());
        for (Zone z : FishingFixtures.ZONES) assertEquals(4, dex.getSection(z).getCaughtCount());
    }

    public void testPalafittaStartsInFirstZoneOnlyThroughFacade() {
        assertEquals(Zone.PALAFITTA, facade.getCurrentGame().getZone());
        try {
            facade.startFishing(Zone.PALAFITTA, new NewSpeciesNotifier());
            fail("Sessione di pesca alla Palafitta");
        } catch (IllegalArgumentException expected) { }
        facade.openMinigame(clock, new NewSpeciesNotifier());
        assertEquals(Zone.FOSSA_DELLE_NEBBIE, facade.getCurrentGame().getZone());
    }
}
