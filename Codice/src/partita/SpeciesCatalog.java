package partita;

import java.util.List;

/** Dati immutabili delle aree di pesca, senza i progressi della partita. */
public final class SpeciesCatalog {
    private SpeciesCatalog() {}

    private static final List<String> FOSSA_DELLE_NEBBIE = List.of(
            "Pesce lanterna", "Ghiozzo di nebbia",
            "Anguilla velata", "Sogliola di bruma");
    private static final List<String> BARRIERA_DI_COBALTO = List.of(
            "Persico di cobalto", "Balestra corallino",
            "Sarago di cristallo", "Cavalluccio indaco");
    private static final List<String> OCEANO_FLUORESCENTE = List.of(
            "Razza fluorescente", "Triglia aurora",
            "Murena al neon", "Ago di luce");
    private static final List<String> GRANDE_GOLA_BLU = List.of(
            "Abissale blu", "Drago pelagico",
            "Chimera di vetro", "Vipera degli abissi");

    /** La Palafitta non ospita specie pescabili. */
    public static List<String> forZone(Zone zone) {
        return switch (zone) {
            case FOSSA_DELLE_NEBBIE -> FOSSA_DELLE_NEBBIE;
            case BARRIERA_DI_COBALTO -> BARRIERA_DI_COBALTO;
            case OCEANO_FLUORESCENTE -> OCEANO_FLUORESCENTE;
            case GRANDE_GOLA_BLU -> GRANDE_GOLA_BLU;
            case PALAFITTA -> List.of();
        };
    }
}
