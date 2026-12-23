package fishing;

import facade.GameFacade;

public record FishdexRegistrationListener(GameFacade facade, NewSpeciesNotifier notifier)
        implements CatchListener {
    @Override
    public void onCatch(CatchEvent event) {
        if (facade.registerCatch(event.getSpecies())) {
            notifier.showNewSpecies(event.getSpecies());
        }
    }
}
