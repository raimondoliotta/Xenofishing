package intro;

import fishing.CastQuality;
import fishing.FishingMinigame;
import fishing.FishingSession;
import fishing.GameClock;
import partita.Zone;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.concurrent.ThreadLocalRandom;

/** Prova locale senza gli osservatori che registrano le catture nella partita. */
final class FishingPractice {
    private static final Color PAPER = new Color(0x1a1834);
    private static final Color RED = new Color(0xff7f72);
    private static final Color GREEN = new Color(0x6efbae);
    private static final Color GOLD = new Color(0xffcd67);
    private static final Font LABEL = new Font(Font.MONOSPACED, Font.BOLD, 10);
    private final FishingMinigame game = new FishingMinigame(
            new FishingSession(Zone.FOSSA_DELLE_NEBBIE), GameClock.system());

    void click() {
        if (game.isShowingCatch()) {
            game.dismissCatch();
        } else if (game.canCast()) {
            game.cast("Lanternfish", ThreadLocalRandom.current().nextInt(1400, 4001));
        } else {
            game.pull();
        }
    }

    private static void label(Graphics2D g, String text, int y, Color color) {
        g.setColor(color);
        g.setFont(LABEL);
        g.drawString(text, 348 - g.getFontMetrics().stringWidth(text) / 2, y);
    }

    void paint(Graphics2D g) {
        game.frame();
        if (game.quality() == null && !game.isCasting()) return;
        g.setColor(PAPER);
        g.fillRect(241, 57, 214, 73);
        if (game.result().isPresent()) {
            String result = switch (game.result().get()) {
                case CAUGHT -> "Fish caught!";
                case TOO_EARLY -> "Too soon! Wait for the bite.";
                case TOO_LATE -> "Time is up!";
                case MISSED -> "The fish got away!";
            };
            label(g, result, 81, GOLD);
            label(g, game.isShowingCatch() ? "Click to close" : "Click to retry", 104, Color.WHITE);
            label(g, "Enter to continue", 119, Color.WHITE);
            return;
        }
        if (!game.isCasting() && !game.isStriking()) {
            String quality = switch (game.quality()) {
                case SCARSO -> "Poor";
                case BUONO -> "Good";
                case OTTIMO -> "Great";
            };
            label(g, quality + " cast", 85, GOLD);
            label(g, "Wait for a bite...", 109, Color.WHITE);
            return;
        }
        g.setColor(RED);
        g.fillRect(248, 86, 200, 13);
        if (game.isCasting()) {
            label(g, "CAST", 71, GOLD);
            g.setColor(GOLD);
            g.fillRect(328, 86, 70, 13);
            g.setColor(GREEN);
            g.fillRect(398, 86, 50, 13);
            label(g, "Click to stop the line", 118, Color.WHITE);
        } else {
            long tenths = (game.remainingMs() + 99) / 100;
            label(g, "HITS " + game.hits() + "/" + FishingMinigame.REQUIRED_HITS + "    " + tenths / 10 + "." + tenths % 10 + " s", 71, GREEN);
            CastQuality quality = game.quality();
            g.setColor(GREEN);
            g.fillRect(248 + game.targetStart() * 2 / 3, 86, quality.targetWidth() * 2 / 3, 13);
            label(g, "Try " + (game.attempts() + 1) + "/" + FishingMinigame.MAX_ATTEMPTS + "   Click on green!", 118, Color.WHITE);
        }
        int x = 248 + game.markerPosition() * 2 / 3;
        g.setColor(Color.BLACK);
        g.fillRect(x - 2, 84, 5, 17);
        g.setColor(Color.WHITE);
        g.fillRect(x, 83, 1, 19);
        g.fillPolygon(new int[]{x - 5, x + 5, x}, new int[]{77, 77, 83}, 3);
    }
}