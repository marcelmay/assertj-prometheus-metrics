package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link GaugeSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_gauge");
 * PrometheusAssertions.assertThat(snapshot)
 *     .hasTypeOfGauge()
 *     .hasValue(labels("env", "prod"), 42d);
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfGauge()
 */
public class GaugeSnapshotAssert extends AbstractGaugeSnapshotAssert<GaugeSnapshotAssert, GaugeSnapshot> {

    /**
     * Creates a new assertion instance. Prefer {@link #assertThat(GaugeSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfGauge()}.
     *
     * @param actual the gauge snapshot.
     */
    public GaugeSnapshotAssert(@Nullable GaugeSnapshot actual) {
        super(actual, GaugeSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link GaugeSnapshot}.
     *
     * @param actual the gauge snapshot.
     * @return new assertion instance.
     */
    public static GaugeSnapshotAssert assertThat(@Nullable GaugeSnapshot actual) {
        return new GaugeSnapshotAssert(actual);
    }
}
