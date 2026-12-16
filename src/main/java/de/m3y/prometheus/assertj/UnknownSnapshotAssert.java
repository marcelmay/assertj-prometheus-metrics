package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.UnknownSnapshot;

/**
 * AssertJ support for {@link UnknownSnapshot}.
 *
 * @see MetricSnapshotAssert#hasTypeOfUnknown()
 */
public class UnknownSnapshotAssert extends AbstractUnknownSnapshotAssert<UnknownSnapshotAssert> {

    /**
     * Creates a new assertion instance. Use {@link #assertThat(UnknownSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfUnknown()}.
     *
     * @param actual the unknown snapshot.
     */
    protected UnknownSnapshotAssert(UnknownSnapshot actual) {
        super(actual, UnknownSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link UnknownSnapshot}.
     *
     * @param actual the unknown snapshot.
     * @return new assertion instance.
     */
    public static UnknownSnapshotAssert assertThat(UnknownSnapshot actual) {
        return new UnknownSnapshotAssert(actual);
    }
}
