package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link UnknownSnapshot.UnknownDataPointSnapshot}.
 *
 * @see UnknownSnapshotAssert#dataPoint(io.prometheus.metrics.model.snapshots.Labels)
 * @see PrometheusAssertions#assertThat(UnknownSnapshot.UnknownDataPointSnapshot)
 */
public class UnknownDataPointSnapshotAssert
        extends AbstractValueDataPointSnapshotAssert<UnknownDataPointSnapshotAssert, UnknownSnapshot.UnknownDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the unknown data point snapshot.
     */
    public UnknownDataPointSnapshotAssert(UnknownSnapshot.@Nullable UnknownDataPointSnapshot actual) {
        super(actual, UnknownDataPointSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link UnknownSnapshot.UnknownDataPointSnapshot}.
     *
     * @param actual the unknown data point snapshot.
     * @return new assertion instance.
     */
    public static UnknownDataPointSnapshotAssert assertThat(UnknownSnapshot.@Nullable UnknownDataPointSnapshot actual) {
        return new UnknownDataPointSnapshotAssert(actual);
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
