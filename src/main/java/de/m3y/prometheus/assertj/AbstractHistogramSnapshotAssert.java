package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import org.assertj.core.api.LongAssert;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link HistogramSnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link HistogramSnapshot} type.
 */
public abstract class AbstractHistogramSnapshotAssert<
        SELF extends AbstractHistogramSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends HistogramSnapshot>
        extends AbstractDistributionSnapshotAssert<SELF, ACTUAL, HistogramSnapshot.HistogramDataPointSnapshot, HistogramDataPointSnapshotAssert> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the histogram snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractHistogramSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    protected List<HistogramSnapshot.HistogramDataPointSnapshot> getDistributionDataPoints() {
        return actual.getDataPoints();
    }

    @Override
    protected HistogramDataPointSnapshotAssert createDataPointAssert(
            HistogramSnapshot.@Nullable HistogramDataPointSnapshot dataPoint) {
        return new HistogramDataPointSnapshotAssert(dataPoint);
    }

    /**
     * Verifies that this histogram is a gauge histogram.
     *
     * @return {@code this} assertion object.
     */
    public SELF isGaugeHistogram() {
        isNotNull();
        if (!actual.isGaugeHistogram()) {
            failWithMessage("Expected HistogramSnapshot %s to be a gauge histogram, but it was not", metricName());
        }
        return myself;
    }

    /**
     * Verifies that this histogram is not a gauge histogram.
     *
     * @return {@code this} assertion object.
     */
    public SELF isNotGaugeHistogram() {
        isNotNull();
        if (actual.isGaugeHistogram()) {
            failWithMessage("Expected HistogramSnapshot %s not to be a gauge histogram, but it was", metricName());
        }
        return myself;
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le})
     * for the unlabeled data point.
     *
     * @param le    the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param count the expected cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(double le, long count) {
        return hasBucketCount(Labels.EMPTY, le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le})
     * for the unlabeled data point using a custom {@link LongAssert}.
     *
     * @param le          the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param countAssert assertion for the cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(double le, Consumer<? super LongAssert> countAssert) {
        return hasBucketCount(Labels.EMPTY, le, countAssert);
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le})
     * for the data point matching {@code labels}.
     *
     * @param labels the expected labels.
     * @param le     the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param count  the expected cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(Labels labels, double le, long count) {
        return hasBucketCount(labels, le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le})
     * for the data point matching {@code labels} using a custom {@link LongAssert}.
     *
     * @param labels      the expected labels.
     * @param le          the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param countAssert assertion for the cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(Labels labels, double le, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        return forLabels(labels, dp -> dp.hasBucketCount(le, countAssert));
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le})
     * for the data point matching positional {@code labelValues} (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @param le          the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param count       the expected cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(List<String> labelValues, double le, long count) {
        return hasBucketCount(labelValues, le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le})
     * for the data point matching positional {@code labelValues} (ordered by alphabetically sorted label names)
     * using a custom {@link LongAssert}.
     *
     * @param labelValues the expected label values.
     * @param le          the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param countAssert assertion for the cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(List<String> labelValues, double le, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        return forLabelValues(labelValues, dp -> dp.hasBucketCount(le, countAssert));
    }

    /**
     * Verifies the <strong>non-cumulative</strong> classic histogram bucket count for the unlabeled data point.
     *
     * @param le    the bucket upper bound.
     * @param count the expected per-bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(double le, long count) {
        return hasNonCumulativeBucketCount(Labels.EMPTY, le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>non-cumulative</strong> classic histogram bucket count for the unlabeled data point.
     *
     * @param le          the bucket upper bound.
     * @param countAssert assertion for the per-bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(double le, Consumer<? super LongAssert> countAssert) {
        return hasNonCumulativeBucketCount(Labels.EMPTY, le, countAssert);
    }

    /**
     * Verifies the <strong>non-cumulative</strong> classic histogram bucket count for the data point matching {@code labels}.
     *
     * @param labels the expected labels.
     * @param le     the bucket upper bound.
     * @param count  the expected per-bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(Labels labels, double le, long count) {
        return hasNonCumulativeBucketCount(labels, le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>non-cumulative</strong> classic histogram bucket count for the data point matching {@code labels}.
     *
     * @param labels      the expected labels.
     * @param le          the bucket upper bound.
     * @param countAssert assertion for the per-bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(Labels labels, double le, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        return forLabels(labels, dp -> dp.hasNonCumulativeBucketCount(le, countAssert));
    }

    /**
     * Verifies the <strong>non-cumulative</strong> classic histogram bucket count for positional {@code labelValues}.
     *
     * @param labelValues the expected label values.
     * @param le          the bucket upper bound.
     * @param count       the expected per-bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(List<String> labelValues, double le, long count) {
        return hasNonCumulativeBucketCount(labelValues, le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>non-cumulative</strong> classic histogram bucket count for positional {@code labelValues}.
     *
     * @param labelValues the expected label values.
     * @param le          the bucket upper bound.
     * @param countAssert assertion for the per-bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(List<String> labelValues, double le, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        return forLabelValues(labelValues, dp -> dp.hasNonCumulativeBucketCount(le, countAssert));
    }

    /**
     * Verifies the classic histogram bucket upper bounds on the unlabeled data point.
     *
     * @param expectedBounds the expected upper bounds (including {@link Double#POSITIVE_INFINITY}).
     * @return {@code this} assertion object.
     */
    public SELF hasBucketBounds(double... expectedBounds) {
        return hasBucketBounds(Labels.EMPTY, expectedBounds);
    }

    /**
     * Verifies the classic histogram bucket upper bounds on the data point matching {@code labels}.
     *
     * @param labels         the expected labels.
     * @param expectedBounds the expected upper bounds (including {@link Double#POSITIVE_INFINITY}).
     * @return {@code this} assertion object.
     */
    public SELF hasBucketBounds(Labels labels, double... expectedBounds) {
        Objects.requireNonNull(expectedBounds, "expectedBounds must not be null");
        return forLabels(labels, dp -> dp.hasBucketBounds(expectedBounds));
    }

    /**
     * Verifies that the unlabeled data point has classic histogram data.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasClassicHistogramData() {
        return hasClassicHistogramData(Labels.EMPTY);
    }

    /**
     * Verifies that the data point matching {@code labels} has classic histogram data.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasClassicHistogramData(Labels labels) {
        return forLabels(labels, AbstractHistogramDataPointSnapshotAssert::hasClassicHistogramData);
    }

    /**
     * Verifies that the unlabeled data point has native histogram data.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNativeHistogramData() {
        return hasNativeHistogramData(Labels.EMPTY);
    }

    /**
     * Verifies that the data point matching {@code labels} has native histogram data.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeHistogramData(Labels labels) {
        return forLabels(labels, AbstractHistogramDataPointSnapshotAssert::hasNativeHistogramData);
    }

    /**
     * Verifies the native histogram schema on the unlabeled data point.
     *
     * @param expectedSchema the expected native schema.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeSchema(int expectedSchema) {
        return hasNativeSchema(Labels.EMPTY, expectedSchema);
    }

    /**
     * Verifies the native histogram schema on the data point matching {@code labels}.
     *
     * @param labels         the expected labels.
     * @param expectedSchema the expected native schema.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeSchema(Labels labels, int expectedSchema) {
        return forLabels(labels, dp -> dp.hasNativeSchema(expectedSchema));
    }

    /**
     * Verifies the native histogram zero bucket count on the unlabeled data point.
     *
     * @param expectedZeroCount the expected zero bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeZeroCount(long expectedZeroCount) {
        return hasNativeZeroCount(Labels.EMPTY, expectedZeroCount);
    }

    /**
     * Verifies the native histogram zero bucket count on the data point matching {@code labels}.
     *
     * @param labels            the expected labels.
     * @param expectedZeroCount the expected zero bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeZeroCount(Labels labels, long expectedZeroCount) {
        return forLabels(labels, dp -> dp.hasNativeZeroCount(expectedZeroCount));
    }
}
