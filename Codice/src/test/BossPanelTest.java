package test;

import facade.GameFacade;
import fishing.BossSprites;
import fishing.FishingMinigame;
import fishing.FishingPanel;
import fishing.FishingResult;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import partita.Bait;
import partita.Boss;
import partita.Game;
import partita.SpeciesCatalog;
import partita.Zone;

/** Story #13 e #14 nella schermata di pesca, con i soli clic del giocatore. */
public class BossPanelTest extends TestCase {

    private static final Zone ZONE = Zone.FOSSA_DELLE_NEBBIE;
    private static final Zone NEXT = Zone.BARRIERA_DI_COBALTO;
    private static final Boss BOSS = Boss.forZone(ZONE);

    private final BufferedImage screen = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
    private final FakeGameClock clock = new FakeGameClock();
    private GameFacade facade;
    private FishingPanel panel;

    @Override
    protected void setUp() throws Exception {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        facade.giveFishdex();
        SwingUtilities.invokeAndWait(() -> {
            panel = new FishingPanel(facade, clock, () -> 1500);
            panel.setSize(480, 270);
        });
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    private Game game() { return facade.getCurrentGame(); }
    private FishingMinigame fishing() { return panel.getMinigame(); }

    private void draw() {
        Graphics2D g = screen.createGraphics();
        panel.paint(g);
        g.dispose();
    }

    private void drawAfter(long time) {
        clock.advance(time);
        draw();
    }

    private void click(int x, int y) {
        for (int action : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            panel.dispatchEvent(new MouseEvent(panel, action, clock.nowMs(), 0, x, y, 1, false,
                    MouseEvent.BUTTON1));
        }
        draw();
    }

    private void clickSea() { click(320, 180); }
    private void clickBait() { click(220, 68); }
    private void clickMap() { click(340, 20); }
    private void clickNextZone() { click(297, 93); }

    private void bite() {
        clickSea();
        drawAfter(800);
        clickSea();
        drawAfter(1500);
        assertTrue(fishing().isStriking());
    }

    private void strike(boolean hit) {
        for (int i = 0; i < 200; i++) {
            drawAfter(10);
            int offset = fishing().markerPosition() - fishing().targetStart();
            if (hit == (offset >= 0 && offset < fishing().targetWidth())) {
                clickSea();
                return;
            }
        }
        fail("La linea non ha attraversato la barra");
    }

    private void strike(boolean hit, int times) {
        for (int i = 0; i < times; i++) strike(hit);
    }

    /** Scorciatoia per i test che iniziano dalla zona gia' completa. */
    private void receiveBait() {
        for (String species : SpeciesCatalog.forZone(ZONE)) facade.registerCatch(species);
        assertTrue(facade.giveSpecialBait(ZONE));
        draw();
    }

    public void testFromTheFirstCastToTheNextZone() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // US-13: l'esca arriva pescando tutte le specie della zona.
            for (int i = 0; !game().owns(Bait.forZone(ZONE)); i++) {
                assertTrue("La zona non si completa", i < 300);
                bite();
                assertTrue(fishing().boss().isEmpty());
                strike(true, 3);
                assertTrue(fishing().isShowingCatch());
                clickSea();
            }
            assertTrue(game().getFishdex().getSection(ZONE).getMissingSpecies().isEmpty());

            clickMap();
            clickNextZone();
            assertEquals("la zona successiva e' ancora chiusa", ZONE, game().getZone());
            click(240, 235); // Torna alla pesca.

            // US-14: con l'esca equipaggiata abbocca il boss.
            clickBait();
            assertEquals(Bait.forZone(ZONE), game().getEquippedBait());
            bite();
            assertSame(BOSS, fishing().boss().orElseThrow());
            strike(true, 4);
            assertTrue(fishing().isStriking());
            strike(true);
            assertTrue(fishing().isShowingCatch());
            assertTrue(game().isBossCaught(BOSS));
            clickSea();

            clickMap();
            clickNextZone();
            assertEquals(NEXT, game().getZone());
            assertTrue(fishing().canCast());
        });
    }

    public void testEscapedBossCanBeChallengedAgain() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            receiveBait();
            clickBait();
            bite();
            strike(false, 3);
            assertEquals(FishingResult.MISSED, fishing().result().orElseThrow());
            assertFalse(game().isBossCaught(BOSS));
            assertEquals(Bait.forZone(ZONE), game().getEquippedBait());
            click(240, 230); // Rilancia.
            assertTrue(fishing().isCasting());
            assertSame(BOSS, fishing().boss().orElseThrow());
        });
    }

    public void testCaughtBossHangsFromTheLine() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            receiveBait();
            clickBait();
            bite();
            strike(true, 5);
            // Al momento della cattura la bocca e' dove stava il galleggiante.
            assertTrue(isBossOnScreen(330, 162) || isBossOnScreen(330, 163));
        });
    }

    private boolean isBossOnScreen(int mouthX, int mouthY) {
        BufferedImage expected = new BufferedImage(480, 270, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = expected.createGraphics();
        BossSprites.drawOnLine(g, BOSS, mouthX, mouthY);
        g.dispose();
        // Piu' in basso c'e' la targhetta della zona sbloccata.
        for (int y = 0; y < 181; y++) {
            for (int x = 0; x < 480; x++) {
                int pixel = expected.getRGB(x, y);
                if (pixel != 0 && pixel != screen.getRGB(x, y)) return false;
            }
        }
        return true;
    }

    private int[] prompt() { return screen.getRGB(64, 206, 352, 51, null, 0, 352); }

    public void testPromptExplainsHowToFaceTheBoss() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            draw();
            int[] normal = prompt();
            receiveBait();
            int[] equip = prompt();
            assertFalse("dice di equipaggiare l'esca", Arrays.equals(normal, equip));
            clickBait();
            int[] lured = prompt();
            assertFalse(Arrays.equals(normal, lured));
            assertFalse(Arrays.equals(equip, lured));
            bite();
            strike(true, 5);
            clickSea();
            assertTrue("catturato il boss si torna alla pesca normale", Arrays.equals(normal, prompt()));
        });
    }
}
