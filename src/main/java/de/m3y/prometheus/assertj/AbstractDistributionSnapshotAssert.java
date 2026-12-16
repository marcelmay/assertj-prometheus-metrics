package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.DistributionDataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;

import java.util.List;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for distribution-based {@link MetricSnapshot}s (Summary and Histogram)
 * that expose {@code sum} and {@code count} on {@link DistributionDataPointSnapshot}.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link MetricSnapshot} type.
 * @param <DP>     the concrete {@link DistributionDataPointSnapshot} type.
 */
public abstract class AbstractDistributionSnapshotAssert<
        SELF extends AbstractDistributionSnapshotAssert<SELF, ACTUAL, DP>,
        ACTUAL extends MetricSnapshot,
        DP extends DistributionDataPointSnapshot>
        extends AbstractMetricSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the distribution metric snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractDistributionSnapshotAssert(ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Returns the typed distribution data points from {@code actual}.
     *
     * @return the list of distribution data points.
     */
    protected abstract List<DP> getDistributionDataPoints();

    /**
     * Verifies the unlabeled sum value.
     *
     * @param value the expected sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(double value) {
        return hasSum(Labels.EMPTY, doubleEqualTo(value));
    }

    /**
     * Verifies the unlabeled sum value using a custom {@link DoubleAssert}.
     *
     * @param valueAssert assertion for the sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(Consumer<? super DoubleAssert> valueAssert) {
        return hasSum(Labels.EMPTY, valueAssert);
    }

    /**
     * Verifies the sum value for the data point matching {@code labels}.
     *
     * @param labels the expected labels.
     * @param value  the expected sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(Labels labels, double value) {
        return hasSum(labels, doubleEqualTo(value));
    }

    /**
     * Verifies the sum value for the data point matching {@code labels} using a custom {@link DoubleAssert}.
     *
     * @param labels      the expected labels.
     * @param valueAssert assertion for the sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(Labels labels, Consumer<? super DoubleAssert> valueAssert) {
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labels);
        assertSum(dp, valueAssert);
        return myself;
    }

    /**
     * Verifies the sum value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @param value       the expected sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(List<String> labelValues, double value) {
        return hasSum(labelValues, doubleEqualTo(value));
    }

    /**
     * Verifies the sum value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names) using a custom {@link DoubleAssert}.
     *
     * @param labelValues the expected label values.
     * @param valueAssert assertion for the sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(List<String> labelValues, Consumer<? super DoubleAssert> valueAssert) {
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labelValues);
        assertSum(dp, valueAssert);
        return myself;
    }

    /**
     * Verifies the unlabeled count value.
     *
     * @param value the expected count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(long value) {
        return hasCount(Labels.EMPTY, la -> la.isEqualTo(value));
    }

    /**
     * Verifies the unlabeled count value using a custom {@link LongAssert}.
     *
     * @param valueAssert assertion for the count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(Consumer<? super LongAssert> valueAssert) {
        return hasCount(Labels.EMPTY, valueAssert);
    }

    /**
     * Verifies the count value for the data point matching {@code labels}.
     *
     * @param labels the expected labels.
     * @param value  the expected count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(Labels labels, long value) {
        return hasCount(labels, la -> la.isEqualTo(value));
    }

    /**
     * Verifies the count value for the data point matching {@code labels} using a custom {@link LongAssert}.
     *
     * @param labels      the expected labels.
     * @param valueAssert assertion for the count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(Labels labels, Consumer<? super LongAssert> valueAssert) {
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labels);
        assertCount(dp, valueAssert);
        return myself;
    }

    /**
     * Verifies the count value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @param value       the expected count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(List<String> labelValues, long value) {
        return hasCount(labelValues, la -> la.isEqualTo(value));
    }

    /**
     * Verifies the count value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names) using a custom {@link LongAssert}.
     *
     * @param labelValues the expected label values.
     * @param valueAssert assertion for the count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(List<String> labelValues, Consumer<? super LongAssert> valueAssert) {
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labelValues);
        assertCount(dp, valueAssert);
        return myself;
    }

    private void assertSum(DP dp, Consumer<? super DoubleAssert> valueAssert) {
        if (!dp.hasSum()) {
            failWithMessage("Expected %s%s to have a sum, but none was recorded",
                    metricName(), formatLabels(dp.getLabels()));
        }
        assertDoubleValue("sum", dp.getLabels(), dp.getSum(), valueAssert);
    }

    private void assertCount(DP dp, Consumer<? super LongAssert> valueAssert) {
        if (!dp.hasCount()) {
            failWithMessage("Expected %s%s to have a count, but none was recorded",
                    metricName(), formatLabels(dp.getLabels()));
        }
        assertLongValue("count", dp.getLabels(), dp.getCount(), valueAssert);
    }
}
