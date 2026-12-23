package menu;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Tasti fissi del menu di pausa (US-18): P ed Esc, uguali nella pesca
 * e nella schermata di pausa. Si reagisce sia alla pressione sia al rilascio
 * (vedi {@link PauseMenu#keyPressed()}).
 */
public final class PauseKeys {

    /** Nome dell'azione legata alla pressione di P o Esc. */
    public static final String PRESS = "pause";
    /** Nome dell'azione legata al rilascio di P o Esc. */
    public static final String RELEASE = "pauseUp";

    private static final String[] TASTI = {"P", "ESCAPE"};

    private PauseKeys() {
    }

    /** Collega P ed Esc del componente alle due azioni indicate. */
    public static void bind(JComponent target, Runnable press, Runnable release) {
        InputMap tasti = target.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        for (String tasto : TASTI) {
            tasti.put(KeyStroke.getKeyStroke("pressed " + tasto), PRESS);
            tasti.put(KeyStroke.getKeyStroke("released " + tasto), RELEASE);
        }
        target.getActionMap().put(PRESS, azione(press));
        target.getActionMap().put(RELEASE, azione(release));
    }

    private static AbstractAction azione(Runnable codice) {
        return new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                codice.run();
            }
        };
    }
}
