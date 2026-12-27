package test;

import dialogo.GiveFishdexListener;
import dialogo.VennyDialogue;
import facade.GameFacade;
import fishdex.FishdexView;
import intro.Intro;
import java.io.IOException;
import java.io.UncheckedIOException;
import junit.framework.TestCase;
import menu.MainMenu;
import partita.GameMemento;
import partita.Zone;

public class FishdexFacadeTest extends TestCase {

    private GameFacade facade;
    private MemoryStorage storage;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new MemoryStorage();
        facade.setStorage(storage);
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    private void restart() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(storage);
    }

    private static void finish(VennyDialogue dialogue) {
        while (!dialogue.isFinished()) {
            dialogue.next();
        }
    }

    public void testNewGameHasNoFishdex() {
        assertFalse(facade.hasFishdex());
        facade.newGame();
        assertFalse(facade.hasFishdex());
    }

    public void testDialogueEndGivesFishdex() {
        facade.newGame();
        VennyDialogue dialogue = facade.startFishdexDialogue(new GiveFishdexListener());
        for (int i = 1; i < dialogue.getLines().size(); i++) {
            dialogue.next();
            assertFalse("prima della fine non viene consegnato", facade.hasFishdex());
        }
        dialogue.next();
        assertTrue(dialogue.isFinished());
        assertTrue(facade.hasFishdex());
    }

    public void testFishdexIsSaved() {
        facade.newGame();
        finish(facade.startFishdexDialogue(new GiveFishdexListener()));
        assertTrue(storage.read().getState().contains(";fishdexOwned=true"));
    }

    public void testContinueKeepsFishdex() {
        facade.newGame();
        facade.giveFishdex();
        facade.registerCatch("Pesce lanterna");
        restart();
        facade.continueGame();
        assertTrue(facade.hasFishdex());
        assertEquals(16, facade.getCurrentGame().getFishdex().getTotalCount());
        assertEquals(1, facade.getCurrentGame().getFishdex()
                .getSection(Zone.FOSSA_DELLE_NEBBIE).getCaughtCount());
    }

    public void testCannotOpenFishdexBeforeVenny() {
        facade.newGame();
        assertNull(facade.openFishdex());
        facade.giveFishdex();
        FishdexView view = facade.openFishdex();
        assertTrue(view.isOpen());
        assertEquals(Zone.FOSSA_DELLE_NEBBIE, view.getSelectedZone());
    }

    public void testIntroEndsWithFishdex() {
        facade.newGame();
        FakeIntroListener listener = new FakeIntroListener();
        Intro intro = facade.startIntro(listener);
        intro.pressSkip();
        while (!intro.isFinished()) {
            assertFalse(facade.hasFishdex());
            intro.pressEnter();
        }
        assertTrue(facade.hasFishdex());
        assertEquals(1, listener.getCalls());
    }

    /** Chi chiude il gioco durante l'intro riceve comunque il Fishdex dopo "Continua". */
    public void testContinueWithoutFishdexRepeatsDialogue() {
        facade.newGame();
        restart();
        Intro[] shown = new Intro[1];
        int[] fishing = {0};
        MainMenu menu = new MainMenu() {
            @Override public void showIntro(Intro intro) { shown[0] = intro; }
            @Override public void showFishing() { fishing[0]++; }
        };
        menu.getContinueButton().click();
        assertEquals(0, fishing[0]);
        assertFalse(shown[0].isInSchermate());
        while (!shown[0].isFinished()) {
            shown[0].pressEnter();
        }
        assertEquals(1, fishing[0]);
        assertTrue(facade.hasFishdex());
        menu.getContinueButton().click();
        assertEquals("con il Fishdex si torna subito a pescare", 2, fishing[0]);
    }

    public void testFailedSaveAllowsRetry() {
        facade.newGame();
        VennyDialogue dialogue = facade.startFishdexDialogue(new GiveFishdexListener());
        facade.setStorage(new MemoryStorage() {
            @Override public void write(GameMemento m) {
                throw new UncheckedIOException(new IOException("Errore di scrittura simulato"));
            }
        });
        try {
            finish(dialogue);
            fail("Errore di scrittura atteso");
        } catch (UncheckedIOException expected) {
            assertFalse(facade.hasFishdex());
            assertFalse(dialogue.isFinished());
        }
        facade.setStorage(storage);
        dialogue.next();
        assertTrue(facade.hasFishdex());
    }

    /** I salvataggi precedenti alla US-06 non hanno il campo fishdexOwned. */
    public void testLegacySave() {
        storage.write(new GameMemento("zone=FOSSA_DELLE_NEBBIE;level=0;rods=1,0,0,0,0;baits=0,0,0,0,0;"
                + "tutorialCompleted=false;fishdex=Pesce lanterna:1"));
        facade.continueGame();
        assertTrue(facade.hasFishdex());
        assertEquals("Zona 1/4   Totale 1/16", facade.openFishdex().getProgressLabel());
    }
}
