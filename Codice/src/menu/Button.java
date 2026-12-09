package menu;

/** Publisher dell'Observer: un pulsante del menu indipendente da Swing. */
public class Button {

    private String label;

    public void setLabel(String label) { this.label = label; }
    private ButtonListener listener;
    private boolean enabled = true;

    public Button(String label) {
        this.label = label;
    }

    public void subscribe(ButtonListener l) {
        this.listener = l;
    }

    /** Simula il click: se il pulsante e' abilitato avvisa il listener. */
    public void click() {
        if (enabled) {
            notifyListener();
        }
    }

    private void notifyListener() {
        if (listener != null) {
            listener.update(this);
        }
    }

    public String getLabel() {
        return label;
    }

    public void setEnabled(boolean e) {
        this.enabled = e;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
