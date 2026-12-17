package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.ClassicHistogramBucket;
import io.prometheus.metrics.model.snapshots.ClassicHistogramBuckets;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.NativeHistogramBucket;
import io.prometheus.metrics.model.snapshots.NativeHistogramBuckets;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for {@link HistogramSnapshot.HistogramDataPointSnapshot},
 * supporting both classic buckets and Prometheus 1.x native histogram data.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link HistogramSnapshot.HistogramDataPointSnapshot} type.
 * @see HistogramDataPointSnapshotAssert
 */
public abstract class AbstractHistogramDataPointSnapshotAssert<
        SELF extends AbstractHistogramDataPointSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends HistogramSnapshot.HistogramDataPointSnapshot>
        extends AbstractDistributionDataPointSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the histogram data point snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractHistogramDataPointSnapshotAssert(
            @Nullable ACTUAL actual,
            Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Verifies that this histogram data point has classic histogram bucket data.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasClassicHistogramData() {
        isNotNull();
        if (!actual.hasClassicHistogramData()) {
            failWithMessage("Expected %s to have classic histogram buckets, but none were present",
                    targetDescription());
        }
        return myself;
    }

    /**
     * Verifies that this histogram data point has no classic histogram bucket data.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoClassicHistogramData() {
        isNotNull();
        if (actual.hasClassicHistogramData()) {
            failWithMessage("Expected %s not to have classic histogram buckets, but classic buckets were present",
                    targetDescription());
        }
        return myself;
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le}).
     *
     * @param le    the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param count the expected cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(double le, long count) {
        return hasBucketCount(le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>cumulative</strong> classic histogram bucket count (observations {@code <= le})
     * using a custom {@link LongAssert}.
     *
     * @param le          the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param countAssert assertion for the cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketCount(double le, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        hasClassicHistogramData();
        ClassicHistogramBuckets buckets = actual.getClassicBuckets();
        long cumulativeCount = 0;
        for (ClassicHistogramBucket bucket : buckets) {
            cumulativeCount += bucket.getCount();
            if (bucket.getUpperBound() == le) {
                assertLongValue("bucket le=" + le + " cumulative count", cumulativeCount, countAssert);
                return myself;
            }
        }
        failMissingClassicBucket(le, buckets);
        return myself;
    }

    /**
     * Verifies the <strong>non-cumulative</strong> (per-bucket) classic histogram count for the bucket
     * with upper bound {@code le}.
     *
     * @param le    the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param count the expected non-cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(double le, long count) {
        return hasNonCumulativeBucketCount(le, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the <strong>non-cumulative</strong> (per-bucket) classic histogram count for the bucket
     * with upper bound {@code le} using a custom {@link LongAssert}.
     *
     * @param le          the bucket upper bound (use {@link Double#POSITIVE_INFINITY} for {@code +Inf}).
     * @param countAssert assertion for the non-cumulative bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNonCumulativeBucketCount(double le, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        hasClassicHistogramData();
        ClassicHistogramBuckets buckets = actual.getClassicBuckets();
        for (ClassicHistogramBucket bucket : buckets) {
            if (bucket.getUpperBound() == le) {
                assertLongValue("bucket le=" + le + " non-cumulative count", bucket.getCount(), countAssert);
                return myself;
            }
        }
        failMissingClassicBucket(le, buckets);
        return myself;
    }

    /**
     * Verifies the exact ordered classic histogram bucket upper bounds (including {@link Double#POSITIVE_INFINITY}).
     *
     * @param expectedBounds the expected bucket upper bounds in ascending order.
     * @return {@code this} assertion object.
     */
    public SELF hasBucketBounds(double... expectedBounds) {
        Objects.requireNonNull(expectedBounds, "expectedBounds must not be null");
        hasClassicHistogramData();
        ClassicHistogramBuckets buckets = actual.getClassicBuckets();
        double[] actualBounds = new double[buckets.size()];
        for (int i = 0; i < buckets.size(); i++) {
            actualBounds[i] = buckets.getUpperBound(i);
        }
        if (!Arrays.equals(actualBounds, expectedBounds)) {
            failWithMessage("Expected classic bucket bounds for %s to be %s but were %s",
                    targetDescription(), Arrays.toString(expectedBounds), Arrays.toString(actualBounds));
        }
        return myself;
    }

    /**
     * Verifies that this histogram data point has native histogram data.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNativeHistogramData() {
        isNotNull();
        if (!actual.hasNativeHistogramData()) {
            failWithMessage("Expected %s to have native histogram data, but none was present",
                    targetDescription());
        }
        return myself;
    }

    /**
     * Verifies that this histogram data point has no native histogram data.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoNativeHistogramData() {
        isNotNull();
        if (actual.hasNativeHistogramData()) {
            failWithMessage("Expected %s not to have native histogram data, but native data was present (schema=%s)",
                    targetDescription(), actual.getNativeSchema());
        }
        return myself;
    }

    /**
     * Verifies the native histogram schema (resolution scale).
     *
     * @param expectedSchema the expected native schema.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeSchema(int expectedSchema) {
        hasNativeHistogramData();
        int actualSchema = actual.getNativeSchema();
        if (actualSchema != expectedSchema) {
            failWithMessage("Expected native schema for %s to be <%s> but was <%s>",
                    targetDescription(), expectedSchema, actualSchema);
        }
        return myself;
    }

    /**
     * Verifies the native histogram zero bucket count.
     *
     * @param expectedZeroCount the expected zero bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeZeroCount(long expectedZeroCount) {
        return hasNativeZeroCount(la -> la.isEqualTo(expectedZeroCount));
    }

    /**
     * Verifies the native histogram zero bucket count using a custom {@link LongAssert}.
     *
     * @param countAssert assertion for the zero bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeZeroCount(Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        hasNativeHistogramData();
        assertLongValue("native zero count", actual.getNativeZeroCount(), countAssert);
        return myself;
    }

    /**
     * Verifies the native histogram zero threshold.
     *
     * @param expectedZeroThreshold the expected zero threshold.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeZeroThreshold(double expectedZeroThreshold) {
        return hasNativeZeroThreshold(AbstractMetricSnapshotAssert.doubleEqualTo(expectedZeroThreshold));
    }

    /**
     * Verifies the native histogram zero threshold using a custom {@link DoubleAssert}.
     *
     * @param thresholdAssert assertion for the zero threshold.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeZeroThreshold(Consumer<? super DoubleAssert> thresholdAssert) {
        Objects.requireNonNull(thresholdAssert, "thresholdAssert must not be null");
        hasNativeHistogramData();
        assertDoubleValue("native zero threshold", actual.getNativeZeroThreshold(), thresholdAssert);
        return myself;
    }

    /**
     * Verifies the number of populated native positive buckets.
     *
     * @param expectedSize the expected number of populated positive buckets.
     * @return {@code this} assertion object.
     */
    public SELF hasNativePositiveBucketSize(int expectedSize) {
        hasNativeHistogramData();
        NativeHistogramBuckets buckets = actual.getNativeBucketsForPositiveValues();
        if (buckets.size() != expectedSize) {
            failWithMessage("Expected %s to have %s native positive buckets, but had %s",
                    targetDescription(), expectedSize, buckets.size());
        }
        return myself;
    }

    /**
     * Verifies the number of populated native negative buckets.
     *
     * @param expectedSize the expected number of populated negative buckets.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeNegativeBucketSize(int expectedSize) {
        hasNativeHistogramData();
        NativeHistogramBuckets buckets = actual.getNativeBucketsForNegativeValues();
        if (buckets.size() != expectedSize) {
            failWithMessage("Expected %s to have %s native negative buckets, but had %s",
                    targetDescription(), expectedSize, buckets.size());
        }
        return myself;
    }

    /**
     * Verifies the count of the native positive bucket at {@code bucketIndex}.
     *
     * @param bucketIndex the native histogram bucket index.
     * @param count       the expected bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativePositiveBucketCount(int bucketIndex, long count) {
        return hasNativePositiveBucketCount(bucketIndex, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the count of the native positive bucket at {@code bucketIndex} using a custom {@link LongAssert}.
     *
     * @param bucketIndex the native histogram bucket index.
     * @param countAssert assertion for the bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativePositiveBucketCount(int bucketIndex, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        hasNativeHistogramData();
        assertNativeBucketCount("positive", actual.getNativeBucketsForPositiveValues(), bucketIndex, countAssert);
        return myself;
    }

    /**
     * Verifies the count of the native negative bucket at {@code bucketIndex}.
     *
     * @param bucketIndex the native histogram bucket index.
     * @param count       the expected bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeNegativeBucketCount(int bucketIndex, long count) {
        return hasNativeNegativeBucketCount(bucketIndex, la -> la.isEqualTo(count));
    }

    /**
     * Verifies the count of the native negative bucket at {@code bucketIndex} using a custom {@link LongAssert}.
     *
     * @param bucketIndex the native histogram bucket index.
     * @param countAssert assertion for the bucket count.
     * @return {@code this} assertion object.
     */
    public SELF hasNativeNegativeBucketCount(int bucketIndex, Consumer<? super LongAssert> countAssert) {
        Objects.requireNonNull(countAssert, "countAssert must not be null");
        hasNativeHistogramData();
        assertNativeBucketCount("negative", actual.getNativeBucketsForNegativeValues(), bucketIndex, countAssert);
        return myself;
    }

    private void assertNativeBucketCount(String side,
                                         NativeHistogramBuckets buckets,
                                         int bucketIndex,
                                         Consumer<? super LongAssert> countAssert) {
        for (NativeHistogramBucket bucket : buckets) {
            if (bucket.getBucketIndex() == bucketIndex) {
                assertLongValue("native " + side + " bucket index=" + bucketIndex + " count",
                        bucket.getCount(), countAssert);
                return;
            }
        }
        List<Integer> availableIndices = new ArrayList<>(buckets.size());
        for (NativeHistogramBucket bucket : buckets) {
            availableIndices.add(bucket.getBucketIndex());
        }
        failWithMessage("Expected native %s bucket with index <%s> for %s, but available indices were %s",
                side, bucketIndex, targetDescription(), availableIndices);
    }

    private void failMissingClassicBucket(double le, ClassicHistogramBuckets buckets) {
        List<Double> availableBounds = new ArrayList<>(buckets.size());
        for (ClassicHistogramBucket bucket : buckets) {
            availableBounds.add(bucket.getUpperBound());
        }
        failWithMessage("Expected bucket with upper bound le=<%s> for %s, but available bounds were %s",
                le, targetDescription(), availableBounds);
    }
}
