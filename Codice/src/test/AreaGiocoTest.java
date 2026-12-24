package test;

import java.awt.Rectangle;

import javax.swing.JPanel;

import finestra.AreaGioco;
import junit.framework.TestCase;

/** Il gioco resta in 16:9, al centro, qualunque sia la misura della finestra. */
public class AreaGiocoTest extends TestCase {

    public void testSameProportionsFillTheWindow() {
        assertEquals(new Rectangle(0, 0, 1280, 720), AreaGioco.riquadro(1280, 720));
        assertEquals(new Rectangle(0, 0, 640, 360), AreaGioco.riquadro(640, 360));
        assertEquals(new Rectangle(0, 0, 3840, 2160), AreaGioco.riquadro(3840, 2160));
    }

    public void testTallerWindowLeavesBarsAboveAndBelow() {
        assertEquals(new Rectangle(0, 80, 2560, 1440), AreaGioco.riquadro(2560, 1600));
        assertEquals(new Rectangle(0, 131, 1280, 720), AreaGioco.riquadro(1280, 983));
    }

    public void testWiderWindowLeavesBarsOnTheSides() {
        assertEquals(new Rectangle(440, 0, 2560, 1440), AreaGioco.riquadro(3440, 1440));
    }

    public void testProportionsKeptAtEverySize() {
        for (int w = 640; w <= 2600; w += 7) {
            for (int h = 360; h <= 1700; h += 11) {
                Rectangle r = AreaGioco.riquadro(w, h);
                String misura = w + "x" + h + " -> " + r;
                assertTrue(misura, new Rectangle(0, 0, w, h).contains(r));
                assertTrue(misura, r.width == w || r.height == h);
                assertEquals(misura, r.width * 9 / 16.0, r.height, 1);
            }
        }
    }

    public void testScreenFollowsTheWindow() {
        AreaGioco area = new AreaGioco();
        JPanel schermata = new JPanel();
        area.add(schermata);
        area.setSize(2560, 1600);
        area.doLayout();
        assertEquals(new Rectangle(0, 80, 2560, 1440), schermata.getBounds());
        area.setSize(1000, 360);
        area.doLayout();
        assertEquals(new Rectangle(180, 0, 640, 360), schermata.getBounds());
    }
}
