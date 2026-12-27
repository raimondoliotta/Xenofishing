package test;

import facade.GameFacade;
import fishing.FishingMinigame;
import fishing.NewSpeciesNotifier;
import junit.framework.TestCase;
import menu.Keybindings;
import menu.MainMenu;
import menu.PauseMenu;
import partita.Game;

/** Story #18: menu di pausa (pulsanti e Observer), senza aprire finestre. */
public class PauseMenuTest extends TestCase {

    private GameFacade facade;
    private MemoryStorage storage;
    private FakeExitHandler exitHandler;
    private FakeGameClock clock;
    private FishingMinigame minigame;
    private PauseMenu pause;

    private boolean pauseScreenShown;
    private boolean fishdexShown;
    private boolean keybindingsShown;
    private boolean mainMenuShown;
    private boolean confirmAsked;
    private boolean confirmAnswer;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new MemoryStorage();
        exitHandler = new FakeExitHandler();
        facade.setStorage(storage);
        facade.setExitHandler(exitHandler);
        facade.newGame();
        clock = new FakeGameClock();
        minigame = facade.openMinigame(clock, new NewSpeciesNotifier());

        pauseScreenShown = false;
        fishdexShown = false;
        keybindingsShown = false;
        mainMenuShown = false;
        confirmAsked = false;
        confirmAnswer = true;
        MainMenu menu = new MainMenu() {
            @Override
            public void showPauseMenu() {
                pauseScreenShown = true;
            }

            @Override
            public void hidePauseMenu() {
                pauseScreenShown = false;
            }

            @Override
            public void showFishdex() {
                fishdexShown = true;
            }

            @Override
            public void showKeybindings() {
                keybindingsShown = true;
            }

            @Override
            public void showMainMenu() {
                mainMenuShown = true;
            }

            @Override
            public boolean showExitConfirm() {
                confirmAsked = true;
                return confirmAnswer;
            }
        };
        pause = menu.getPauseMenu();
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    public void testUsesExistingButtons() {
        assertEquals(MainMenu.CONTINUE_LABEL, pause.getContinueButton().getLabel());
        assertEquals(MainMenu.KEYBINDINGS_LABEL, pause.getKeybindingsButton().getLabel());
        assertEquals(MainMenu.EXIT_LABEL, pause.getExitButton().getLabel());
        assertEquals("Menu principale", pause.getMainMenuButton().getLabel());
        assertEquals("Fishdex", pause.getFishdexButton().getLabel());
    }

    public void testStartsClosed() {
        assertFalse(pause.isOpen());
        assertFalse(facade.isPaused());
        assertFalse(pauseScreenShown);
    }

    public void testPauseButtonOpensPauseScreen() {
        pause.getPauseButton().click();
        assertTrue(pause.isOpen());
        assertTrue(facade.isPaused());
        assertTrue(minigame.isPaused());
        assertTrue(pauseScreenShown);
    }

    public void testPauseButtonAgainCloses() {
        pause.getPauseButton().click();
        pause.getPauseButton().click();
        assertFalse(pause.isOpen());
        assertFalse(facade.isPaused());
        assertFalse(pauseScreenShown);
    }

    public void testContinueResumesWhereLeft() {
        minigame.cast("Pesce lanterna", 1500);
        clock.advance(300);
        minigame.frame();
        int position = minigame.markerPosition();

        pause.getPauseButton().click();
        clock.advance(10_000);
        minigame.frame();
        pause.getContinueButton().click();
        minigame.frame();

        assertFalse(pause.isOpen());
        assertFalse(facade.isPaused());
        assertTrue(minigame.isCasting());
        assertEquals("la barra riparte da dove era", position, minigame.markerPosition());
    }

    public void testKeybindingsShowsSameList() {
        pause.getPauseButton().click();
        pause.getKeybindingsButton().click();
        assertTrue(keybindingsShown);
        assertTrue("dopo i Comandi si resta in pausa", pause.isOpen());
        assertTrue(facade.isPaused());
    }

    public void testFishdexButtonGoesToFishdex() {
        facade.giveFishdex();
        pause.getPauseButton().click();
        pause.getFishdexButton().click();
        assertTrue(fishdexShown);
        assertFalse("la pausa si chiude: il Fishdex e' quello della pesca", pause.isOpen());
        assertFalse(pauseScreenShown);
    }

    public void testFishdexButtonBeforeVennyDoesNothing() {
        pause.getPauseButton().click();
        pause.getFishdexButton().click();
        assertFalse("Capitan Venny non ha ancora consegnato il Fishdex", fishdexShown);
        assertTrue(pause.isOpen());
        assertTrue(facade.isPaused());
        assertTrue(pauseScreenShown);
    }

    public void testMainMenuButtonGoesBackKeepingSave() {
        pause.getPauseButton().click();
        pause.getMainMenuButton().click();
        assertTrue(mainMenuShown);
        assertFalse(pause.isOpen());
        assertTrue("la pesca lasciata non riparte da sola", facade.isPaused());
        assertTrue(facade.hasExistingSave());
        assertNotNull(facade.continueGame());
    }

    public void testExitAsksConfirmAndExits() {
        pause.getPauseButton().click();
        pause.getExitButton().click();
        assertTrue(confirmAsked);
        assertTrue(exitHandler.wasCalled());
    }

    public void testExitRefusedKeepsMenuOpen() {
        confirmAnswer = false;
        pause.getPauseButton().click();
        pause.getExitButton().click();
        assertTrue(confirmAsked);
        assertFalse("rifiutando la conferma il gioco non si chiude", exitHandler.wasCalled());
        assertTrue(pause.isOpen());
    }

    public void testExitDoesNotSave() {
        Game game = facade.getCurrentGame();
        game.setLevel(3);

        pause.getPauseButton().click();
        pause.getExitButton().click();

        Game saved = new Game();
        saved.restore(storage.read());
        assertEquals("Esci non deve sovrascrivere il salvataggio", 0, saved.getLevel());
    }

    public void testHeldKeyTogglesOnce() {
        pause.keyPressed();
        pause.keyPressed(); // ripetizione automatica del tasto tenuto premuto
        pause.keyPressed();
        assertTrue(pause.isOpen());
        pause.keyReleased();
        pause.keyPressed();
        assertFalse(pause.isOpen());
    }

    public void testReleaseAloneDoesNothing() {
        pause.getPauseButton().click();
        // L'Esc che chiude il popup dei Comandi arriva alla finestra solo come rilascio.
        pause.keyReleased();
        assertTrue(pause.isOpen());
        assertTrue(facade.isPaused());
    }

    public void testWithoutMainMenuOnlyPauseAndContinue() {
        facade.giveFishdex();
        PauseMenu solo = new PauseMenu();
        solo.getPauseButton().click();
        assertTrue(solo.isOpen());
        assertTrue(facade.isPaused());

        solo.getFishdexButton().click();
        solo.getKeybindingsButton().click();
        solo.getMainMenuButton().click();
        solo.getExitButton().click();
        assertTrue(solo.isOpen());
        assertFalse(exitHandler.wasCalled());

        solo.getContinueButton().click();
        assertFalse(solo.isOpen());
        assertFalse(facade.isPaused());
    }

    public void testKeybindingsListShowsPauseKeys() {
        assertTrue(Keybindings.getAll().get("P").contains("pausa"));
        assertTrue(Keybindings.getAll().get("Esc").contains("pausa"));
    }
}
