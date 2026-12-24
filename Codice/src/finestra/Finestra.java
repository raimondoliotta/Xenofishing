package finestra;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsDevice;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;

/**
 * Finestra del gioco: mostra una schermata alla volta, si puo' allargare e restringere
 * e con F11 va a schermo intero. Le proporzioni le mantiene {@link AreaGioco}.
 */
public final class Finestra extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int LARGHEZZA_MINIMA = AreaGioco.LARGHEZZA / 2;
    private static final int ALTEZZA_MINIMA = AreaGioco.ALTEZZA / 2;
    private static final boolean WINDOWS = System.getProperty("os.name").startsWith("Windows");

    private final AreaGioco area = new AreaGioco();
    /** Monitor occupato dal gioco a schermo intero; null quando il gioco e' in finestra. */
    private transient GraphicsDevice monitor;

    // Servono solo su Windows, dove F11 ricrea la finestra (vedi ricrea).
    private Rectangle misuraPrima;
    private int statoPrima;
    private long ricreataAlle;

    public Finestra(String titolo) {
        super(titolo);
        setContentPane(area);
        pack();
        Insets bordi = getInsets();
        setMinimumSize(new Dimension(LARGHEZZA_MINIMA + bordi.left + bordi.right,
                ALTEZZA_MINIMA + bordi.top + bordi.bottom));
        setLocationRelativeTo(null);

        // Al rilascio, come M e F: tenendo premuto il tasto lo schermo non lampeggia.
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("released F11"), "schermoIntero");
        getRootPane().getActionMap().put("schermoIntero", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                cambiaSchermoIntero();
            }
        });
    }

    /** Mostra la schermata al posto di quella attuale; la misura della finestra non cambia. */
    public void mostra(JComponent schermata) {
        area.removeAll();
        area.add(schermata);
        area.revalidate();
        area.repaint();
        schermata.requestFocusInWindow();
    }

    /** @return la schermata mostrata adesso, oppure null se non ce n'e' ancora una. */
    public Component getSchermata() {
        return area.getComponentCount() == 0 ? null : area.getComponent(0);
    }

    /** Va a schermo intero, oppure torna alla finestra di prima (tasto F11). */
    public void cambiaSchermoIntero() {
        boolean entra = monitor == null;
        if (entra) {
            monitor = getGraphicsConfiguration().getDevice();
        }
        if (WINDOWS) {
            ricrea(entra);
        } else {
            monitor.setFullScreenWindow(entra ? this : null);
        }
        if (!entra) {
            monitor = null;
        }
    }

    /**
     * Schermo intero su Windows: la barra del titolo sparisce solo ricreando la finestra.
     * Li' setFullScreenWindow non va bene: ridurrebbe il gioco a icona a ogni popup.
     */
    private void ricrea(boolean schermoIntero) {
        if (schermoIntero) {
            misuraPrima = getBounds();
            statoPrima = getExtendedState();
        }
        dispose();
        setUndecorated(schermoIntero);
        setExtendedState(schermoIntero ? NORMAL : statoPrima);
        setBounds(schermoIntero ? monitor.getDefaultConfiguration().getBounds() : misuraPrima);
        setVisible(true);
        getSchermata().requestFocusInWindow();
        ricreataAlle = System.currentTimeMillis();
    }

    /**
     * Esegue l'azione quando il giocatore passa a un'altra finestra.
     * Entrare e uscire dallo schermo intero non conta.
     */
    public void quandoPerdeIlFocus(Runnable azione) {
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                // Una finestra appena ricreata perde il focus e lo riprende subito.
                if (System.currentTimeMillis() - ricreataAlle > 1000) {
                    azione.run();
                }
            }
        });
    }
}
