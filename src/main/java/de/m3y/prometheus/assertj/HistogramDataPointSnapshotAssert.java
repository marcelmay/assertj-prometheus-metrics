package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link HistogramSnapshot.HistogramDataPointSnapshot}.
 *
 * @see HistogramSnapshotAssert#dataPoint(io.prometheus.metrics.model.snapshots.Labels)
 * @see PrometheusAssertions#assertThat(HistogramSnapshot.HistogramDataPointSnapshot)
 */
public class HistogramDataPointSnapshotAssert
        extends AbstractHistogramDataPointSnapshotAssert<HistogramDataPointSnapshotAssert, HistogramSnapshot.HistogramDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the histogram data point snapshot.
     */
    public HistogramDataPointSnapshotAssert(HistogramSnapshot.@Nullable HistogramDataPointSnapshot actual) {
        super(actual, HistogramDataPointSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link HistogramSnapshot.HistogramDataPointSnapshot}.
     *
     * @param actual the histogram data point snapshot.
     * @return new assertion instance.
     */
    public static HistogramDataPointSnapshotAssert assertThat(
            HistogramSnapshot.@Nullable HistogramDataPointSnapshot actual) {
        return new HistogramDataPointSnapshotAssert(actual);
    }
}
