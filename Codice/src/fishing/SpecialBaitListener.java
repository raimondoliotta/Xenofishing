package fishing;

import facade.GameFacade;
import partita.Bait;

/**
 * Consegna l'esca speciale quando una cattura completa la zona (US-13).
 * Va avvisato dopo FishdexRegistrationListener, che registra la specie nel Fishdex.
 */
public record SpecialBaitListener(GameFacade facade, NewSpeciesNotifier notifier)
        implements CatchListener {
    @Override
    public void onCatch(CatchEvent event) {
        if (facade.giveSpecialBait(event.getZone())) {
            notifier.showSpecialBait(Bait.forZone(event.getZone()));
        }
    }
}
