package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link HistogramSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_histogram");
 * PrometheusAssertions.assertThat(snapshot)
 *     .hasTypeOfHistogram()
 *     .hasBucketCount(10, 1)
 *     .hasBucketCount(20, 3)
 *     .hasCount(4)
 *     .hasSum(80);
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfHistogram()
 */
public class HistogramSnapshotAssert extends AbstractHistogramSnapshotAssert<HistogramSnapshotAssert, HistogramSnapshot> {

    /**
     * Creates a new assertion instance. Prefer {@link #assertThat(HistogramSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfHistogram()}.
     *
     * @param actual the histogram snapshot.
     */
    public HistogramSnapshotAssert(@Nullable HistogramSnapshot actual) {
        super(actual, HistogramSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link HistogramSnapshot}.
     *
     * @param actual the histogram snapshot.
     * @return new assertion instance.
     */
    public static HistogramSnapshotAssert assertThat(@Nullable HistogramSnapshot actual) {
        return new HistogramSnapshotAssert(actual);
    }
}
