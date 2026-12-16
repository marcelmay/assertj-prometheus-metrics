package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.GaugeSnapshot;

import java.util.List;

/**
 * Base AssertJ assertion for Prometheus {@link GaugeSnapshot}s.
 *
 * @param <SELF> the self type for fluent chaining.
 */
public abstract class AbstractGaugeSnapshotAssert<SELF extends AbstractGaugeSnapshotAssert<SELF>>
        extends AbstractValueSnapshotAssert<SELF, GaugeSnapshot, GaugeSnapshot.GaugeDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the gauge snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractGaugeSnapshotAssert(GaugeSnapshot actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    protected List<GaugeSnapshot.GaugeDataPointSnapshot> getValueDataPoints() {
        return actual.getDataPoints();
    }

    @Override
    protected double getValue(GaugeSnapshot.GaugeDataPointSnapshot dataPoint) {
        return dataPoint.getValue();
    }
}
