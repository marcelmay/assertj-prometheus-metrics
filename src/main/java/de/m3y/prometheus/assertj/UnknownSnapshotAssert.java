package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link UnknownSnapshot}.
 *
 * @see MetricSnapshotAssert#hasTypeOfUnknown()
 */
public class UnknownSnapshotAssert extends AbstractUnknownSnapshotAssert<UnknownSnapshotAssert, UnknownSnapshot> {

    /**
     * Creates a new assertion instance. Prefer {@link #assertThat(UnknownSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfUnknown()}.
     *
     * @param actual the unknown snapshot.
     */
    public UnknownSnapshotAssert(@Nullable UnknownSnapshot actual) {
        super(actual, UnknownSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link UnknownSnapshot}.
     *
     * @param actual the unknown snapshot.
     * @return new assertion instance.
     */
    public static UnknownSnapshotAssert assertThat(@Nullable UnknownSnapshot actual) {
        return new UnknownSnapshotAssert(actual);
    }
}
