package partita;

import java.util.Collections;
import java.util.List;

/** Component del Composite: Fishdex, sezioni e specie si contano allo stesso modo. */
public abstract class FishdexComponent {

    protected final String name;

    protected FishdexComponent(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** @return quante specie sono state pescate. */
    public abstract int getCaughtCount();

    /** @return quante specie ci sono in tutto. */
    public abstract int getTotalCount();

    public boolean isComplete() {
        return getTotalCount() > 0 && getCaughtCount() == getTotalCount();
    }

    /** Aggiunge un figlio; una foglia non ne puo' avere. */
    public void add(FishdexComponent c) {
        throw new UnsupportedOperationException(name + " non puo' contenere altri elementi");
    }

    public List<FishdexComponent> getChildren() {
        return Collections.emptyList();
    }
}
