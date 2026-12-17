package de.m3y.prometheus.assertj;

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import io.prometheus.metrics.core.metrics.Info;
import io.prometheus.metrics.core.metrics.StateSet;
import io.prometheus.metrics.core.metrics.Summary;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricMetadata;
import io.prometheus.metrics.model.snapshots.NativeHistogramBuckets;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static de.m3y.prometheus.assertj.MetricSnapshotAssertTest.expectAssertionError;
import static de.m3y.prometheus.assertj.PrometheusAssertions.assertThat;
import static de.m3y.prometheus.assertj.PrometheusAssertions.labelValues;
import static de.m3y.prometheus.assertj.PrometheusAssertions.labels;

class DataPointAndNativeHistogramAssertTest {

    @Test
    void testScopedForLabelsAndNavigationalDataPointOnCounterGaugeUnknown() {
        Counter counter = Counter.builder()
                .name("http_requests")
                .help("HTTP requests")
                .labelNames("method", "status")
                .build();
        counter.labelValues("GET", "200").inc(5);
        counter.labelValues("POST", "201").inc(2);

        assertThat(counter.collect())
                .forLabels(labels("method", "GET", "status", "200"), dp -> dp
                        .hasLabels(labels("method", "GET", "status", "200"))
                        .hasLabel("method", "GET")
                        .hasLabelNames("method", "status")
                        .hasLabelValues("GET", "200")
                        .hasValue(5)
                        .hasCreatedTimestamp()
                        .hasNoScrapeTimestamp())
                .forLabelValues(labelValues("POST", "201"), dp -> dp.hasValue(2));

        assertThat(counter.collect())
                .dataPoint(labels("method", "POST", "status", "201"))
                .hasValue(2)
                .hasLabel("status", "201");

        // Standalone data point assert
        var firstDp = counter.collect().getDataPoints().getFirst();
        assertThat(firstDp).hasLabelNames("method", "status");

        Gauge gauge = Gauge.builder().name("temp").help("Temp").build();
        gauge.set(21.5);
        assertThat(gauge.collect())
                .forUnlabeled(dp -> dp.hasValue(21.5).hasNoCreatedTimestamp().hasNoScrapeTimestamp());
        assertThat(gauge.collect()).dataPoint().hasValue(21.5);

        UnknownSnapshot unknown = new UnknownSnapshot(
                new MetricMetadata("u", "help"),
                List.of(new UnknownSnapshot.UnknownDataPointSnapshot(9.0, labels("k", "v"), null))
        );
        assertThat(unknown)
                .forLabels(labels("k", "v"), dp -> dp.hasValue(9.0).hasNoExemplar())
                .dataPoint(labelValues("v"))
                .hasValue(9.0);

        expectAssertionError(() -> assertThat(counter.collect())
                .dataPoint(labels("method", "GET", "status", "200"))
                .hasLabel("method", "POST"), "POST");
        expectAssertionError(() -> assertThat(counter.collect())
                .dataPoint(labels("method", "GET", "status", "200"))
                .hasLabel("missing", "x"), "missing");
    }

    @Test
    void testScopedInfoAndStateSetDataPoints() {
        Info info = Info.builder().name("app_info").help("App").labelNames("version", "env").build();
        info.setLabelValues("1.0", "prod");
        assertThat(info.collect())
                .forLabels(labels("version", "1.0", "env", "prod"), dp -> dp
                        .hasLabel("version", "1.0")
                        .hasLabelValues("prod", "1.0"))
                .dataPoint(labelValues("prod", "1.0"))
                .hasLabel("env", "prod");

        StateSet stateSet = StateSet.builder().name("flags").help("Flags").states("a", "b", "c").build();
        stateSet.setTrue("a");
        stateSet.setTrue("c");
        assertThat(stateSet.collect())
                .forUnlabeled(dp -> dp
                        .hasStates("a", "b", "c")
                        .hasOnlyTrueStates("a", "c")
                        .hasStateTrue("a")
                        .hasStateFalse("b"))
                .dataPoint()
                .hasStateTrue("c");
    }

    @Test
    void testNativeHistogramAssertions() {
        NativeHistogramBuckets positive = NativeHistogramBuckets.of(new int[]{0, 2, 5}, new long[]{1, 4, 2});
        NativeHistogramBuckets negative = NativeHistogramBuckets.of(new int[]{-1, 1}, new long[]{3, 1});
        HistogramSnapshot snapshot = HistogramSnapshot.builder()
                .name("rpc_latency")
                .help("RPC latency")
                .dataPoint(HistogramSnapshot.HistogramDataPointSnapshot.builder()
                        .labels(labels("service", "billing"))
                        .nativeSchema(3)
                        .nativeZeroCount(7)
                        .nativeZeroThreshold(0.001)
                        .nativeBucketsForPositiveValues(positive)
                        .nativeBucketsForNegativeValues(negative)
                        .sum(42.5)
                        .build())
                .build();

        assertThat(snapshot)
                .hasNativeHistogramData(labels("service", "billing"))
                .hasNativeSchema(labels("service", "billing"), 3)
                .hasNativeZeroCount(labels("service", "billing"), 7)
                .forLabels(labels("service", "billing"), dp -> dp
                        .hasNativeHistogramData()
                        .hasNoClassicHistogramData()
                        .hasNativeSchema(3)
                        .hasNativeZeroCount(7)
                        .hasNativeZeroCount(c -> c.isGreaterThan(5L))
                        .hasNativeZeroThreshold(0.001)
                        .hasNativeZeroThreshold(t -> t.isPositive())
                        .hasNativePositiveBucketSize(3)
                        .hasNativeNegativeBucketSize(2)
                        .hasNativePositiveBucketCount(0, 1)
                        .hasNativePositiveBucketCount(2, 4)
                        .hasNativePositiveBucketCount(5, c -> c.isEqualTo(2L))
                        .hasNativeNegativeBucketCount(-1, 3)
                        .hasNativeNegativeBucketCount(1, 1)
                        .hasCount(18)
                        .hasSum(42.5));

        assertThat(snapshot)
                .dataPoint(labels("service", "billing"))
                .hasNativeSchema(3)
                .hasNativePositiveBucketCount(2, 4);

        // Failure paths
        expectAssertionError(() -> assertThat(snapshot).hasNativeSchema(labels("service", "billing"), 5), "native schema");
        expectAssertionError(() -> assertThat(snapshot).hasNativeZeroCount(labels("service", "billing"), 99), "native zero count");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("service", "billing")).hasClassicHistogramData(),
                "classic histogram buckets");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("service", "billing")).hasNoNativeHistogramData(),
                "not to have native histogram data");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("service", "billing")).hasNativePositiveBucketCount(99, 1),
                "available indices were [0, 2, 5]");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("service", "billing")).hasNativeNegativeBucketCount(99, 1),
                "available indices were [-1, 1]");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("service", "billing")).hasNativePositiveBucketSize(1),
                "native positive buckets");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("service", "billing")).hasNativeNegativeBucketSize(9),
                "native negative buckets");
    }

    @Test
    void testClassicOnlyHistogramHasNoNativeDataAndDistributionNoCountNoSum() {
        Histogram classic = Histogram.builder()
                .name("classic_hist")
                .help("help")
                .classicOnly()
                .classicUpperBounds(1.0, 5.0)
                .build();
        classic.observe(2.0);

        assertThat(classic.collect())
                .dataPoint()
                .hasClassicHistogramData()
                .hasNoNativeHistogramData()
                .hasBucketBounds(1.0, 5.0, Double.POSITIVE_INFINITY)
                .hasNonCumulativeBucketCount(5.0, 1)
                .hasBucketCount(5.0, 1);

        expectAssertionError(() -> assertThat(classic.collect()).dataPoint().hasNoClassicHistogramData(),
                "not to have classic histogram buckets");
        expectAssertionError(() -> assertThat(classic.collect()).hasNativeHistogramData(),
                "native histogram data");

        // Summary with no count and no sum
        SummarySnapshot minimalSummary = SummarySnapshot.builder()
                .name("minimal_summary")
                .help("help")
                .dataPoint(SummarySnapshot.SummaryDataPointSnapshot.builder()
                        .labels(Labels.EMPTY)
                        .build())
                .build();
        assertThat(minimalSummary)
                .dataPoint()
                .hasNoCount()
                .hasNoSum();
        expectAssertionError(() -> assertThat(minimalSummary).hasCount(0), "count");
        expectAssertionError(() -> assertThat(minimalSummary).hasSum(0), "sum");

        Summary populated = Summary.builder().name("pop_summary").help("help").build();
        populated.observe(10.0);
        expectAssertionError(() -> assertThat(populated.collect()).dataPoint().hasNoCount(), "not to have a count");
        expectAssertionError(() -> assertThat(populated.collect()).dataPoint().hasNoSum(), "not to have a sum");
    }
}
