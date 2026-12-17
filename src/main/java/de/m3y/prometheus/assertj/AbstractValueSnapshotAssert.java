package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.DataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import org.assertj.core.api.DoubleAssert;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for single-value {@link MetricSnapshot}s (Counter, Gauge, Unknown)
 * whose data points expose a {@code double} value and an optional {@link io.prometheus.metrics.model.snapshots.Exemplar}.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link MetricSnapshot} type.
 * @param <DP>     the concrete {@link DataPointSnapshot} type.
 * @param <DPA>    the concrete data-point assertion type.
 */
public abstract class AbstractValueSnapshotAssert<
        SELF extends AbstractValueSnapshotAssert<SELF, ACTUAL, DP, DPA>,
        ACTUAL extends MetricSnapshot,
        DP extends DataPointSnapshot,
        DPA extends AbstractValueDataPointSnapshotAssert<DPA, DP>>
        extends AbstractMetricSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the metric snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractValueSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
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
        DP dp = findDataPoint(getValueDataPoints(), labels);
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
        DP dp = findDataPoint(getValueDataPoints(), labelValues);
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
        DP dp = findDataPoint(getValueDataPoints(), labels);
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
        DP dp = findDataPoint(getValueDataPoints(), labelValues);
        DPA dpa = extracting(ignored -> dp, this::createDataPointAssert).withMetricName(metricName());
        dataPointAssert.accept(dpa);
        return myself;
    }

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
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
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
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        isNotNull();
        DP dp = findDataPoint(getValueDataPoints(), labelValues);
        assertDoubleValue("value", dp.getLabels(), getValue(dp), valueAssert);
        return myself;
    }

    /**
     * Verifies the exemplar on the unlabeled data point using a callback assertion.
     *
     * @param exemplarAssert assertion for the exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasExemplar(Consumer<? super ExemplarAssert> exemplarAssert) {
        return hasExemplar(Labels.EMPTY, exemplarAssert);
    }

    /**
     * Verifies the exemplar on the data point matching {@code labels} using a callback assertion.
     *
     * @param labels         the expected labels.
     * @param exemplarAssert assertion for the exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasExemplar(Labels labels, Consumer<? super ExemplarAssert> exemplarAssert) {
        Objects.requireNonNull(exemplarAssert, "exemplarAssert must not be null");
        return forLabels(labels, dp -> dp.hasExemplar(exemplarAssert));
    }

    /**
     * Verifies the exemplar on the data point matching positional {@code labelValues} using a callback assertion.
     *
     * @param labelValues    the expected label values.
     * @param exemplarAssert assertion for the exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasExemplar(List<String> labelValues, Consumer<? super ExemplarAssert> exemplarAssert) {
        Objects.requireNonNull(exemplarAssert, "exemplarAssert must not be null");
        return forLabelValues(labelValues, dp -> dp.hasExemplar(exemplarAssert));
    }

    /**
     * Verifies that the unlabeled data point has no exemplar.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplar() {
        return hasNoExemplar(Labels.EMPTY);
    }

    /**
     * Verifies that the data point matching {@code labels} has no exemplar.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplar(Labels labels) {
        return forLabels(labels, AbstractValueDataPointSnapshotAssert::hasNoExemplar);
    }

    /**
     * Verifies that the data point matching positional {@code labelValues} has no exemplar.
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplar(List<String> labelValues) {
        return forLabelValues(labelValues, AbstractValueDataPointSnapshotAssert::hasNoExemplar);
    }
}
