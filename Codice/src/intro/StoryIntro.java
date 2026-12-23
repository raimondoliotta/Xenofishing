package intro;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import risorse.Asset;

/** Factory: crea l'intro della storia leggendo le immagini da asset/intro. */
public final class StoryIntro {

    public static final String CARTELLA = "asset/intro";
    public static final String PREFISSO_SCHERMATE = "schermata_intro_";
    public static final String PREFISSO_DIALOGHI = "dialogo_mare_";

    private static final Pattern NUMERO = Pattern.compile("(\\d+)\\.png$");

    private StoryIntro() {
    }

    /** Crea l'intro dalla cartella asset/intro del progetto (vuota se non esiste). */
    public static Intro create() {
        return create(Asset.trovaCartella(CARTELLA));
    }

    /**
     * Crea l'intro con le immagini della cartella indicata, ordinate per numero
     * (es. dialogo_mare_08 viene prima di dialogo_mare_11).
     */
    public static Intro create(File cartella) {
        List<String> dialoghi = immagini(cartella, PREFISSO_DIALOGHI);
        // La tavola 7 spiega i tre centri su cinque. La 8 descrive regole non ancora attive.
        for (String path : immagini(cartella, "dialogo_palafitta_")) {
            int index = numero(new File(path));
            if (index != 8) dialoghi.add(path);
        }
        return new Intro(immagini(cartella, PREFISSO_SCHERMATE), dialoghi);
    }

    private static List<String> immagini(File cartella, String prefisso) {
        List<File> trovati = new ArrayList<>();
        File[] files = cartella == null ? null : cartella.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.getName().startsWith(prefisso) && numero(f) >= 0) {
                    trovati.add(f);
                }
            }
        }
        trovati.sort(Comparator.comparingInt(StoryIntro::numero));
        List<String> percorsi = new ArrayList<>();
        for (File f : trovati) {
            percorsi.add(f.getPath());
        }
        return percorsi;
    }

    /** @return il numero finale del nome (es. 8 per "dialogo_mare_08.png"), -1 se manca. */
    private static int numero(File f) {
        Matcher m = NUMERO.matcher(f.getName());
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }
}
