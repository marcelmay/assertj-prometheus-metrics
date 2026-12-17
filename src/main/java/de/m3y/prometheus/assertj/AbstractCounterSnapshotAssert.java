package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Base AssertJ assertion for Prometheus {@link CounterSnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link CounterSnapshot} type.
 */
public abstract class AbstractCounterSnapshotAssert<
        SELF extends AbstractCounterSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends CounterSnapshot>
        extends AbstractValueSnapshotAssert<SELF, ACTUAL, CounterSnapshot.CounterDataPointSnapshot, CounterDataPointSnapshotAssert> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the counter snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractCounterSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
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

    @Override
    protected CounterDataPointSnapshotAssert createDataPointAssert(
            CounterSnapshot.@Nullable CounterDataPointSnapshot dataPoint) {
        return new CounterDataPointSnapshotAssert(dataPoint);
    }
}
