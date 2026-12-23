package dialogo;

import facade.GameFacade;

/** Alla fine del dialogo Capitan Venny consegna il Fishdex. */
public class GiveFishdexListener implements DialogueListener {

    @Override
    public void onDialogueEnd(VennyDialogue d) {
        GameFacade.getInstance().giveFishdex();
    }
}
