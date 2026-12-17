package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import org.assertj.core.api.DoubleAssert;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link SummarySnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link SummarySnapshot} type.
 */
public abstract class AbstractSummarySnapshotAssert<
        SELF extends AbstractSummarySnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends SummarySnapshot>
        extends AbstractDistributionSnapshotAssert<SELF, ACTUAL, SummarySnapshot.SummaryDataPointSnapshot, SummaryDataPointSnapshotAssert> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the summary snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractSummarySnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    protected List<SummarySnapshot.SummaryDataPointSnapshot> getDistributionDataPoints() {
        return actual.getDataPoints();
    }

    @Override
    protected SummaryDataPointSnapshotAssert createDataPointAssert(
            SummarySnapshot.@Nullable SummaryDataPointSnapshot dataPoint) {
        return new SummaryDataPointSnapshotAssert(dataPoint);
    }

    /**
     * Verifies the unlabeled quantile value.
     *
     * @param quantile the quantile (e.g. {@code 0.5}, {@code 0.9}, {@code 0.99}).
     * @param value    the expected quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(double quantile, double value) {
        return hasQuantile(Labels.EMPTY, quantile, doubleEqualTo(value));
    }

    /**
     * Verifies the unlabeled quantile value using a custom {@link DoubleAssert}.
     *
     * @param quantile    the quantile (e.g. {@code 0.5}, {@code 0.9}, {@code 0.99}).
     * @param valueAssert assertion for the quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(double quantile, Consumer<? super DoubleAssert> valueAssert) {
        return hasQuantile(Labels.EMPTY, quantile, valueAssert);
    }

    /**
     * Verifies the quantile value for the data point matching {@code labels}.
     *
     * @param labels   the expected labels.
     * @param quantile the quantile.
     * @param value    the expected quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(Labels labels, double quantile, double value) {
        return hasQuantile(labels, quantile, doubleEqualTo(value));
    }

    /**
     * Verifies the quantile value for the data point matching {@code labels} using a custom {@link DoubleAssert}.
     *
     * @param labels      the expected labels.
     * @param quantile    the quantile.
     * @param valueAssert assertion for the quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(Labels labels, double quantile, Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        return forLabels(labels, dp -> dp.hasQuantile(quantile, valueAssert));
    }

    /**
     * Verifies the quantile value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @param quantile    the quantile.
     * @param value       the expected quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(List<String> labelValues, double quantile, double value) {
        return hasQuantile(labelValues, quantile, doubleEqualTo(value));
    }

    /**
     * Verifies the quantile value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names) using a custom {@link DoubleAssert}.
     *
     * @param labelValues the expected label values.
     * @param quantile    the quantile.
     * @param valueAssert assertion for the quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(List<String> labelValues, double quantile, Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        return forLabelValues(labelValues, dp -> dp.hasQuantile(quantile, valueAssert));
    }

    /**
     * Verifies the exact ordered quantile keys present on the unlabeled data point.
     *
     * @param expectedQuantiles the expected quantiles in ascending order.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantiles(double... expectedQuantiles) {
        return hasQuantiles(Labels.EMPTY, expectedQuantiles);
    }

    /**
     * Verifies the exact ordered quantile keys present on the data point matching {@code labels}.
     *
     * @param labels            the expected labels.
     * @param expectedQuantiles the expected quantiles in ascending order.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantiles(Labels labels, double... expectedQuantiles) {
        Objects.requireNonNull(expectedQuantiles, "expectedQuantiles must not be null");
        return forLabels(labels, dp -> dp.hasQuantiles(expectedQuantiles));
    }
}
