package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.UnknownSnapshot;

import java.util.List;

/**
 * Base AssertJ assertion for Prometheus {@link UnknownSnapshot}s.
 *
 * @param <SELF> the self type for fluent chaining.
 */
public abstract class AbstractUnknownSnapshotAssert<SELF extends AbstractUnknownSnapshotAssert<SELF>>
        extends AbstractValueSnapshotAssert<SELF, UnknownSnapshot, UnknownSnapshot.UnknownDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the unknown snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractUnknownSnapshotAssert(UnknownSnapshot actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    protected List<UnknownSnapshot.UnknownDataPointSnapshot> getValueDataPoints() {
        return actual.getDataPoints();
    }

    @Override
    protected double getValue(UnknownSnapshot.UnknownDataPointSnapshot dataPoint) {
        return dataPoint.getValue();
    }
}
