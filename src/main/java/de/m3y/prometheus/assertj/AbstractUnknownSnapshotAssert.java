package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Base AssertJ assertion for Prometheus {@link UnknownSnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link UnknownSnapshot} type.
 */
public abstract class AbstractUnknownSnapshotAssert<
        SELF extends AbstractUnknownSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends UnknownSnapshot>
        extends AbstractValueSnapshotAssert<SELF, ACTUAL, UnknownSnapshot.UnknownDataPointSnapshot, UnknownDataPointSnapshotAssert> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the unknown snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractUnknownSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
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

    @Override
    protected UnknownDataPointSnapshotAssert createDataPointAssert(
            UnknownSnapshot.@Nullable UnknownDataPointSnapshot dataPoint) {
        return new UnknownDataPointSnapshotAssert(dataPoint);
    }
}
