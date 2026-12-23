package test;

import fishing.CatchEvent;
import fishing.CatchListener;
import java.util.ArrayList;
import java.util.List;

public final class FakeCatchListener implements CatchListener {
    private final List<CatchEvent> received = new ArrayList<>();

    @Override public void onCatch(CatchEvent event) { received.add(event); }
    public List<CatchEvent> getReceived() { return List.copyOf(received); }
}
