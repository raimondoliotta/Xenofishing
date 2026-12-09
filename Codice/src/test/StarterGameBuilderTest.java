package test;

import builder.NewGameDirector;
import builder.StarterGameBuilder;
import junit.framework.TestCase;
import partita.Game;
import partita.Inventory;
import partita.Zone;

public class StarterGameBuilderTest extends TestCase {

    private NewGameDirector director;
    private StarterGameBuilder builder;

    @Override
    protected void setUp() {
        director = new NewGameDirector();
        builder = new StarterGameBuilder();
        director.construct(builder);
    }

    public void testStartsInPalafitta() {
        assertEquals(Zone.PALAFITTA, builder.getResult().getZone());
    }

    public void testFishdexIsEmpty() {
        assertTrue(builder.getResult().getFishdex().isEmpty());
    }

    public void testInventoryHasOnlyStarterRod() {
        Inventory inv = builder.getResult().getInventory();
        for (int i = 0; i < inv.getRods().size(); i++) {
            assertEquals("canna " + i, i == Inventory.STARTER_ROD, inv.hasRod(i));
        }
        assertFalse(inv.getBaits().contains(Boolean.TRUE));
    }

    public void testLevelIsZero() {
        Game game = builder.getResult();
        assertEquals(0, game.getLevel());
    }
}
