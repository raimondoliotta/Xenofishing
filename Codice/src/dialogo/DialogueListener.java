package dialogo;

/** Subscriber dell'Observer: viene avvisato quando Capitan Venny finisce di parlare. */
public interface DialogueListener {

    void onDialogueEnd(VennyDialogue d);
}
