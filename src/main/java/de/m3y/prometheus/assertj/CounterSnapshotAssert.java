package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.CounterSnapshot;

/**
 * AssertJ support for {@link CounterSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_counter");
 * MetricSnapshotAssert.assertThat(snapshot)
 *     .hasTypeOfCounter()
 *     .hasValue(labels("status", "ok"), 42d);
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfCounter()
 */
public class CounterSnapshotAssert extends AbstractCounterSnapshotAssert<CounterSnapshotAssert> {

    /**
     * Creates a new assertion instance. Use {@link #assertThat(CounterSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfCounter()}.
     *
     * @param actual the counter snapshot.
     */
    protected CounterSnapshotAssert(CounterSnapshot actual) {
        super(actual, CounterSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link CounterSnapshot}.
     *
     * @param actual the counter snapshot.
     * @return new assertion instance.
     */
    public static CounterSnapshotAssert assertThat(CounterSnapshot actual) {
        return new CounterSnapshotAssert(actual);
    }
}
