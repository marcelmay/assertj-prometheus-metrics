package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link StateSetSnapshot}.
 * <p>
 * Usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("feature_flags");
 * PrometheusAssertions.assertThat(snapshot)
 *     .hasTypeOfStateSet()
 *     .hasStateTrue("dark_mode")
 *     .hasStateFalse("beta");
 * }</pre>
 *
 * @see MetricSnapshotAssert#hasTypeOfStateSet()
 */
public class StateSetSnapshotAssert extends AbstractStateSetSnapshotAssert<StateSetSnapshotAssert, StateSetSnapshot> {

    /**
     * Creates a new assertion instance. Prefer {@link #assertThat(StateSetSnapshot)} or
     * {@link MetricSnapshotAssert#hasTypeOfStateSet()}.
     *
     * @param actual the state set snapshot.
     */
    public StateSetSnapshotAssert(@Nullable StateSetSnapshot actual) {
        super(actual, StateSetSnapshotAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link StateSetSnapshot}.
     *
     * @param actual the state set snapshot.
     * @return new assertion instance.
     */
    public static StateSetSnapshotAssert assertThat(@Nullable StateSetSnapshot actual) {
        return new StateSetSnapshotAssert(actual);
    }
}
