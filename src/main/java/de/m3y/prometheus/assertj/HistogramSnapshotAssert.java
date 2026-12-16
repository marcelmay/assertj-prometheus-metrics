package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.HistogramSnapshot;

/**
 * AssertJ support for {@link HistogramSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_histogram");
 * MetricSnapshotAssert.assertThat(snapshot)
 *     .hasTypeOfHistogram()
 *     .hasBucketCount(10, 1)
 *     .hasBucketCount(20, 3)
 *     .hasCount(4)
 *     .hasSum(80);
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfHistogram()
 */
public class HistogramSnapshotAssert extends AbstractHistogramSnapshotAssert<HistogramSnapshotAssert> {

    /**
     * Creates a new assertion instance. Use {@link #assertThat(HistogramSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfHistogram()}.
     *
     * @param actual the histogram snapshot.
     */
    protected HistogramSnapshotAssert(HistogramSnapshot actual) {
        super(actual, HistogramSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link HistogramSnapshot}.
     *
     * @param actual the histogram snapshot.
     * @return new assertion instance.
     */
    public static HistogramSnapshotAssert assertThat(HistogramSnapshot actual) {
        return new HistogramSnapshotAssert(actual);
    }
}
