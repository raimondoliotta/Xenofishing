package test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import intro.Intro;
import intro.StoryIntro;
import junit.framework.TestCase;

public class StoryIntroTest extends TestCase {

    private File cartella;

    @Override
    protected void setUp() throws IOException {
        cartella = Files.createTempDirectory("intro").toFile();
        for (String nome : new String[] {
                "schermata_intro_2.png", "schermata_intro_10.png", "schermata_intro_1.png",
                "dialogo_mare_11.png", "dialogo_mare_08.png", "dialogo_mare_01.png",
                "altro.png", "dialogo_mare_note.txt" }) {
            new File(cartella, nome).createNewFile();
        }
    }

    @Override
    protected void tearDown() {
        File[] files = cartella.listFiles();
        if (files != null) {
            for (File f : files) {
                f.delete();
            }
        }
        cartella.delete();
    }

    public void testSchermateInNumericOrder() {
        Intro intro = StoryIntro.create(cartella);
        assertEquals(List.of("schermata_intro_1.png", "schermata_intro_2.png",
                "schermata_intro_10.png"), nomi(intro.getSchermate()));
    }

    public void testDialoghiInNumericOrderWithGaps() {
        Intro intro = StoryIntro.create(cartella);
        assertEquals(List.of("dialogo_mare_01.png", "dialogo_mare_08.png",
                "dialogo_mare_11.png"), nomi(intro.getDialoghi()));
    }

    public void testMissingFolderGivesFinishedIntro() {
        assertTrue(StoryIntro.create(new File(cartella, "non_esiste")).isFinished());
    }

    private static List<String> nomi(List<String> percorsi) {
        List<String> out = new ArrayList<>();
        for (String p : percorsi) {
            out.add(new File(p).getName());
        }
        return out;
    }
}
