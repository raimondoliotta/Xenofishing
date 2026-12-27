package test;

import builder.NewGameDirector;
import builder.StarterGameBuilder;
import fishing.FishingSession;
import partita.Fishdex;
import partita.Zone;

/** Le prove costruiscono lo stesso Fishdex di una nuova partita. */
final class FishingFixtures {
    private FishingFixtures() {}

    static final Zone[] ZONES = {Zone.FOSSA_DELLE_NEBBIE, Zone.BARRIERA_DI_COBALTO,
            Zone.OCEANO_FLUORESCENTE, Zone.GRANDE_GOLA_BLU};

    static Fishdex catalog() {
        StarterGameBuilder builder = new StarterGameBuilder();
        new NewGameDirector().construct(builder);
        return builder.getResult().getFishdex();
    }

    static FishingSession session(Zone zone) {
        return new FishingSession(zone);
    }
}
