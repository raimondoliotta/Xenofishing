package fishing;

import facade.GameFacade;

/** Registra la cattura del boss e annuncia la zona che si apre (US-14). */
public record BossCatchListener(GameFacade facade, NewSpeciesNotifier notifier)
        implements CatchListener {
    @Override
    public void onCatch(CatchEvent event) {
        facade.catchBoss(event.getZone()).ifPresent(notifier::showUnlockedZone);
    }
}
