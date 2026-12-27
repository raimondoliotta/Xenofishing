package fishing;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import facade.GameFacade;
import salvataggio.FileStorage;

/** Avvio diretto del minigioco in una partita temporanea indipendente. */
public final class SoloPesca {
    private SoloPesca() {}

    public static void main(String[] args) throws IOException {
        Path save = Files.createTempFile("xenofishing-pesca-", ".sav");
        save.toFile().deleteOnExit();
        SwingUtilities.invokeLater(() -> {
            GameFacade facade = GameFacade.getInstance();
            facade.setStorage(new FileStorage(save.toString()));
            facade.newGame();
            facade.giveFishdex(); // Qui non c'e' il dialogo con Capitan Venny.

            FishingPanel panel = new FishingPanel(facade);
            panel.enablePracticeZones();
            JFrame frame = new JFrame("Xenofishing - Solo pesca");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(panel);
            frame.addWindowFocusListener(new WindowAdapter() {
                @Override public void windowLostFocus(WindowEvent event) {
                    panel.onFocusLost();
                }
            });
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
