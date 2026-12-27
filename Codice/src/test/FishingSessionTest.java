package test;

import fishing.FishingSession;
import junit.framework.TestCase;
import partita.Zone;

public class FishingSessionTest extends TestCase {

    private FishingSession session;
    private FakeCatchListener listener;

    @Override
    protected void setUp() {
        session = FishingFixtures.session(Zone.OCEANO_FLUORESCENTE);
        listener = new FakeCatchListener();
        session.subscribe(listener);
    }

    public void testCatchNotifiesSubscribers() {
        FakeCatchListener second = new FakeCatchListener();
        session.subscribe(second);
        session.catchFish("Razza fluorescente");
        assertEquals(1, listener.getReceived().size());
        assertEquals(1, second.getReceived().size());
    }

    public void testEventCarriesSpeciesAndZone() {
        session.catchFish("Razza fluorescente");
        assertEquals("Razza fluorescente", listener.getReceived().get(0).getSpecies());
        assertEquals(Zone.OCEANO_FLUORESCENTE, listener.getReceived().get(0).getZone());
    }

    public void testUnsubscribedListenerIsNotNotified() {
        session.unsubscribe(listener);
        session.catchFish("Razza fluorescente");
        assertTrue(listener.getReceived().isEmpty());
    }
}
