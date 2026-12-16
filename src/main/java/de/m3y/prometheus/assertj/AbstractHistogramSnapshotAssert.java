package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.ClassicHistogramBucket;
import io.prometheus.metrics.model.snapshots.ClassicHistogramBuckets;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import org.assertj.core.api.LongAssert;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link HistogramSnapshot}s.
 *
 * @param <SELF> the self type for fluent chaining.
 */
public abstract class AbstractHistogramSnapshotAssert<SELF extends AbstractHistogramSnapshotAssert<SELF>>
        extends AbstractDistributionSnapshotAssert<SELF, HistogramSnapshot, HistogramSnapshot.HistogramDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the histogram snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractHistogramSnapshotAssert(HistogramSnapshot actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    protected List<HistogramSnapshot.HistogramDataPointSnapshot> getDistributionDataPoints() {
        return actual.getDataPoints();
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
        isNotNull();
        HistogramSnapshot.HistogramDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        assertBucketCount(dp, le, countAssert);
        return myself;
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
        isNotNull();
        HistogramSnapshot.HistogramDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertBucketCount(dp, le, countAssert);
        return myself;
    }

    private void assertBucketCount(HistogramSnapshot.HistogramDataPointSnapshot dp,
                                   double le,
                                   Consumer<? super LongAssert> countAssert) {
        if (!dp.hasClassicHistogramData()) {
            failWithMessage("Expected %s%s to have classic histogram buckets, but none were present",
                    metricName(), formatLabels(dp.getLabels()));
        }
        ClassicHistogramBuckets buckets = dp.getClassicBuckets();
        long cumulativeCount = 0;
        for (ClassicHistogramBucket bucket : buckets) {
            cumulativeCount += bucket.getCount();
            if (Double.compare(bucket.getUpperBound(), le) == 0) {
                assertLongValue("bucket le=" + le + " cumulative count", dp.getLabels(), cumulativeCount, countAssert);
                return;
            }
        }
        List<Double> availableBounds = new ArrayList<>(buckets.size());
        for (ClassicHistogramBucket bucket : buckets) {
            availableBounds.add(bucket.getUpperBound());
        }
        failWithMessage("Expected bucket with upper bound le=<%s> for %s%s, but available bounds were %s",
                le, metricName(), formatLabels(dp.getLabels()), availableBounds);
    }
}
