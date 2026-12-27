package test;

import java.util.Map;

import facade.GameFacade;
import junit.framework.TestCase;
import menu.Keybindings;
import menu.MainMenu;

public class KeybindingsButtonTest extends TestCase {

    private MainMenu menu;
    private GameFacade facade;

    private boolean keybindingsShown;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        keybindingsShown = false;
        menu = new MainMenu() {
            @Override
            public void showKeybindings() {
                keybindingsShown = true;
            }
        };
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    public void testMainMenuHasKeybindingsButton() {
        assertNotNull(menu.getKeybindingsButton());
    }

    public void testButtonLabelIsKeybindings() {
        assertEquals("Comandi", menu.getKeybindingsButton().getLabel());
    }

    public void testClickShowsKeybindings() {
        menu.getKeybindingsButton().click();
        assertTrue(keybindingsShown);
    }

    public void testKeybindingsListNotEmpty() {
        assertFalse(Keybindings.getAll().isEmpty());
    }

    public void testKeybindingsContainsEscAndEnter() {
        Map<String, String> comandi = Keybindings.getAll();
        assertTrue(comandi.containsKey("Esc"));
        assertTrue(comandi.containsKey("Invio"));
    }

    public void testKeybindingsContainsFullScreenKey() {
        assertTrue(Keybindings.getAll().get("F11").contains("schermo intero"));
    }
}
