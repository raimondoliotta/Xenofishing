package test;

import facade.GameFacade;
import fishing.FishingPanel;
import hud.HudView;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;
import junit.framework.TestCase;
import partita.Bait;
import partita.Game;
import partita.Rod;
import partita.Zone;

/** Story #19: l'HUD mostra zona, canna ed esca e si aggiorna da solo. */
public class HudTest extends TestCase {

    private GameFacade facade;
    private Game game;
    private HudView hud;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        game = facade.newGame();
        hud = facade.openHud();
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    public void testInitialHudInPalafitta() {
        assertTrue(hud.isVisible());
        assertEquals("Palafitta", hud.getZoneLabel());
        assertEquals("Canna Base", hud.getRodLabel());
        assertEquals("Nessuna esca", hud.getBaitLabel());
    }

    public void testHudUpdatesOnZoneChange() {
        facade.changeZone(Zone.BARRIERA_DI_COBALTO);
        assertEquals("Barriera di Cobalto", hud.getZoneLabel());
    }

    public void testHudUpdatesOnRodChange() {
        game.getInventory().setRod(Rod.CANNA_COBALTO.getIndex(), true);
        facade.equipRod(Rod.CANNA_COBALTO);
        assertEquals("Canna di Cobalto", hud.getRodLabel());
    }

    public void testHudUpdatesOnBaitChange() {
        game.getInventory().setBait(Bait.ESCA_NEBBIE.getIndex(), true);
        facade.equipBait(Bait.ESCA_NEBBIE);
        assertEquals("Esca delle nebbie", hud.getBaitLabel());
        facade.equipBait(Bait.NESSUNA);
        assertEquals("Nessuna esca", hud.getBaitLabel());
    }

    public void testClickOnBaitEquipsItWithoutCasting() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FishingPanel panel = new FishingPanel(facade, new FakeGameClock(), () -> 1000);
            panel.setSize(480, 270);
            game.getInventory().setBait(Bait.ESCA_NEBBIE.getIndex(), true);
            click(panel);
            assertEquals(Bait.ESCA_NEBBIE, game.getEquippedBait());
            assertTrue("il clic sull'HUD non lancia la lenza", panel.getMinigame().canCast());
            facade.pauseGame();
            click(panel);
            assertEquals("in pausa non si cambia", Bait.ESCA_NEBBIE, game.getEquippedBait());
            facade.resumeGame();
            click(panel);
            assertEquals(Bait.NESSUNA, game.getEquippedBait());
        });
    }

    private static void click(FishingPanel panel) {
        for (int type : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            panel.dispatchEvent(new MouseEvent(panel, type, 0, 0, 220, 68, 1, false, MouseEvent.BUTTON1));
        }
    }
}
