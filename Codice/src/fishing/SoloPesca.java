package fishing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import facade.GameFacade;
import finale.Ending;
import finale.EndingPanel;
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
            panel.enablePracticeZones();
            Finestra frame = new Finestra("Xenofishing - Solo pesca");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.quandoPerdeIlFocus(() -> {
                if (frame.getSchermata() == panel) panel.onFocusLost();
            });
            // Senza menu principale, dopo il finale si torna alla Palafitta.
            panel.getVennyButton().subscribe(button -> {
                Ending ending = facade.startEnding(() -> frame.mostra(panel));
                if (ending != null) frame.mostra(new EndingPanel(ending));
            });
            frame.mostra(panel);
            frame.setVisible(true);
        });
    }
}
