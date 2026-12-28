package hud;

import partita.Game;
import partita.HudListener;

/**
 * HUD (US-19): zona corrente, canna ed esca equipaggiate. Si aggiorna da solo quando la
 * partita cambia. Contiene solo i testi; il disegno e' del pannello di pesca.
 */
public class HudView implements HudListener {

    private String zoneLabel = "";
    private String rodLabel = "";
    private String baitLabel = "";
    private boolean visible;

    public void show() {
        visible = true;
    }

    public boolean isVisible() {
        return visible;
    }

    @Override
    public void update(Game g) {
        zoneLabel = g.getZone().getDisplayName();
        rodLabel = g.getEquippedRod().getDisplayName();
        baitLabel = g.getEquippedBait().getDisplayName();
    }

    public String getZoneLabel() {
        return zoneLabel;
    }

    public String getRodLabel() {
        return rodLabel;
    }

    public String getBaitLabel() {
        return baitLabel;
    }
}
