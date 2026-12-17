package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link CounterSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_counter");
 * PrometheusAssertions.assertThat(snapshot)
 *     .hasTypeOfCounter()
 *     .hasValue(labels("status", "ok"), 42d);
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfCounter()
 */
public class CounterSnapshotAssert extends AbstractCounterSnapshotAssert<CounterSnapshotAssert, CounterSnapshot> {

    /**
     * Creates a new assertion instance. Prefer {@link #assertThat(CounterSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfCounter()}.
     *
     * @param actual the counter snapshot.
     */
    public CounterSnapshotAssert(@Nullable CounterSnapshot actual) {
        super(actual, CounterSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link CounterSnapshot}.
     *
     * @param actual the counter snapshot.
     * @return new assertion instance.
     */
    public static CounterSnapshotAssert assertThat(@Nullable CounterSnapshot actual) {
        return new CounterSnapshotAssert(actual);
    }
}
