package finale;

import java.util.List;

import dialogo.VennyDialogue;

/** Factory: crea il finale della storia con i suoi testi. */
public final class StoryEnding {

    static final String VENNY = "CAPITAN VENNY";
    static final String CLAUDIO = "CLAUDIO";
    /** Le scene senza un personaggio che parla. */
    static final String NARRATORE = "";

    private static final List<String> BATTUTE_VENNY = List.of(
            "Claudio! Il Fishdex è completo: hai registrato tutte le specie del pianeta!",
            "Io avevo troppa paura del mare aperto. Senza di te non ci sarei mai riuscito.",
            "Una promessa è una promessa. Ho qui i resti della tua nave: costruiamo il razzo!");

    private static final List<EndingScene> SCENE = List.of(
            new EndingScene(EndingSetting.RAZZO, NARRATORE,
                    "Pezzo dopo pezzo, i resti recuperati dall'oceano diventano un razzo."),
            new EndingScene(EndingSetting.RAZZO, VENNY,
                    "È pronto. Buon viaggio, amico mio. Il mare di Gliese non ti dimenticherà."),
            new EndingScene(EndingSetting.SPAZIO, NARRATORE,
                    "Il razzo attraversa la foschia e lascia Gliese 1214b alle spalle."),
            new EndingScene(EndingSetting.SPAZIO, CLAUDIO,
                    "Sto tornando a casa."),
            new EndingScene(EndingSetting.TERRA, NARRATORE,
                    "Sulla Terra la malattia è stata debellata. Claudio riabbraccia la sua famiglia."),
            new EndingScene(EndingSetting.TERRA, NARRATORE,
                    "FINE. Grazie per aver giocato a XenoFishing!"));

    private StoryEnding() {
    }

    /** Crea il finale con il dialogo di Capitan Venny indicato. */
    public static Ending create(VennyDialogue venny) {
        return new Ending(venny, SCENE);
    }

    /** @return le battute con cui Venny mantiene la promessa. */
    public static List<String> battuteVenny() {
        return BATTUTE_VENNY;
    }
}
