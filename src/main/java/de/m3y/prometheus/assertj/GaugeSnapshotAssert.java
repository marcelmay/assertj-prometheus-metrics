package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.GaugeSnapshot;

/**
 * AssertJ support for {@link GaugeSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_gauge");
 * MetricSnapshotAssert.assertThat(snapshot)
 *     .hasTypeOfGauge()
 *     .hasValue(labels("env", "prod"), 42d);
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfGauge()
 */
public class GaugeSnapshotAssert extends AbstractGaugeSnapshotAssert<GaugeSnapshotAssert> {

    /**
     * Creates a new assertion instance. Use {@link #assertThat(GaugeSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfGauge()}.
     *
     * @param actual the gauge snapshot.
     */
    protected GaugeSnapshotAssert(GaugeSnapshot actual) {
        super(actual, GaugeSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link GaugeSnapshot}.
     *
     * @param actual the gauge snapshot.
     * @return new assertion instance.
     */
    public static GaugeSnapshotAssert assertThat(GaugeSnapshot actual) {
        return new GaugeSnapshotAssert(actual);
    }
}
