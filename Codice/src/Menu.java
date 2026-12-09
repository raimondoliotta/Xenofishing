import javax.swing.SwingUtilities;

import menu.MainMenu;

/** Punto di avvio del gioco: apre il menu principale. */
public final class Menu {

    private Menu() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().show());
    }
}
