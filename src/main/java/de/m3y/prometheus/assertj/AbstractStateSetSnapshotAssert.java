package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link StateSetSnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link StateSetSnapshot} type.
 */
public abstract class AbstractStateSetSnapshotAssert<
        SELF extends AbstractStateSetSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends StateSetSnapshot>
        extends AbstractMetricSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the state set snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractStateSetSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Navigates to the unlabeled state set data point assertion.
     *
     * @return the {@link StateSetDataPointSnapshotAssert}.
     */
    public StateSetDataPointSnapshotAssert dataPoint() {
        return dataPoint(Labels.EMPTY);
    }

    /**
     * Navigates to the state set data point assertion matching {@code labels}.
     *
     * @param labels the expected labels.
     * @return the {@link StateSetDataPointSnapshotAssert}.
     */
    public StateSetDataPointSnapshotAssert dataPoint(Labels labels) {
        Objects.requireNonNull(labels, "labels must not be null");
        isNotNull();
        StateSetSnapshot.StateSetDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        return extracting(ignored -> dp, StateSetDataPointSnapshotAssert::new).withMetricName(metricName());
    }

    /**
     * Navigates to the state set data point assertion matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @return the {@link StateSetDataPointSnapshotAssert}.
     */
    public StateSetDataPointSnapshotAssert dataPoint(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        StateSetSnapshot.StateSetDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        return extracting(ignored -> dp, StateSetDataPointSnapshotAssert::new).withMetricName(metricName());
    }

    /**
     * Runs scoped assertions on the unlabeled state set data point.
     *
     * @param dataPointAssert callback receiving the {@link StateSetDataPointSnapshotAssert}.
     * @return {@code this} assertion object.
     */
    public SELF forUnlabeled(Consumer<? super StateSetDataPointSnapshotAssert> dataPointAssert) {
        return forLabels(Labels.EMPTY, dataPointAssert);
    }

    /**
     * Runs scoped assertions on the state set data point matching {@code labels}.
     *
     * @param labels          the expected labels.
     * @param dataPointAssert callback receiving the {@link StateSetDataPointSnapshotAssert}.
     * @return {@code this} assertion object.
     */
    public SELF forLabels(Labels labels, Consumer<? super StateSetDataPointSnapshotAssert> dataPointAssert) {
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(dataPointAssert, "dataPointAssert must not be null");
        isNotNull();
        StateSetSnapshot.StateSetDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        StateSetDataPointSnapshotAssert dpa = extracting(ignored -> dp, StateSetDataPointSnapshotAssert::new)
                .withMetricName(metricName());
        dataPointAssert.accept(dpa);
        return myself;
    }

    /**
     * Runs scoped assertions on the state set data point matching positional {@code labelValues}.
     *
     * @param labelValues     the expected label values.
     * @param dataPointAssert callback receiving the {@link StateSetDataPointSnapshotAssert}.
     * @return {@code this} assertion object.
     */
    public SELF forLabelValues(List<String> labelValues, Consumer<? super StateSetDataPointSnapshotAssert> dataPointAssert) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(dataPointAssert, "dataPointAssert must not be null");
        isNotNull();
        StateSetSnapshot.StateSetDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        StateSetDataPointSnapshotAssert dpa = extracting(ignored -> dp, StateSetDataPointSnapshotAssert::new)
                .withMetricName(metricName());
        dataPointAssert.accept(dpa);
        return myself;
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
        Objects.requireNonNull(stateName, "stateName must not be null");
        return forLabels(labels, dp -> dp.hasState(stateName, expectedValue));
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
        Objects.requireNonNull(stateName, "stateName must not be null");
        return forLabelValues(labelValues, dp -> dp.hasState(stateName, expectedValue));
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

    /**
     * Verifies the exact state names defined on the unlabeled data point (order-independent).
     *
     * @param expectedStates the expected state names.
     * @return {@code this} assertion object.
     */
    public SELF hasStates(String... expectedStates) {
        return hasStates(Labels.EMPTY, expectedStates);
    }

    /**
     * Verifies the exact state names defined on the data point matching {@code labels} (order-independent).
     *
     * @param labels         the expected labels.
     * @param expectedStates the expected state names.
     * @return {@code this} assertion object.
     */
    public SELF hasStates(Labels labels, String... expectedStates) {
        Objects.requireNonNull(expectedStates, "expectedStates must not be null");
        return forLabels(labels, dp -> dp.hasStates(expectedStates));
    }

    /**
     * Verifies that exactly the given states are {@code true} on the unlabeled data point (order-independent).
     *
     * @param expectedTrueStates the expected {@code true} state names.
     * @return {@code this} assertion object.
     */
    public SELF hasOnlyTrueStates(String... expectedTrueStates) {
        return hasOnlyTrueStates(Labels.EMPTY, expectedTrueStates);
    }

    /**
     * Verifies that exactly the given states are {@code true} on the data point matching {@code labels}
     * (order-independent).
     *
     * @param labels             the expected labels.
     * @param expectedTrueStates the expected {@code true} state names.
     * @return {@code this} assertion object.
     */
    public SELF hasOnlyTrueStates(Labels labels, String... expectedTrueStates) {
        Objects.requireNonNull(expectedTrueStates, "expectedTrueStates must not be null");
        return forLabels(labels, dp -> dp.hasOnlyTrueStates(expectedTrueStates));
    }
}
