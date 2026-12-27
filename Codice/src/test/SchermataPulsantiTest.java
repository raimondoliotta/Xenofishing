package test;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;

import junit.framework.TestCase;
import menu.SchermataPulsanti;

/** Menu principale e pausa si scalano con la finestra (misure di MainMenu a 1280 x 720). */
public class SchermataPulsantiTest extends TestCase {

    private final JLabel titolo = new JLabel("PAUSA");
    private final JButton primo = conImmagine(432, 120);
    private final JButton testo = new JButton("Menu principale");
    private final JButton ultimo = conImmagine(432, 120);
    private final JButton comandi = conImmagine(48, 48);

    private static JButton conImmagine(int larghezza, int altezza) {
        JButton bottone = new JButton(new ImageIcon(new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB)));
        bottone.setPreferredSize(new Dimension(larghezza, altezza));
        return bottone;
    }

    @Override
    protected void setUp() {
        titolo.setFont(new Font("SansSerif", Font.BOLD, 36));
        testo.setFont(new Font("SansSerif", Font.PLAIN, 10));
        testo.setPreferredSize(new Dimension(100, 20));
    }

    private static void disponi(SchermataPulsanti schermata, int larghezza, int altezza) {
        schermata.setSize(larghezza, altezza);
        schermata.doLayout();
    }

    public void testStartingSizeKeepsOriginalLayout() {
        disponi(new SchermataPulsanti(null, comandi, primo, ultimo), 1280, 720);
        assertEquals(new Rectangle(424, 230, 432, 120), primo.getBounds());
        assertEquals(new Rectangle(424, 370, 432, 120), ultimo.getBounds());
        assertEquals(new Rectangle(1212, 652, 48, 48), comandi.getBounds());
    }

    public void testEverythingDoublesInADoubleWindow() {
        disponi(new SchermataPulsanti(null, comandi, primo, testo, ultimo), 2560, 1440);
        assertEquals(new Rectangle(848, 420, 864, 240), primo.getBounds());
        assertEquals(new Rectangle(1180, 700, 200, 40), testo.getBounds());
        assertEquals(new Rectangle(848, 780, 864, 240), ultimo.getBounds());
        assertEquals(new Rectangle(2424, 1304, 96, 96), comandi.getBounds());
        assertEquals(20, testo.getFont().getSize());
    }

    public void testTextStaysReadableInASmallWindow() {
        disponi(new SchermataPulsanti(null, comandi, titolo, primo, testo), 640, 360);
        assertEquals(new Dimension(216, 60), primo.getSize());
        assertEquals("il testo non scende sotto i 10 punti", 10, testo.getFont().getSize());
        assertEquals(new Dimension(100, 20), testo.getSize());
        assertEquals(18, titolo.getFont().getSize());
    }

    public void testTitleIsNeverCut() {
        SchermataPulsanti schermata = new SchermataPulsanti(null, comandi, titolo, primo);
        for (int larghezza = 640; larghezza <= 2560; larghezza += 37) {
            disponi(schermata, larghezza, larghezza * 9 / 16);
            assertEquals(titolo.getPreferredSize(), titolo.getSize());
        }
    }

    public void testGoingBackRestoresTheLayout() {
        SchermataPulsanti schermata = new SchermataPulsanti(null, comandi, titolo, primo, testo);
        disponi(schermata, 1280, 720);
        Rectangle prima = testo.getBounds();
        disponi(schermata, 2560, 1440);
        disponi(schermata, 640, 360);
        disponi(schermata, 1280, 720);
        assertEquals(prima, testo.getBounds());
        assertEquals(36, titolo.getFont().getSize());
    }
}
