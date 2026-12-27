package fishing;

/** Strategy di US-12: le regole che un evento del mare applica a un tentativo di pesca. */
public interface SeaEvent {
    /** @return il testo da mostrare al giocatore, vuoto se non c'è nulla da segnalare. */
    String message();
    long waitMs(long base);
    long strikeSweepMs(long base);
    int targetWidth(int base);
}
