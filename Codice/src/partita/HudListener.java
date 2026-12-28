package partita;

/** Subscriber dell'Observer: viene avvisato quando cambiano zona, canna o esca equipaggiata. */
@FunctionalInterface
public interface HudListener {

    void update(Game g);
}
