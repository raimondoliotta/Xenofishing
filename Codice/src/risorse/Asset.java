package risorse;

import java.io.File;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

/** Ricerca delle cartelle degli asset (immagini) del gioco. */
public final class Asset {

    private Asset() {
    }

    /**
     * Cerca una sottocartella degli asset (es. "asset/menu") partendo dalla directory
     * di lavoro e dalla posizione delle classi compilate, cosi' funziona sia da
     * Codice/ sia dalla radice del progetto, sia dalla cartella che la contiene.
     *
     * @return la cartella trovata, oppure null se non esiste
     */
    public static File trovaCartella(String sottocartella) {
        List<File> candidati = new ArrayList<>();
        candidati.add(new File(sottocartella));
        candidati.add(new File("..", sottocartella));
        candidati.add(new File("Xenofishing", sottocartella)); // dalla cartella che contiene il progetto
        try {
            File dir = new File(Asset.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            for (int i = 0; i < 4 && dir != null; i++) {
                candidati.add(new File(dir, sottocartella));
                dir = dir.getParentFile();
            }
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            // si usano solo i percorsi relativi
        }
        for (File c : candidati) {
            if (c.isDirectory()) {
                return c;
            }
        }
        System.err.println("Cartella " + sottocartella + " non trovata.");
        return null;
    }
}
