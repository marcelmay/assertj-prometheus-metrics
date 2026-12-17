package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link CounterSnapshot.CounterDataPointSnapshot}.
 *
 * @see CounterSnapshotAssert#dataPoint(io.prometheus.metrics.model.snapshots.Labels)
 * @see PrometheusAssertions#assertThat(CounterSnapshot.CounterDataPointSnapshot)
 */
public class CounterDataPointSnapshotAssert
        extends AbstractValueDataPointSnapshotAssert<CounterDataPointSnapshotAssert, CounterSnapshot.CounterDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the counter data point snapshot.
     */
    public CounterDataPointSnapshotAssert(CounterSnapshot.@Nullable CounterDataPointSnapshot actual) {
        super(actual, CounterDataPointSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link CounterSnapshot.CounterDataPointSnapshot}.
     *
     * @param actual the counter data point snapshot.
     * @return new assertion instance.
     */
    public static CounterDataPointSnapshotAssert assertThat(CounterSnapshot.@Nullable CounterDataPointSnapshot actual) {
        return new CounterDataPointSnapshotAssert(actual);
    }

    @Override
    protected double getValue() {
        return actual.getValue();
    }

    @Override
    protected @Nullable Exemplar getExemplar() {
        return actual.getExemplar();
    }
}
