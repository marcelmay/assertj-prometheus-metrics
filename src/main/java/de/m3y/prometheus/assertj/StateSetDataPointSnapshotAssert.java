package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link StateSetSnapshot.StateSetDataPointSnapshot}.
 *
 * @see StateSetSnapshotAssert#dataPoint(io.prometheus.metrics.model.snapshots.Labels)
 * @see PrometheusAssertions#assertThat(StateSetSnapshot.StateSetDataPointSnapshot)
 */
public class StateSetDataPointSnapshotAssert
        extends AbstractStateSetDataPointSnapshotAssert<StateSetDataPointSnapshotAssert, StateSetSnapshot.StateSetDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the state set data point snapshot.
     */
    public StateSetDataPointSnapshotAssert(StateSetSnapshot.@Nullable StateSetDataPointSnapshot actual) {
        super(actual, StateSetDataPointSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link StateSetSnapshot.StateSetDataPointSnapshot}.
     *
     * @param actual the state set data point snapshot.
     * @return new assertion instance.
     */
    public static StateSetDataPointSnapshotAssert assertThat(
            StateSetSnapshot.@Nullable StateSetDataPointSnapshot actual) {
        return new StateSetDataPointSnapshotAssert(actual);
    }
}
