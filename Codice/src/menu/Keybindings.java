package menu;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Elenco dei comandi del gioco (tasto -> descrizione), mostrato dal bottone "Comandi".
 * Indipendente da Swing, cosi' si puo' testare. Aggiungere qui i nuovi comandi.
 */
public final class Keybindings {

    private static final Map<String, String> COMANDI;

    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Esc", "Salta l'intro / Apri e chiudi il menu di pausa");
        m.put("Invio", "Avanza i dialoghi");
        m.put("Click sinistro", "Avvia e ferma il lancio. Poi centra il verde 3 volte su 5, 5 su 7 con un boss.");
        m.put("P", "Apri e chiudi il menu di pausa");
        m.put("M", "Apri o chiudi la mappa");
        m.put("F", "Apri o chiudi il Fishdex");
        m.put("F11", "Entra o esci dallo schermo intero");
        COMANDI = Collections.unmodifiableMap(m);
    }

    private Keybindings() {
    }

    /** @return i comandi nell'ordine in cui vanno mostrati (non modificabile). */
    public static Map<String, String> getAll() {
        return COMANDI;
    }
}
