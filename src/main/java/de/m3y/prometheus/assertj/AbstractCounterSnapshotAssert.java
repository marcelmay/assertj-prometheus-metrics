package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.CounterSnapshot;

import java.util.List;

/**
 * Base AssertJ assertion for Prometheus {@link CounterSnapshot}s.
 *
 * @param <SELF> the self type for fluent chaining.
 */
public abstract class AbstractCounterSnapshotAssert<SELF extends AbstractCounterSnapshotAssert<SELF>>
        extends AbstractValueSnapshotAssert<SELF, CounterSnapshot, CounterSnapshot.CounterDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the counter snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractCounterSnapshotAssert(CounterSnapshot actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    protected List<CounterSnapshot.CounterDataPointSnapshot> getValueDataPoints() {
        return actual.getDataPoints();
    }

    @Override
    protected double getValue(CounterSnapshot.CounterDataPointSnapshot dataPoint) {
        return dataPoint.getValue();
    }
}
