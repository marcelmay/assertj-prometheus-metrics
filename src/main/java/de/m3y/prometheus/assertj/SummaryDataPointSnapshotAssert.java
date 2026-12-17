package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link SummarySnapshot.SummaryDataPointSnapshot}.
 *
 * @see SummarySnapshotAssert#dataPoint(io.prometheus.metrics.model.snapshots.Labels)
 * @see PrometheusAssertions#assertThat(SummarySnapshot.SummaryDataPointSnapshot)
 */
public class SummaryDataPointSnapshotAssert
        extends AbstractSummaryDataPointSnapshotAssert<SummaryDataPointSnapshotAssert, SummarySnapshot.SummaryDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the summary data point snapshot.
     */
    public SummaryDataPointSnapshotAssert(SummarySnapshot.@Nullable SummaryDataPointSnapshot actual) {
        super(actual, SummaryDataPointSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link SummarySnapshot.SummaryDataPointSnapshot}.
     *
     * @param actual the summary data point snapshot.
     * @return new assertion instance.
     */
    public static SummaryDataPointSnapshotAssert assertThat(
            SummarySnapshot.@Nullable SummaryDataPointSnapshot actual) {
        return new SummaryDataPointSnapshotAssert(actual);
    }
}
