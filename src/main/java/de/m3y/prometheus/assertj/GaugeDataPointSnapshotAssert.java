package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link GaugeSnapshot.GaugeDataPointSnapshot}.
 *
 * @see GaugeSnapshotAssert#dataPoint(io.prometheus.metrics.model.snapshots.Labels)
 * @see PrometheusAssertions#assertThat(GaugeSnapshot.GaugeDataPointSnapshot)
 */
public class GaugeDataPointSnapshotAssert
        extends AbstractValueDataPointSnapshotAssert<GaugeDataPointSnapshotAssert, GaugeSnapshot.GaugeDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the gauge data point snapshot.
     */
    public GaugeDataPointSnapshotAssert(GaugeSnapshot.@Nullable GaugeDataPointSnapshot actual) {
        super(actual, GaugeDataPointSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link GaugeSnapshot.GaugeDataPointSnapshot}.
     *
     * @param actual the gauge data point snapshot.
     * @return new assertion instance.
     */
    public static GaugeDataPointSnapshotAssert assertThat(GaugeSnapshot.@Nullable GaugeDataPointSnapshot actual) {
        return new GaugeDataPointSnapshotAssert(actual);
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
