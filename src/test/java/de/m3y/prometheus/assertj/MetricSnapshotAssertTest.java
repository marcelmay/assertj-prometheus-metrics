package de.m3y.prometheus.assertj;

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import io.prometheus.metrics.core.metrics.Info;
import io.prometheus.metrics.core.metrics.StateSet;
import io.prometheus.metrics.core.metrics.Summary;
import io.prometheus.metrics.model.registry.MetricType;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.ClassicHistogramBuckets;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricMetadata;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.Unit;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.assertj.core.api.ThrowableAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static de.m3y.prometheus.assertj.MetricSnapshotAssert.assertThat;
import static de.m3y.prometheus.assertj.MetricSnapshotAssert.labelValues;
import static de.m3y.prometheus.assertj.MetricSnapshotAssert.labels;
import static de.m3y.prometheus.assertj.MetricSnapshotUtils.getMetricSnapshot;
import static io.prometheus.metrics.model.registry.MetricType.COUNTER;
import static io.prometheus.metrics.model.registry.MetricType.GAUGE;
import static io.prometheus.metrics.model.registry.MetricType.HISTOGRAM;
import static io.prometheus.metrics.model.registry.MetricType.INFO;
import static io.prometheus.metrics.model.registry.MetricType.STATESET;
import static io.prometheus.metrics.model.registry.MetricType.SUMMARY;
import static io.prometheus.metrics.model.registry.MetricType.UNKNOWN;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.Assertions.withinPercentage;

class MetricSnapshotAssertTest {
    @BeforeEach
    void setUp() {
        PrometheusRegistry.defaultRegistry.clear();
    }

    @Test
    void testMetadataAssertions() {
        Counter.builder()
                .name("http_requests")
                .help("Total HTTP requests")
                .unit(Unit.SECONDS)
                .register();
        MetricSnapshot snapshot = getMetricSnapshot("http_requests_seconds");
        assertThat(snapshot)
                .hasName("http_requests_seconds")
                .hasHelp("Total HTTP requests")
                .hasUnit(Unit.SECONDS);

        expectAssertionError(() -> assertThat(snapshot).hasName("other_name"), "other_name");
        expectAssertionError(() -> assertThat(snapshot).hasHelp("other help"), "other help");
        expectAssertionError(() -> assertThat(snapshot).hasUnit(Unit.BYTES), "bytes");
        expectAssertionError(() -> assertThat(snapshot).hasNoUnit(), "seconds");

        Counter noUnit = Counter.builder().name("plain_counter").help("plain").build();
        assertThat(noUnit.collect()).hasNoUnit();
    }

    @Test
    void testHasTypeOf() {
        Counter.builder().name("counter_metric").help("help").register();
        MetricSnapshot counterSnapshot = getMetricSnapshot("counter_metric");
        assertThat(counterSnapshot).hasType(COUNTER).hasTypeOfCounter();
        expectAssertionError(() -> assertThat(counterSnapshot).hasType(GAUGE), "GAUGE");
        expectAssertionError(() -> assertThat(counterSnapshot).hasTypeOfGauge(), "GAUGE");
        expectAssertionError(() -> assertThat(counterSnapshot).hasType(SUMMARY), "SUMMARY");
        expectAssertionError(() -> assertThat(counterSnapshot).hasTypeOfSummary(), "SUMMARY");
        expectAssertionError(() -> assertThat(counterSnapshot).hasType(HISTOGRAM), "HISTOGRAM");
        expectAssertionError(() -> assertThat(counterSnapshot).hasTypeOfHistogram(), "HISTOGRAM");
        expectAssertionError(() -> assertThat(counterSnapshot).hasType(INFO), "INFO");
        expectAssertionError(() -> assertThat(counterSnapshot).hasTypeOfInfo(), "INFO");
        expectAssertionError(() -> assertThat(counterSnapshot).hasType(STATESET), "STATESET");
        expectAssertionError(() -> assertThat(counterSnapshot).hasTypeOfStateSet(), "STATESET");
        expectAssertionError(() -> assertThat(counterSnapshot).hasType(UNKNOWN), "UNKNOWN");
        expectAssertionError(() -> assertThat(counterSnapshot).hasTypeOfUnknown(), "UNKNOWN");

        Gauge.builder().name("gauge_metric").help("help").register();
        MetricSnapshot gaugeSnapshot = getMetricSnapshot("gauge_metric");
        assertThat(gaugeSnapshot).hasType(GAUGE).hasTypeOfGauge();
        expectAssertionError(() -> assertThat(gaugeSnapshot).hasType(COUNTER), "COUNTER");
        expectAssertionError(() -> assertThat(gaugeSnapshot).hasTypeOfCounter(), "COUNTER");

        Summary.builder().name("summary_metric").help("help").register();
        MetricSnapshot summarySnapshot = getMetricSnapshot("summary_metric");
        assertThat(summarySnapshot).hasType(SUMMARY).hasTypeOfSummary();
        expectAssertionError(() -> assertThat(summarySnapshot).hasType(HISTOGRAM), "HISTOGRAM");
        expectAssertionError(() -> assertThat(summarySnapshot).hasTypeOfHistogram(), "HISTOGRAM");

        Histogram.builder().name("histogram_metric").help("help").register();
        MetricSnapshot histogramSnapshot = getMetricSnapshot("histogram_metric");
        assertThat(histogramSnapshot).hasType(HISTOGRAM).hasTypeOfHistogram();
        expectAssertionError(() -> assertThat(histogramSnapshot).hasType(SUMMARY), "SUMMARY");
        expectAssertionError(() -> assertThat(histogramSnapshot).hasTypeOfSummary(), "SUMMARY");

        Info.builder().name("info_metric").help("help").register();
        MetricSnapshot infoSnapshot = getMetricSnapshot("info_metric");
        assertThat(infoSnapshot).hasType(INFO).hasTypeOfInfo();
        expectAssertionError(() -> assertThat(infoSnapshot).hasTypeOfCounter(), "COUNTER");

        StateSet.builder().name("stateset_metric").help("help").states("a", "b").register();
        MetricSnapshot stateSetSnapshot = getMetricSnapshot("stateset_metric");
        assertThat(stateSetSnapshot).hasType(STATESET).hasTypeOfStateSet();
        expectAssertionError(() -> assertThat(stateSetSnapshot).hasTypeOfGauge(), "GAUGE");
    }

    @Test
    void testHasAnyDataPointsAndHasNoDataPoints() {
        Counter.builder().name("test_any_dp").help("help").register();
        MetricSnapshot snapshot = getMetricSnapshot("test_any_dp");
        assertThat(snapshot).hasAnyDataPoints();
        expectAssertionError(() -> assertThat(snapshot).hasNoDataPoints(), "0 data points");

        Counter counterWithLabels = Counter.builder()
                .name("test_any_dp_with_labels").help("help")
                .labelNames("label")
                .register();
        MetricSnapshot emptySnapshot = getMetricSnapshot("test_any_dp_with_labels");
        assertThat(emptySnapshot).hasNoDataPoints();
        expectAssertionError(() -> assertThat(emptySnapshot).hasAnyDataPoints(), "one or more");

        counterWithLabels.labelValues("value").inc();
        assertThat(getMetricSnapshot("test_any_dp_with_labels")).hasAnyDataPoints();
    }

    @Test
    void testHasDataPointSize() {
        Counter.builder().name("test_dp_size").help("help").register();
        assertThat(getMetricSnapshot("test_dp_size")).hasDataPointSize(1);

        Counter counterWithLabels = Counter.builder()
                .name("test_dp_size_with_labels").help("help")
                .labelNames("label")
                .register();
        assertThat(getMetricSnapshot("test_dp_size_with_labels")).hasDataPointSize(0);
        counterWithLabels.labelValues("a").inc();
        assertThat(getMetricSnapshot("test_dp_size_with_labels")).hasDataPointSize(1);
        counterWithLabels.labelValues("a").inc();
        assertThat(getMetricSnapshot("test_dp_size_with_labels")).hasDataPointSize(1);
        counterWithLabels.labelValues("b").inc();
        assertThat(getMetricSnapshot("test_dp_size_with_labels")).hasDataPointSize(2);

        expectAssertionError(() -> assertThat(getMetricSnapshot("test_dp_size_with_labels")).hasDataPointSize(3),
                "have 3 data points but had 2");
    }

    @Test
    void testHasLabelNamesAndLabelPresence() {
        Counter.builder().name("test_label_names").help("help").register();
        MetricSnapshot counterSnapshot = getMetricSnapshot("test_label_names");
        assertThat(counterSnapshot).hasLabelNames();
        expectAssertionError(() -> assertThat(counterSnapshot).hasLabelNames("foo"), "foo");

        Counter counterWithLabels = Counter.builder()
                .name("test_label_names_with_labels").help("help")
                .labelNames("env", "status")
                .register();
        counterWithLabels.labelValues("prod", "200").inc();

        MetricSnapshot labeledSnapshot = getMetricSnapshot("test_label_names_with_labels");
        assertThat(labeledSnapshot)
                .hasLabelNames("status", "env")
                .hasLabels(labels("env", "prod", "status", "200"))
                .doesNotHaveLabels(labels("env", "prod", "status", "500"))
                .hasLabelValues("prod", "200")
                .hasLabelValues(labelValues("prod", "200"))
                .doesNotHaveLabelValues(labelValues("prod", "500"))
                .hasAnyDataPointWithLabels(labels("env", "prod"))
                .hasAnyDataPointWithLabels(labels("status", "200"));

        expectAssertionError(() -> assertThat(labeledSnapshot).hasLabelNames(), "no labels");
        expectAssertionError(() -> assertThat(labeledSnapshot).hasLabelNames("foo"), "foo");
        expectAssertionError(() -> assertThat(labeledSnapshot).doesNotHaveLabels(labels("env", "prod", "status", "200")),
                "not to contain data point");
        expectAssertionError(() -> assertThat(labeledSnapshot).doesNotHaveLabelValues(labelValues("prod", "200")),
                "not to contain data point");
        expectAssertionError(() -> assertThat(labeledSnapshot).hasAnyDataPointWithLabels(labels("env", "staging")),
                "staging");
    }

    @Test
    void testCounterWithoutLabels() {
        Counter counter = Counter.builder().name("test_counter").help("help").register();
        counter.inc(20);

        MetricSnapshot snapshot = getMetricSnapshot("test_counter");
        assertThat(snapshot)
                .hasType(COUNTER)
                .hasTypeOfCounter()
                .hasValue(20)
                .hasValue(da -> da.isCloseTo(20.0, withinPercentage(5d)))
                .hasCreatedTimestamp(ts -> ts.isCloseTo(System.currentTimeMillis(), within(5000L)));

        CounterSnapshotAssert.assertThat(counter.collect()).hasValue(20);

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfCounter().hasValue(5), "20.0");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfCounter().hasValue(da -> da.isEqualTo(5)), "20.0");
    }

    @Test
    void testCounterWithLabels() {
        Counter counter = Counter.builder()
                .name("test_counter_with_labels").help("help")
                .labelNames("label_a", "label_b")
                .register();
        counter.labelValues("value_a", "value_b").inc();

        MetricSnapshot snapshot = getMetricSnapshot("test_counter_with_labels");
        assertThat(snapshot)
                .hasTypeOfCounter()
                .hasValue(labels("label_b", "value_b", "label_a", "value_a"), 1d)
                .hasValue(labels("label_a", "value_a", "label_b", "value_b"), da -> da.isEqualTo(1d))
                .hasValue(labelValues("value_a", "value_b"), 1d)
                .hasValue(labelValues("value_a", "value_b"), da -> da.isEqualTo(1d));

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfCounter().hasValue(1), "Expected test_counter_with_labels{}");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfCounter().hasValue(labels("label_a", "wrong", "label_b", "value_b"), 1), "wrong");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfCounter().hasValue(labelValues("wrong", "value_b"), 1), "wrong");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfCounter().hasValue(labelValues("value_a", "value_b"), 2), "2.0");
    }

    @Test
    void testGaugeAndNegativeZeroAndNaN() {
        Gauge gauge = Gauge.builder().name("test_gauge").help("help").register();
        gauge.inc(42);

        MetricSnapshot snapshot = getMetricSnapshot("test_gauge");
        assertThat(snapshot)
                .hasType(GAUGE)
                .hasTypeOfGauge()
                .hasValue(42)
                .hasValue(da -> da.isEqualTo(42));

        GaugeSnapshotAssert.assertThat(gauge.collect()).hasValue(42);

        // NaN matches NaN
        gauge.set(Double.NaN);
        assertThat(gauge.collect()).hasValue(Double.NaN);
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfGauge().hasValue(Double.NaN), "NaN");

        // -0.0 matches +0.0
        gauge.set(-0.0);
        assertThat(gauge.collect()).hasValue(0.0);

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfGauge().hasValue(43), "43.0");
    }

    @Test
    void testGaugeWithLabels() {
        Gauge gauge = Gauge.builder()
                .name("test_gauge_with_labels").help("help")
                .labelNames("label_ga")
                .register();
        gauge.labelValues("value_ga").inc(42);

        MetricSnapshot snapshot = getMetricSnapshot("test_gauge_with_labels");
        assertThat(snapshot)
                .hasTypeOfGauge()
                .hasValue(labels("label_ga", "value_ga"), 42d)
                .hasValue(labelValues("value_ga"), 42d);
    }

    @Test
    void testInfo() {
        Info info = Info.builder().name("test_app_info").help("help").register();

        MetricSnapshot snapshot = getMetricSnapshot("test_app");
        assertThat(snapshot)
                .hasType(INFO)
                .hasTypeOfInfo()
                .hasDataPointSize(1)
                .hasLabels(Labels.EMPTY)
                .hasLabelValues();

        InfoSnapshotAssert.assertThat(info.collect()).hasLabels(Labels.EMPTY);
    }

    @Test
    void testInfoWithLabels() {
        Info info = Info.builder()
                .name("test_info_labels").help("help")
                .labelNames("version", "vendor")
                .register();
        String versionValue = "1.2.3";
        String vendorValue = "Acme";
        info.setLabelValues(versionValue, vendorValue);

        MetricSnapshot snapshot = getMetricSnapshot("test_info_labels");
        assertThat(snapshot)
                .hasType(INFO)
                .hasTypeOfInfo()
                .hasDataPointSize(1)
                .hasLabelNames("version", "vendor")
                .hasLabels(labels("version", versionValue, "vendor", vendorValue))
                .hasLabelValues(vendorValue, versionValue);

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfInfo()
                .hasLabels(labels("version", "9.9.9", "vendor", vendorValue)), "9.9.9");
    }

    @Test
    void testSummary() {
        Summary summary = Summary.builder().name("test_summary").help("help").register();
        summary.observe(123);

        MetricSnapshot snapshot = getMetricSnapshot("test_summary");
        assertThat(snapshot)
                .hasType(SUMMARY)
                .hasTypeOfSummary()
                .hasCount(1)
                .hasCount(la -> la.isEqualTo(1))
                .hasSum(123)
                .hasSum(da -> da.isEqualTo(123));

        SummarySnapshotAssert.assertThat(summary.collect()).hasCount(1).hasSum(123);

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary().hasCount(5), "count");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary().hasSum(5), "sum");
    }

    @Test
    void testSummaryWithLabels() {
        Summary summary = Summary.builder()
                .name("test_summary_with_labels").help("help")
                .labelNames("label_sa")
                .register();
        summary.labelValues("value_sa").observe(1234);

        MetricSnapshot snapshot = getMetricSnapshot("test_summary_with_labels");
        assertThat(snapshot)
                .hasLabelNames("label_sa")
                .hasTypeOfSummary()
                .hasCount(labels("label_sa", "value_sa"), 1)
                .hasSum(labels("label_sa", "value_sa"), 1234)
                .hasCount(labelValues("value_sa"), 1)
                .hasSum(labelValues("value_sa"), 1234);
    }

    @Test
    void testHistogram() {
        Histogram histogram = Histogram.builder()
                .name("test_histogram").help("help")
                .classicOnly()
                .classicUpperBounds(10, 20, 30)
                .register();
        histogram.observe(10);
        histogram.observe(20);
        histogram.observe(20);
        histogram.observe(30);

        MetricSnapshot snapshot = getMetricSnapshot("test_histogram");
        assertThat(snapshot)
                .hasDataPointSize(1)
                .hasType(HISTOGRAM)
                .hasTypeOfHistogram()
                .isNotGaugeHistogram()
                .hasClassicHistogramData()
                .hasBucketBounds(10, 20, 30, Double.POSITIVE_INFINITY)
                .hasBucketCount(10, 1)
                .hasBucketCount(20, 3)
                .hasBucketCount(30, 4)
                .hasBucketCount(Double.POSITIVE_INFINITY, 4)
                .hasNonCumulativeBucketCount(10, 1)
                .hasNonCumulativeBucketCount(20, 2)
                .hasNonCumulativeBucketCount(30, 1)
                .hasNonCumulativeBucketCount(Double.POSITIVE_INFINITY, 0)
                .hasCount(4)
                .hasSum(80)
                .hasCreatedTimestamp(ts -> ts.isCloseTo(System.currentTimeMillis(), within(5000L)));

        HistogramSnapshotAssert.assertThat(histogram.collect())
                .hasBucketCount(20, 3)
                .hasCount(4)
                .hasSum(80);

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram().hasCount(5), "count");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram().hasSum(5), "sum");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram().hasBucketCount(10, 5), "bucket le=10.0");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram().hasNonCumulativeBucketCount(20, 3), "non-cumulative");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram().hasBucketCount(15, 1), "available bounds");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram().hasBucketBounds(10, 20), "bucket bounds");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram().isGaugeHistogram(), "gauge histogram");
    }

    @Test
    void testHistogramWithLabels() {
        Histogram histogram = Histogram.builder()
                .name("test_histogram_labels").help("help")
                .classicOnly()
                .classicUpperBounds(10, 20, 30)
                .labelNames("label_a")
                .register();
        histogram.labelValues("value_a").observe(10);
        histogram.labelValues("value_a").observe(30);
        histogram.labelValues("value_b").observe(20);
        histogram.labelValues("value_b").observe(20);

        MetricSnapshot snapshot = getMetricSnapshot("test_histogram_labels");
        assertThat(snapshot)
                .hasDataPointSize(2)
                .hasLabelNames("label_a")
                .hasType(HISTOGRAM)
                .hasTypeOfHistogram()
                .hasBucketBounds(labels("label_a", "value_a"), 10, 20, 30, Double.POSITIVE_INFINITY)
                .hasBucketCount(labels("label_a", "value_a"), 10, 1)
                .hasBucketCount(labels("label_a", "value_a"), 20, 1)
                .hasBucketCount(labels("label_a", "value_a"), 30, 2)
                .hasBucketCount(labels("label_a", "value_a"), Double.POSITIVE_INFINITY, 2)
                .hasNonCumulativeBucketCount(labels("label_a", "value_a"), 30, 1)
                .hasCount(labels("label_a", "value_a"), 2)
                .hasSum(labels("label_a", "value_a"), 40)
                .hasBucketCount(labelValues("value_b"), 10, 0)
                .hasBucketCount(labelValues("value_b"), 20, 2)
                .hasBucketCount(labelValues("value_b"), 30, 2)
                .hasBucketCount(labelValues("value_b"), Double.POSITIVE_INFINITY, 2)
                .hasNonCumulativeBucketCount(labelValues("value_b"), 20, 2)
                .hasCount(labelValues("value_b"), 2)
                .hasSum(labelValues("value_b"), 40);

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram()
                .hasBucketCount(labels("label_a", "value_a"), 10, 99), "99");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfHistogram()
                .hasBucketCount(labelValues("value_a"), 999, 1), "available bounds");
    }

    @Test
    void testStateSet() {
        StateSet stateSet = StateSet.builder()
                .name("feature_flags").help("Feature flags")
                .labelNames("env")
                .states("dark_mode", "beta")
                .register();
        stateSet.labelValues("prod").setTrue("dark_mode");
        stateSet.labelValues("prod").setFalse("beta");

        MetricSnapshot snapshot = getMetricSnapshot("feature_flags");
        assertThat(snapshot)
                .hasType(STATESET)
                .hasTypeOfStateSet()
                .hasLabelNames("env")
                .hasStates(labels("env", "prod"), "dark_mode", "beta")
                .hasOnlyTrueStates(labels("env", "prod"), "dark_mode")
                .hasStateTrue(labels("env", "prod"), "dark_mode")
                .hasStateFalse(labels("env", "prod"), "beta")
                .hasState(labelValues("prod"), "dark_mode", true)
                .hasState(labelValues("prod"), "beta", false);

        StateSetSnapshotAssert.assertThat(stateSet.collect())
                .hasStateTrue(labels("env", "prod"), "dark_mode");

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfStateSet()
                .hasStateFalse(labels("env", "prod"), "dark_mode"), "dark_mode");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfStateSet()
                .hasStateTrue(labels("env", "prod"), "unknown_state"), "unknown_state");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfStateSet()
                .hasOnlyTrueStates(labels("env", "prod"), "beta"), "true states");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfStateSet()
                .hasStates(labels("env", "prod"), "dark_mode"), "state names");
    }

    @Test
    void testUnknown() {
        UnknownSnapshot unknownSnapshot = new UnknownSnapshot(
                new MetricMetadata("custom_unknown", "Custom unknown metric"),
                List.of(
                        new UnknownSnapshot.UnknownDataPointSnapshot(3.14, labels("k", "v"), null)
                )
        );

        assertThat(unknownSnapshot)
                .hasType(MetricType.UNKNOWN)
                .hasDataPointSize(1)
                .hasLabelNames("k")
                .hasValue(labels("k", "v"), 3.14)
                .hasValue(labelValues("v"), da -> {
                    da.isPositive();
                    da.isCloseTo(3.14, within(0.01));
                });

        UnknownSnapshotAssert.assertThat(unknownSnapshot).hasValue(labels("k", "v"), 3.14);

        expectAssertionError(() -> assertThat(unknownSnapshot).hasValue(labels("k", "v"), 2.71), "2.71");
    }

    @Test
    void testNullSnapshotFailsWithAssertionError() {
        MetricSnapshot nullSnapshot = null;
        expectAssertionError(() -> assertThat(nullSnapshot).hasName("foo"), "not to be null");
        expectAssertionError(() -> assertThat(nullSnapshot).hasCreatedTimestamp(0L), "not to be null");
        expectAssertionError(() -> assertThat(nullSnapshot).hasCreatedTimestamp(labels("k", "v"), 0L), "not to be null");
        expectAssertionError(() -> assertThat(nullSnapshot).hasCreatedTimestamp(labelValues("v"), 0L), "not to be null");
        expectAssertionError(() -> assertThat(nullSnapshot).hasScrapeTimestamp(0L), "not to be null");

        expectAssertionError(() -> CounterSnapshotAssert.assertThat(null).hasValue(1), "not to be null");
        expectAssertionError(() -> CounterSnapshotAssert.assertThat(null).hasValue(labels("k", "v"), 1), "not to be null");
        expectAssertionError(() -> CounterSnapshotAssert.assertThat(null).hasValue(labelValues("v"), 1), "not to be null");

        expectAssertionError(() -> GaugeSnapshotAssert.assertThat(null).hasValue(1), "not to be null");
        expectAssertionError(() -> GaugeSnapshotAssert.assertThat(null).hasValue(labels("k", "v"), 1), "not to be null");
        expectAssertionError(() -> GaugeSnapshotAssert.assertThat(null).hasValue(labelValues("v"), 1), "not to be null");

        expectAssertionError(() -> UnknownSnapshotAssert.assertThat(null).hasValue(1), "not to be null");
        expectAssertionError(() -> UnknownSnapshotAssert.assertThat(null).hasValue(labels("k", "v"), 1), "not to be null");
        expectAssertionError(() -> UnknownSnapshotAssert.assertThat(null).hasValue(labelValues("v"), 1), "not to be null");

        expectAssertionError(() -> InfoSnapshotAssert.assertThat(null).hasLabels(Labels.EMPTY), "not to be null");
        expectAssertionError(() -> InfoSnapshotAssert.assertThat(null).hasLabelValues(), "not to be null");

        expectAssertionError(() -> StateSetSnapshotAssert.assertThat(null).hasStateTrue("a"), "not to be null");
        expectAssertionError(() -> StateSetSnapshotAssert.assertThat(null).hasState(labelValues("v"), "a", true), "not to be null");

        expectAssertionError(() -> SummarySnapshotAssert.assertThat(null).hasCount(1), "not to be null");
        expectAssertionError(() -> SummarySnapshotAssert.assertThat(null).hasCount(labelValues("v"), 1), "not to be null");
        expectAssertionError(() -> SummarySnapshotAssert.assertThat(null).hasSum(1), "not to be null");
        expectAssertionError(() -> SummarySnapshotAssert.assertThat(null).hasSum(labelValues("v"), 1), "not to be null");
        expectAssertionError(() -> SummarySnapshotAssert.assertThat(null).hasQuantile(0.5, 1), "not to be null");
        expectAssertionError(() -> SummarySnapshotAssert.assertThat(null).hasQuantile(labelValues("v"), 0.5, 1), "not to be null");

        expectAssertionError(() -> HistogramSnapshotAssert.assertThat(null).hasCount(1), "not to be null");
        expectAssertionError(() -> HistogramSnapshotAssert.assertThat(null).hasSum(1), "not to be null");
        expectAssertionError(() -> HistogramSnapshotAssert.assertThat(null).hasBucketCount(10, 1), "not to be null");
        expectAssertionError(() -> HistogramSnapshotAssert.assertThat(null).hasBucketCount(labelValues("v"), 10, 1), "not to be null");
    }

    @Test
    void testNullArgumentsFailFast() {
        Counter counter = Counter.builder().name("null_cb_counter").help("help").register();
        Histogram histogram = Histogram.builder()
                .name("null_cb_histogram").help("help")
                .classicOnly()
                .classicUpperBounds(10)
                .register();
        Summary summary = Summary.builder()
                .name("null_cb_summary").help("help")
                .quantile(0.5, 0.05)
                .register();

        Consumer<DoubleAssert> nullDoubleAssert = null;
        Consumer<LongAssert> nullLongAssert = null;

        assertThatNullPointerException()
                .isThrownBy(() -> CounterSnapshotAssert.assertThat(counter.collect()).hasValue(nullDoubleAssert));
        assertThatNullPointerException()
                .isThrownBy(() -> CounterSnapshotAssert.assertThat(counter.collect()).hasValue((Labels) null, 1d));
        assertThatNullPointerException()
                .isThrownBy(() -> CounterSnapshotAssert.assertThat(counter.collect()).hasValue((List<String>) null, 1d));
        assertThatNullPointerException()
                .isThrownBy(() -> CounterSnapshotAssert.assertThat(counter.collect()).hasCreatedTimestamp(nullLongAssert));
        assertThatNullPointerException()
                .isThrownBy(() -> HistogramSnapshotAssert.assertThat(histogram.collect()).hasCount(nullLongAssert));
        assertThatNullPointerException()
                .isThrownBy(() -> HistogramSnapshotAssert.assertThat(histogram.collect()).hasSum(nullDoubleAssert));
        assertThatNullPointerException()
                .isThrownBy(() -> HistogramSnapshotAssert.assertThat(histogram.collect()).hasBucketCount(10, nullLongAssert));
        assertThatNullPointerException()
                .isThrownBy(() -> SummarySnapshotAssert.assertThat(summary.collect()).hasQuantile(0.5, nullDoubleAssert));
        assertThatNullPointerException()
                .isThrownBy(() -> labelValues("a", null));
    }

    @Test
    void testHasNameMatchesPrometheusName() {
        UnknownSnapshot dotted = new UnknownSnapshot(
                new MetricMetadata("app.requests.total", "help"),
                List.of(new UnknownSnapshot.UnknownDataPointSnapshot(1.0, Labels.EMPTY, null))
        );

        assertThat(dotted)
                .hasName("app.requests.total")
                .hasName("app_requests_total");
        expectAssertionError(() -> assertThat(dotted).hasName("other_name"), "prometheusName: <app_requests_total>");
    }

    @Test
    void testHasCreatedAndScrapeTimestamps() {
        long createdTs = 1_700_000_000_000L;
        long scrapeTs = 1_700_000_060_000L;
        CounterSnapshot counterSnapshot = new CounterSnapshot(
                new MetricMetadata("ts_counter", "help"),
                List.of(
                        new CounterSnapshot.CounterDataPointSnapshot(5.0, labels("env", "prod"), null, createdTs, scrapeTs),
                        new CounterSnapshot.CounterDataPointSnapshot(2.0, labels("env", "dev"), null, 0L, 0L)
                )
        );

        assertThat(counterSnapshot)
                .hasCreatedTimestamp(labels("env", "prod"), createdTs)
                .hasCreatedTimestamp(labels("env", "prod"), ts -> ts.isEqualTo(createdTs))
                .hasCreatedTimestamp(labelValues("prod"), createdTs)
                .hasCreatedTimestamp(labelValues("prod"), ts -> ts.isGreaterThan(0L))
                .hasNoCreatedTimestamp(labels("env", "dev"))
                .hasNoCreatedTimestamp(labelValues("dev"))
                .hasScrapeTimestamp(labels("env", "prod"), scrapeTs)
                .hasScrapeTimestamp(labels("env", "prod"), ts -> ts.isGreaterThan(createdTs))
                .hasScrapeTimestamp(labelValues("prod"), scrapeTs)
                .hasScrapeTimestamp(labelValues("prod"), ts -> ts.isEqualTo(scrapeTs))
                .hasNoScrapeTimestamp(labels("env", "dev"))
                .hasNoScrapeTimestamp(labelValues("dev"));

        expectAssertionError(() -> assertThat(counterSnapshot).hasCreatedTimestamp(labels("env", "prod"), createdTs + 1),
                "created timestamp");
        expectAssertionError(() -> assertThat(counterSnapshot).hasCreatedTimestamp(labelValues("prod"), createdTs + 1),
                "created timestamp");
        expectAssertionError(() -> assertThat(counterSnapshot).hasCreatedTimestamp(labels("env", "dev"), createdTs),
                "created timestamp");
        expectAssertionError(() -> assertThat(counterSnapshot).hasNoCreatedTimestamp(labels("env", "prod")),
                "not to have a created timestamp");
        expectAssertionError(() -> assertThat(counterSnapshot).hasScrapeTimestamp(labels("env", "dev"), scrapeTs),
                "scrape timestamp");
        expectAssertionError(() -> assertThat(counterSnapshot).hasNoScrapeTimestamp(labels("env", "prod")),
                "not to have a scrape timestamp");

        // Unlabeled scrape & no created timestamp
        GaugeSnapshot unlabeledGauge = new GaugeSnapshot(
                new MetricMetadata("ts_gauge", "help"),
                List.of(new GaugeSnapshot.GaugeDataPointSnapshot(1.0, Labels.EMPTY, null, scrapeTs))
        );
        assertThat(unlabeledGauge)
                .hasNoCreatedTimestamp()
                .hasScrapeTimestamp(scrapeTs)
                .hasScrapeTimestamp(ts -> ts.isEqualTo(scrapeTs));
        expectAssertionError(() -> assertThat(unlabeledGauge).hasNoScrapeTimestamp(), "not to have a scrape timestamp");
        expectAssertionError(() -> assertThat(unlabeledGauge).hasCreatedTimestamp(0L), "created timestamp");
    }

    @Test
    void testGaugeHistogramAndNativeOnlyHistogram() {
        HistogramSnapshot gaugeHistogram = HistogramSnapshot.builder()
                .name("gauge_hist")
                .help("help")
                .gaugeHistogram(true)
                .dataPoint(HistogramSnapshot.HistogramDataPointSnapshot.builder()
                        .classicHistogramBuckets(ClassicHistogramBuckets.of(
                                new double[]{10.0, Double.POSITIVE_INFINITY},
                                new long[]{2, 1}
                        ))
                        .sum(25.0)
                        .build())
                .build();

        assertThat(gaugeHistogram)
                .isGaugeHistogram()
                .hasBucketCount(10.0, count -> count.isEqualTo(2L))
                .hasBucketCount(Double.POSITIVE_INFINITY, count -> count.isEqualTo(3L));
        expectAssertionError(() -> assertThat(gaugeHistogram).isNotGaugeHistogram(), "not to be a gauge histogram");

        Histogram nativeOnly = Histogram.builder()
                .name("native_only_hist").help("help")
                .nativeOnly()
                .register();
        nativeOnly.observe(5.0);

        MetricSnapshot nativeSnapshot = getMetricSnapshot("native_only_hist");
        assertThat(nativeSnapshot)
                .hasTypeOfHistogram()
                .hasNativeHistogramData()
                .hasCount(1)
                .hasSum(5.0);
        expectAssertionError(() -> assertThat(nativeSnapshot).hasTypeOfHistogram().hasBucketCount(10, 1),
                "classic histogram buckets");
    }

    @Test
    void testStateSetUnlabeled() {
        StateSet stateSet = StateSet.builder()
                .name("unlabeled_flags").help("Flags")
                .states("enabled", "disabled")
                .register();
        stateSet.setTrue("enabled");
        stateSet.setFalse("disabled");

        MetricSnapshot snapshot = getMetricSnapshot("unlabeled_flags");
        assertThat(snapshot)
                .hasTypeOfStateSet()
                .hasStates("enabled", "disabled")
                .hasOnlyTrueStates("enabled")
                .hasState("enabled", true)
                .hasState("disabled", false)
                .hasStateTrue("enabled")
                .hasStateFalse("disabled");

        expectAssertionError(() -> assertThat(snapshot).hasTypeOfStateSet().hasStateFalse("enabled"), "enabled");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfStateSet().hasStateTrue("disabled"), "disabled");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfStateSet().hasStateTrue("missing"), "missing");
    }

    @Test
    void testTypeNarrowingPreservesAssertionInfoAndLazySupplier() {
        Counter counter = Counter.builder().name("info_preserve_counter").help("help").register();
        counter.inc(5);
        MetricSnapshot snapshot = getMetricSnapshot("info_preserve_counter");

        assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(() -> assertThat(snapshot).as("my counter").hasTypeOfCounter().hasValue(99))
                .withMessageContaining("[my counter]");

        assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(() -> assertThat(snapshot).withFailMessage("custom failure").hasTypeOfCounter().hasValue(99))
                .withMessage("custom failure");

        assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(() -> assertThat(snapshot)
                        .withFailMessage(() -> "supplier custom failure")
                        .hasTypeOfCounter()
                        .hasValue(99))
                .withMessage("supplier custom failure");
    }

    @Test
    void testTypedAssertThatOverloads() {
        Counter counter = Counter.builder().name("typed_counter").help("help").build();
        counter.inc(3);
        assertThat(counter.collect()).hasValue(3);
        assertThat((io.prometheus.metrics.model.registry.Collector) counter).hasTypeOfCounter().hasValue(3);

        Gauge gauge = Gauge.builder().name("typed_gauge").help("help").build();
        gauge.set(7);
        assertThat(gauge.collect()).hasValue(7);

        Histogram histogram = Histogram.builder().name("typed_histogram").help("help").build();
        histogram.observe(2);
        assertThat(histogram.collect()).hasCount(1).hasSum(2);

        Summary summary = Summary.builder().name("typed_summary").help("help").build();
        summary.observe(4);
        assertThat(summary.collect()).hasCount(1).hasSum(4);

        Info info = Info.builder().name("typed_info").help("help").build();
        assertThat(info.collect()).hasLabels(Labels.EMPTY);

        StateSet stateSet = StateSet.builder().name("typed_stateset").help("help").states("on").build();
        stateSet.setTrue("on");
        assertThat(stateSet.collect()).hasStateTrue("on");
    }

    @Test
    void testHasLabelNamesChecksAllDataPoints() {
        UnknownSnapshot heterogeneous = new UnknownSnapshot(
                new MetricMetadata("heterogeneous_labels", "help"),
                List.of(
                        new UnknownSnapshot.UnknownDataPointSnapshot(1.0, labels("k1", "v1"), null),
                        new UnknownSnapshot.UnknownDataPointSnapshot(2.0, labels("k2", "v2"), null)
                )
        );

        expectAssertionError(() -> assertThat(heterogeneous).hasLabelNames("k1"), "k1");
    }

    static void expectAssertionError(ThrowableAssert.ThrowingCallable throwingCallable, String expectedMessageFragment) {
        assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(throwingCallable)
                .withMessageContaining(expectedMessageFragment);
    }
}
