package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.DataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import org.assertj.core.api.DoubleAssert;

import java.util.List;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for single-value {@link MetricSnapshot}s (Counter, Gauge, Unknown)
 * whose data points expose a {@code double} value.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link MetricSnapshot} type.
 * @param <DP>     the concrete {@link DataPointSnapshot} type.
 */
public abstract class AbstractValueSnapshotAssert<
        SELF extends AbstractValueSnapshotAssert<SELF, ACTUAL, DP>,
        ACTUAL extends MetricSnapshot,
        DP extends DataPointSnapshot>
        extends AbstractMetricSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the metric snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractValueSnapshotAssert(ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Returns the typed data points from {@code actual}.
     *
     * @return the list of data points.
     */
    protected abstract List<DP> getValueDataPoints();

    /**
     * Extracts the numeric value from a data point.
     *
     * @param dataPoint the data point.
     * @return the data point's {@code double} value.
     */
    protected abstract double getValue(DP dataPoint);

    /**
     * Verifies the unlabeled metric value.
     *
     * @param value the expected value.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(double value) {
        return hasValue(Labels.EMPTY, doubleEqualTo(value));
    }

    /**
     * Verifies the unlabeled metric value using a custom {@link DoubleAssert}.
     *
     * @param valueAssert assertion for value, e.g. {@code da -> da.isCloseTo(10.0, withinPercentage(20d))}.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(Consumer<? super DoubleAssert> valueAssert) {
        return hasValue(Labels.EMPTY, valueAssert);
    }

    /**
     * Verifies the metric value for the given {@link Labels}.
     *
     * @param labels the expected labels.
     * @param value  the expected value.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(Labels labels, double value) {
        return hasValue(labels, doubleEqualTo(value));
    }

    /**
     * Verifies the metric value for the given {@link Labels} using a custom {@link DoubleAssert}.
     *
     * @param labels      the expected labels.
     * @param valueAssert assertion for value, e.g. {@code da -> da.isCloseTo(10.0, withinPercentage(20d))}.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(Labels labels, Consumer<? super DoubleAssert> valueAssert) {
        isNotNull();
        DP dp = findDataPoint(getValueDataPoints(), labels);
        assertDoubleValue("value", dp.getLabels(), getValue(dp), valueAssert);
        return myself;
    }

    /**
     * Verifies the metric value for the given positional label values
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @param value       the expected value.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(List<String> labelValues, double value) {
        return hasValue(labelValues, doubleEqualTo(value));
    }

    /**
     * Verifies the metric value for the given positional label values
     * (ordered by alphabetically sorted label names) using a custom {@link DoubleAssert}.
     *
     * @param labelValues the expected label values.
     * @param valueAssert assertion for value, e.g. {@code da -> da.isCloseTo(10.0, withinPercentage(20d))}.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(List<String> labelValues, Consumer<? super DoubleAssert> valueAssert) {
        isNotNull();
        DP dp = findDataPoint(getValueDataPoints(), labelValues);
        assertDoubleValue("value", dp.getLabels(), getValue(dp), valueAssert);
        return myself;
    }
}
