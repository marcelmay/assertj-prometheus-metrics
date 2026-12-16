package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.SummarySnapshot;

/**
 * AssertJ support for {@link SummarySnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_summary");
 * MetricSnapshotAssert.assertThat(snapshot)
 *     .hasTypeOfSummary()
 *     .hasSum(70)
 *     .hasCount(5)
 *     .hasQuantile(0.5, 10)
 *     .hasQuantile(0.9, 20);
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfSummary()
 */
public class SummarySnapshotAssert extends AbstractSummarySnapshotAssert<SummarySnapshotAssert> {

    /**
     * Creates a new assertion instance. Use {@link #assertThat(SummarySnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfSummary()}.
     *
     * @param actual the summary snapshot.
     */
    protected SummarySnapshotAssert(SummarySnapshot actual) {
        super(actual, SummarySnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link SummarySnapshot}.
     *
     * @param actual the summary snapshot.
     * @return new assertion instance.
     */
    public static SummarySnapshotAssert assertThat(SummarySnapshot actual) {
        return new SummarySnapshotAssert(actual);
    }
}
