package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.DistributionDataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for distribution-based {@link MetricSnapshot}s (Summary and Histogram)
 * that expose {@code sum}, {@code count}, and {@link io.prometheus.metrics.model.snapshots.Exemplars}
 * on {@link DistributionDataPointSnapshot}.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link MetricSnapshot} type.
 * @param <DP>     the concrete {@link DistributionDataPointSnapshot} type.
 * @param <DPA>    the concrete data-point assertion type.
 */
public abstract class AbstractDistributionSnapshotAssert<
        SELF extends AbstractDistributionSnapshotAssert<SELF, ACTUAL, DP, DPA>,
        ACTUAL extends MetricSnapshot,
        DP extends DistributionDataPointSnapshot,
        DPA extends AbstractDistributionDataPointSnapshotAssert<DPA, DP>>
        extends AbstractMetricSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the distribution metric snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractDistributionSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Returns the typed distribution data points from {@code actual}.
     *
     * @return the list of distribution data points.
     */
    protected abstract List<DP> getDistributionDataPoints();

    /**
     * Creates a typed data-point assertion for {@code dataPoint}.
     *
     * @param dataPoint the data point.
     * @return a new typed data-point assertion.
     */
    protected abstract DPA createDataPointAssert(@Nullable DP dataPoint);

    /**
     * Navigates to the unlabeled data point assertion.
     *
     * @return the typed data-point assertion.
     */
    public DPA dataPoint() {
        return dataPoint(Labels.EMPTY);
    }

    /**
     * Navigates to the data point assertion matching {@code labels}.
     *
     * @param labels the expected labels.
     * @return the typed data-point assertion.
     */
    public DPA dataPoint(Labels labels) {
        Objects.requireNonNull(labels, "labels must not be null");
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labels);
        return extracting(ignored -> dp, this::createDataPointAssert).withMetricName(metricName());
    }

    /**
     * Navigates to the data point assertion matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @return the typed data-point assertion.
     */
    public DPA dataPoint(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labelValues);
        return extracting(ignored -> dp, this::createDataPointAssert).withMetricName(metricName());
    }

    /**
     * Runs scoped assertions on the unlabeled data point while preserving fluent chaining on this snapshot.
     *
     * @param dataPointAssert callback receiving the typed data-point assertion.
     * @return {@code this} assertion object.
     */
    public SELF forUnlabeled(Consumer<? super DPA> dataPointAssert) {
        return forLabels(Labels.EMPTY, dataPointAssert);
    }

    /**
     * Runs scoped assertions on the data point matching {@code labels} while preserving fluent chaining on this snapshot.
     *
     * @param labels          the expected labels.
     * @param dataPointAssert callback receiving the typed data-point assertion.
     * @return {@code this} assertion object.
     */
    public SELF forLabels(Labels labels, Consumer<? super DPA> dataPointAssert) {
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(dataPointAssert, "dataPointAssert must not be null");
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labels);
        DPA dpa = extracting(ignored -> dp, this::createDataPointAssert).withMetricName(metricName());
        dataPointAssert.accept(dpa);
        return myself;
    }

    /**
     * Runs scoped assertions on the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names) while preserving fluent chaining on this snapshot.
     *
     * @param labelValues     the expected label values.
     * @param dataPointAssert callback receiving the typed data-point assertion.
     * @return {@code this} assertion object.
     */
    public SELF forLabelValues(List<String> labelValues, Consumer<? super DPA> dataPointAssert) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(dataPointAssert, "dataPointAssert must not be null");
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labelValues);
        DPA dpa = extracting(ignored -> dp, this::createDataPointAssert).withMetricName(metricName());
        dataPointAssert.accept(dpa);
        return myself;
    }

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
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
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
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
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
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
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
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        isNotNull();
        DP dp = findDataPoint(getDistributionDataPoints(), labelValues);
        assertCount(dp, valueAssert);
        return myself;
    }

    /**
     * Verifies the latest exemplar on the unlabeled data point using a callback assertion.
     *
     * @param exemplarAssert assertion for the latest exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasLatestExemplar(Consumer<? super ExemplarAssert> exemplarAssert) {
        return hasLatestExemplar(Labels.EMPTY, exemplarAssert);
    }

    /**
     * Verifies the latest exemplar on the data point matching {@code labels} using a callback assertion.
     *
     * @param labels         the expected labels.
     * @param exemplarAssert assertion for the latest exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasLatestExemplar(Labels labels, Consumer<? super ExemplarAssert> exemplarAssert) {
        Objects.requireNonNull(exemplarAssert, "exemplarAssert must not be null");
        return forLabels(labels, dp -> dp.hasLatestExemplar(exemplarAssert));
    }

    /**
     * Verifies the latest exemplar on the data point matching positional {@code labelValues} using a callback assertion.
     *
     * @param labelValues    the expected label values.
     * @param exemplarAssert assertion for the latest exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasLatestExemplar(List<String> labelValues, Consumer<? super ExemplarAssert> exemplarAssert) {
        Objects.requireNonNull(exemplarAssert, "exemplarAssert must not be null");
        return forLabelValues(labelValues, dp -> dp.hasLatestExemplar(exemplarAssert));
    }

    /**
     * Verifies that the unlabeled data point has no exemplars.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplars() {
        return hasNoExemplars(Labels.EMPTY);
    }

    /**
     * Verifies that the data point matching {@code labels} has no exemplars.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplars(Labels labels) {
        return forLabels(labels, AbstractDistributionDataPointSnapshotAssert::hasNoExemplars);
    }

    /**
     * Verifies that the data point matching positional {@code labelValues} has no exemplars.
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplars(List<String> labelValues) {
        return forLabelValues(labelValues, AbstractDistributionDataPointSnapshotAssert::hasNoExemplars);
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
