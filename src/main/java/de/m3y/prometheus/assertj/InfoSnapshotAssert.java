package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link InfoSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("jvm_runtime");
 * PrometheusAssertions.assertThat(snapshot)
 *     .hasTypeOfInfo()
 *     .hasLabels(labels("runtime", "...", "vendor", "...", "version", "..."));
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfInfo()
 */
public class InfoSnapshotAssert extends AbstractInfoSnapshotAssert<InfoSnapshotAssert, InfoSnapshot> {

    /**
     * Creates a new assertion instance. Prefer {@link #assertThat(InfoSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfInfo()}.
     *
     * @param actual the info snapshot.
     */
    public InfoSnapshotAssert(@Nullable InfoSnapshot actual) {
        super(actual, InfoSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link InfoSnapshot}.
     *
     * @param actual the info snapshot.
     * @return new assertion instance.
     */
    public static InfoSnapshotAssert assertThat(@Nullable InfoSnapshot actual) {
        return new InfoSnapshotAssert(actual);
    }
}
