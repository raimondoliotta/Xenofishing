package dialogo;

import facade.GameFacade;

/** Alla fine del dialogo Capitan Venny e Claudio assemblano il razzo (US-17). */
public class AssembleRocketListener implements DialogueListener {

    @Override
    public void onDialogueEnd(VennyDialogue d) {
        GameFacade.getInstance().assembleRocket();
    }
}
