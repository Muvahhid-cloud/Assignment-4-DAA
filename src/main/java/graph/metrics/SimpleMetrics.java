package graph.metrics;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple metrics: counters + single timer.
 */
public class SimpleMetrics implements Metrics {
    private final Map<String, Long> counters = new HashMap<>();
    private long start = 0;
    private long elapsed = 0;

    @Override
    public void startTimer() { start = System.nanoTime(); }

    @Override
    public void stopTimer() { elapsed = System.nanoTime() - start; }

    @Override
    public long elapsedNanos() { return elapsed; }

    @Override
    public void inc(String counter) {
        counters.put(counter, counters.getOrDefault(counter, 0L) + 1);
    }

    @Override
    public long get(String counter) {
        return counters.getOrDefault(counter, 0L);
    }

    public Map<String, Long> snapshot() { return new HashMap<>(counters); }
}
