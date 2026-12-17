package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link InfoSnapshot.InfoDataPointSnapshot}.
 *
 * @see InfoSnapshotAssert#dataPoint(io.prometheus.metrics.model.snapshots.Labels)
 * @see PrometheusAssertions#assertThat(InfoSnapshot.InfoDataPointSnapshot)
 */
public class InfoDataPointSnapshotAssert
        extends AbstractDataPointSnapshotAssert<InfoDataPointSnapshotAssert, InfoSnapshot.InfoDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the info data point snapshot.
     */
    public InfoDataPointSnapshotAssert(InfoSnapshot.@Nullable InfoDataPointSnapshot actual) {
        super(actual, InfoDataPointSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link InfoSnapshot.InfoDataPointSnapshot}.
     *
     * @param actual the info data point snapshot.
     * @return new assertion instance.
     */
    public static InfoDataPointSnapshotAssert assertThat(InfoSnapshot.@Nullable InfoDataPointSnapshot actual) {
        return new InfoDataPointSnapshotAssert(actual);
    }
}
