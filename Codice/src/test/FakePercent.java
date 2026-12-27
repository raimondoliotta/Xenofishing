package test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.IntSupplier;

/** Restituisce i numeri scelti dal test, uno alla volta. Se finiscono, il test ha estratto troppo. */
public final class FakePercent implements IntSupplier {
    private final Deque<Integer> values = new ArrayDeque<>();

    public FakePercent(int... numbers) {
        for (int number : numbers) values.add(number);
    }

    @Override public int getAsInt() { return values.remove(); }
}
