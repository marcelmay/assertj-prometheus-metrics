package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Base AssertJ assertion for Prometheus {@link GaugeSnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link GaugeSnapshot} type.
 */
public abstract class AbstractGaugeSnapshotAssert<
        SELF extends AbstractGaugeSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends GaugeSnapshot>
        extends AbstractValueSnapshotAssert<SELF, ACTUAL, GaugeSnapshot.GaugeDataPointSnapshot, GaugeDataPointSnapshotAssert> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the gauge snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractGaugeSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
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

    @Override
    protected GaugeDataPointSnapshotAssert createDataPointAssert(
            GaugeSnapshot.@Nullable GaugeDataPointSnapshot dataPoint) {
        return new GaugeDataPointSnapshotAssert(dataPoint);
    }
}
