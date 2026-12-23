package test;

import java.util.List;

import fishdex.FishdexView;
import junit.framework.TestCase;
import partita.Fishdex;
import partita.Zone;

public class FishdexViewTest extends TestCase {

    private FishdexView view;

    @Override
    protected void setUp() {
        Fishdex fishdex = new Fishdex();
        fishdex.addSpecies(Zone.FOSSA_DELLE_NEBBIE, "A");
        fishdex.addSpecies(Zone.FOSSA_DELLE_NEBBIE, "B");
        fishdex.addSpecies(Zone.BARRIERA_DI_COBALTO, "C");
        fishdex.registerCatch("B");
        view = new FishdexView(fishdex);
    }

    public void testCaughtSpeciesShowName() {
        assertTrue(view.getRows().contains("B"));
    }

    public void testMissingSpeciesShowUnknown() {
        assertFalse(view.getRows().contains("A"));
        assertEquals(List.of("B", "???"), view.getRows());
    }

    public void testSelectZoneShowsOnlyThatZone() {
        view.selectZone(Zone.BARRIERA_DI_COBALTO);
        assertEquals(List.of("???"), view.getRows());
        try {
            view.selectZone(Zone.PALAFITTA);
            fail("La Palafitta non ha una sezione");
        } catch (IllegalArgumentException expected) {
            assertEquals(Zone.BARRIERA_DI_COBALTO, view.getSelectedZone());
        }
    }

    public void testProgressLabel() {
        assertEquals("Zona 1/2   Totale 1/3", view.getProgressLabel());
        view.selectZone(Zone.BARRIERA_DI_COBALTO);
        assertEquals("Zona 0/1   Totale 1/3", view.getProgressLabel());
    }

    public void testOpenAndClose() {
        assertFalse(view.isOpen());
        view.open();
        assertTrue(view.isOpen());
        view.close();
        assertFalse(view.isOpen());
    }
}
