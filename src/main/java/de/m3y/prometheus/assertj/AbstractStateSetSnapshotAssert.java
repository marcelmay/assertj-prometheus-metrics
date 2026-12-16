package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.StateSetSnapshot;

import java.util.List;
import java.util.Objects;

/**
 * Base AssertJ assertion for Prometheus {@link StateSetSnapshot}s.
 *
 * @param <SELF> the self type for fluent chaining.
 */
public abstract class AbstractStateSetSnapshotAssert<SELF extends AbstractStateSetSnapshotAssert<SELF>>
        extends AbstractMetricSnapshotAssert<SELF, StateSetSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the state set snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractStateSetSnapshotAssert(StateSetSnapshot actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Verifies the state value for the unlabeled data point.
     *
     * @param stateName     the state name.
     * @param expectedValue the expected boolean state.
     * @return {@code this} assertion object.
     */
    public SELF hasState(String stateName, boolean expectedValue) {
        return hasState(Labels.EMPTY, stateName, expectedValue);
    }

    /**
     * Verifies that the given state is {@code true} for the unlabeled data point.
     *
     * @param stateName the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateTrue(String stateName) {
        return hasState(Labels.EMPTY, stateName, true);
    }

    /**
     * Verifies that the given state is {@code false} for the unlabeled data point.
     *
     * @param stateName the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateFalse(String stateName) {
        return hasState(Labels.EMPTY, stateName, false);
    }

    /**
     * Verifies the state value for the data point matching {@code labels}.
     *
     * @param labels        the expected labels.
     * @param stateName     the state name.
     * @param expectedValue the expected boolean state.
     * @return {@code this} assertion object.
     */
    public SELF hasState(Labels labels, String stateName, boolean expectedValue) {
        isNotNull();
        StateSetSnapshot.StateSetDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        assertState(dp, stateName, expectedValue);
        return myself;
    }

    /**
     * Verifies that the given state is {@code true} for the data point matching {@code labels}.
     *
     * @param labels    the expected labels.
     * @param stateName the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateTrue(Labels labels, String stateName) {
        return hasState(labels, stateName, true);
    }

    /**
     * Verifies that the given state is {@code false} for the data point matching {@code labels}.
     *
     * @param labels    the expected labels.
     * @param stateName the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateFalse(Labels labels, String stateName) {
        return hasState(labels, stateName, false);
    }

    /**
     * Verifies the state value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues   the expected label values.
     * @param stateName     the state name.
     * @param expectedValue the expected boolean state.
     * @return {@code this} assertion object.
     */
    public SELF hasState(List<String> labelValues, String stateName, boolean expectedValue) {
        isNotNull();
        StateSetSnapshot.StateSetDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertState(dp, stateName, expectedValue);
        return myself;
    }

    /**
     * Verifies that the given state is {@code true} for the data point matching positional {@code labelValues}.
     *
     * @param labelValues the expected label values.
     * @param stateName   the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateTrue(List<String> labelValues, String stateName) {
        return hasState(labelValues, stateName, true);
    }

    /**
     * Verifies that the given state is {@code false} for the data point matching positional {@code labelValues}.
     *
     * @param labelValues the expected label values.
     * @param stateName   the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateFalse(List<String> labelValues, String stateName) {
        return hasState(labelValues, stateName, false);
    }

    private void assertState(StateSetSnapshot.StateSetDataPointSnapshot dp, String stateName, boolean expectedValue) {
        Objects.requireNonNull(stateName, "stateName must not be null");
        for (int i = 0; i < dp.size(); i++) {
            if (dp.getName(i).equals(stateName)) {
                boolean actualValue = dp.isTrue(i);
                if (actualValue != expectedValue) {
                    failWithMessage("Expected state <%s> for %s%s to be <%s> but was <%s>",
                            stateName, metricName(), formatLabels(dp.getLabels()), expectedValue, actualValue);
                }
                return;
            }
        }
        failWithMessage("Expected state <%s> for %s%s, but state was not found in data point:\n%s",
                stateName, metricName(), formatLabels(dp.getLabels()), toPrettyString(List.of(dp)));
    }
}
