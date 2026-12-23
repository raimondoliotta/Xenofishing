package partita;

/** Leaf del Composite: una specie e se e' gia' stata pescata. */
public class SpeciesEntry extends FishdexComponent {

    /** Mostrato al posto del nome finche' la specie non viene pescata. */
    public static final String UNKNOWN = "???";

    private boolean caught;

    public SpeciesEntry(String name) {
        super(name);
    }

    public boolean isCaught() {
        return caught;
    }

    public void setCaught(boolean b) {
        caught = b;
    }

    public String getDisplayName() {
        return caught ? name : UNKNOWN;
    }

    @Override
    public int getCaughtCount() {
        return caught ? 1 : 0;
    }

    @Override
    public int getTotalCount() {
        return 1;
    }
}
