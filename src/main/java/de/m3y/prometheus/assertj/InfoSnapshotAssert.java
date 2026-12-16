package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.InfoSnapshot;

/**
 * AssertJ support for {@link InfoSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("jvm_runtime");
 * MetricSnapshotAssert.assertThat(snapshot)
 *     .hasTypeOfInfo()
 *     .hasLabels(labels("runtime", "...", "vendor", "...", "version", "..."));
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfInfo()
 */
public class InfoSnapshotAssert extends AbstractInfoSnapshotAssert<InfoSnapshotAssert> {

    /**
     * Creates a new assertion instance. Use {@link #assertThat(InfoSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfInfo()}.
     *
     * @param actual the info snapshot.
     */
    protected InfoSnapshotAssert(InfoSnapshot actual) {
        super(actual, InfoSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link InfoSnapshot}.
     *
     * @param actual the info snapshot.
     * @return new assertion instance.
     */
    public static InfoSnapshotAssert assertThat(InfoSnapshot actual) {
        return new InfoSnapshotAssert(actual);
    }
}
