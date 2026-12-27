package finestra;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.JPanel;

/**
 * Contenuto della finestra: tiene la schermata al centro, la piu' grande possibile in 16:9.
 * Lo spazio che avanza resta nero, cosi' il gioco non si deforma.
 */
public final class AreaGioco extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Misure per cui sono pensate le schermate: le altre si ricavano in proporzione. */
    public static final int LARGHEZZA = 1280;
    public static final int ALTEZZA = 720;

    public AreaGioco() {
        super(null);
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(LARGHEZZA, ALTEZZA));
    }

    @Override
    public void doLayout() {
        Rectangle riquadro = riquadro(getWidth(), getHeight());
        for (Component schermata : getComponents()) {
            schermata.setBounds(riquadro);
        }
    }

    /** @return il riquadro 16:9 piu' grande che sta nello spazio indicato, centrato. */
    public static Rectangle riquadro(int larghezza, int altezza) {
        int w = Math.min(larghezza, altezza * LARGHEZZA / ALTEZZA);
        int h = Math.min(altezza, larghezza * ALTEZZA / LARGHEZZA);
        return new Rectangle((larghezza - w) / 2, (altezza - h) / 2, w, h);
    }
}
