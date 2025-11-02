package graph.metrics;

/**
 * Metrics instrumentation interface.
 */
public interface Metrics {
    void startTimer();
    void stopTimer();
    long elapsedNanos();
    void inc(String counter);
    long get(String counter);
}
