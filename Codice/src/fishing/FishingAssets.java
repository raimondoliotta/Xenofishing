package fishing;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import org.w3c.dom.Element;
import risorse.Asset;

/** Ricerca comune delle immagini della pesca nel JAR e nel progetto. */
final class FishingAssets {
    private FishingAssets() {}

    private static InputStream open(String name) throws IOException {
        InputStream packed = FishingAssets.class.getResourceAsStream("/asset/" + name);
        if (packed != null) return packed;
        return Files.newInputStream(new File(Asset.trovaCartella("asset"), name).toPath());
    }

    static BufferedImage loadImage(String name) throws IOException {
        try (InputStream input = open(name)) {
            BufferedImage image = ImageIO.read(input);
            if (image == null) throw new IOException("Immagine non valida: " + name);
            return image;
        }
    }

    /** La GIF del menu contiene un fotogramma intero e aggiornamenti parziali sulla griglia 4x. */
    static BufferedImage[] loadPierFrames() throws IOException {
        ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
        try (InputStream input = open("menu/sfondo_menu.gif");
             ImageInputStream stream = ImageIO.createImageInputStream(input)) {
            reader.setInput(stream);
            BufferedImage[] frames = new BufferedImage[reader.getNumImages(true)];
            var params = reader.getDefaultReadParam();
            params.setSourceSubsampling(4, 4, 2, 2);
            for (int i = 0; i < frames.length; i++) {
                var metadata = reader.getImageMetadata(i);
                Element root = (Element) metadata.getAsTree(metadata.getNativeMetadataFormatName());
                Element rect = (Element) root.getElementsByTagName("ImageDescriptor").item(0);
                int x = Integer.parseInt(rect.getAttribute("imageLeftPosition")) / 4;
                int y = Integer.parseInt(rect.getAttribute("imageTopPosition")) / 4;
                frames[i] = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = frames[i].createGraphics();
                try {
                    if (i > 0) g.drawImage(frames[i - 1], 0, 0, null);
                    g.drawImage(reader.read(i, params), x, y, null);
                } finally {
                    g.dispose();
                }
            }
            return frames;
        } finally {
            reader.dispose();
        }
    }
}
