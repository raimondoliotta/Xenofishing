package fishing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import facade.GameFacade;
import finestra.Finestra;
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
<<<<<<< HEAD
            panel.enablePracticeZones();
            JFrame frame = new JFrame("Xenofishing - Solo pesca");
=======
            Finestra frame = new Finestra("Xenofishing - Solo pesca");
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.quandoPerdeIlFocus(panel::onFocusLost);
            frame.mostra(panel);
            frame.setVisible(true);
        });
    }
}
