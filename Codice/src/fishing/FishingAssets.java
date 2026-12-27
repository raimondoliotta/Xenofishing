package fishing;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import risorse.Asset;

/** Ricerca comune delle immagini della pesca nel JAR e nel progetto. */
final class FishingAssets {
    private FishingAssets() {}

    static BufferedImage loadImage(String name) throws IOException {
        try (InputStream packed = FishingAssets.class.getResourceAsStream("/asset/" + name)) {
            BufferedImage image = packed == null
                    ? ImageIO.read(new File(Asset.trovaCartella("asset"), name))
                    : ImageIO.read(packed);
            if (image == null) throw new IOException("Immagine non valida: " + name);
            return image;
        }
    }
}
