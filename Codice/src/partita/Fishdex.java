package partita;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Registro dei pesci: per ogni pesce indica se e' gia' stato pescato. */
public class Fishdex {

    private final Map<String, Boolean> caught = new LinkedHashMap<>();

    /** @return true se non e' stato ancora pescato nessun pesce. */
    public boolean isEmpty() {
        return !caught.containsValue(Boolean.TRUE);
    }

    public void setCaught(String fish, boolean isCaught) {
        caught.put(fish, isCaught);
    }

    public void registerCatch(String species) {
        setCaught(species, true);
    }

    public boolean isCaught(String fish) {
        return caught.getOrDefault(fish, Boolean.FALSE);
    }

    public Map<String, Boolean> getCaught() {
        return Collections.unmodifiableMap(caught);
    }
}
