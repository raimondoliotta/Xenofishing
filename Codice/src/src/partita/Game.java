package partita;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Partita in corso. E' il Product del Builder e l'Originator del Memento.
 * Lo stato viene serializzato come stringa nel formato:
 * zone=PALAFITTA;level=0;rods=1,0,0,0,0;baits=0,0,0,0,0;fishdex=nome:1|altro:0
 */
public class Game {

    private Zone zone;
    private Fishdex fishdex;
    private Inventory inventory;
    private int level;
    private boolean tutorialCompleted;

    public boolean isTutorialCompleted() { return tutorialCompleted; }
    public void setTutorialCompleted(boolean value) { tutorialCompleted = value; }

    public Game() {
        this.zone = Zone.PALAFITTA;
        this.fishdex = new Fishdex();
        this.inventory = new Inventory();
        this.level = 0;
    }

    public GameMemento createMemento() {
        StringBuilder sb = new StringBuilder();
        sb.append("zone=").append(zone.name());
        sb.append(";level=").append(level);
        sb.append(";rods=").append(joinFlags(inventory.getRods()));
        sb.append(";baits=").append(joinFlags(inventory.getBaits()));
        sb.append(";tutorialCompleted=").append(tutorialCompleted);
        sb.append(";fishdex=");
        boolean first = true;
        for (Map.Entry<String, Boolean> e : fishdex.getCaught().entrySet()) {
            if (!first) {
                sb.append('|');
            }
            sb.append(e.getKey()).append(':').append(e.getValue() ? '1' : '0');
            first = false;
        }
        return new GameMemento(sb.toString());
    }

    public void restore(GameMemento m) {
        List<Boolean> rods = new ArrayList<>();
        List<Boolean> baits = new ArrayList<>();
        Fishdex restoredFishdex = new Fishdex();
        tutorialCompleted = true; // I vecchi salvataggi sono partite gia' avviate.

        for (String field : m.getState().split(";")) {
            String[] kv = field.split("=", 2);
            String key = kv[0];
            String value = kv.length > 1 ? kv[1] : "";
            switch (key) {
                case "zone" -> zone = Zone.valueOf(value);
                case "level" -> level = Integer.parseInt(value);
                case "tutorialCompleted" -> tutorialCompleted = Boolean.parseBoolean(value);
                case "rods" -> rods = parseFlags(value);
                case "baits" -> baits = parseFlags(value);
                case "fishdex" -> {
                    if (!value.isEmpty()) {
                        for (String entry : value.split("\\|")) {
                            int sep = entry.lastIndexOf(':');
                            restoredFishdex.setCaught(entry.substring(0, sep), entry.endsWith("1"));
                        }
                    }
                }
                default -> { /* campo sconosciuto: ignorato */ }
            }
        }
        inventory = new Inventory(rods, baits);
        fishdex = restoredFishdex;
    }

    private static String joinFlags(List<Boolean> flags) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < flags.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(flags.get(i) ? '1' : '0');
        }
        return sb.toString();
    }

    private static List<Boolean> parseFlags(String value) {
        List<Boolean> flags = new ArrayList<>();
        if (!value.isEmpty()) {
            for (String f : value.split(",")) {
                flags.add("1".equals(f));
            }
        }
        return flags;
    }

    public Zone getZone() { return zone; }
    public void setZone(Zone zone) { this.zone = zone; }

    public Fishdex getFishdex() { return fishdex; }
    public void setFishdex(Fishdex fishdex) { this.fishdex = fishdex; }

    public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
}
