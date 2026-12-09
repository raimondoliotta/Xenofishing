package tutorial;

import java.awt.Image;
import java.io.File;
import java.util.List;
import javax.swing.ImageIcon;
import risorse.Asset;

public final class TutorialSlides implements SlideCollection {
    private final List<Slide> slides;

    public TutorialSlides() {
        File folder = Asset.trovaCartella("asset/personaggi");
        Image portrait = new ImageIcon(new File(folder, "Captain_Venny_Frontale.png").getPath())
                .getImage().getScaledInstance(-1, 260, Image.SCALE_REPLICATE);
        slides = List.of(
                new Slide(portrait, "Claudio, ho recuperato i resti della tua nave. Insieme possiamo costruire un razzo per riportarti sulla Terra!"),
                new Slide(portrait, "In cambio, completa il mio Fishdex. Prendi la barca e registra ogni specie delle quattro zone, anche quelle degli abissi."),
                new Slide(portrait, "Lancia la lenza e aspetta che un pesce abbocchi. Tira la canna quando appare il segnale! Cattura tutte le specie della zona per ottenere l'esca del boss."));
    }

    public int size() { return slides.size(); }
    public SlideIterator createIterator() { return new TutorialSlideIterator(slides); }
}
