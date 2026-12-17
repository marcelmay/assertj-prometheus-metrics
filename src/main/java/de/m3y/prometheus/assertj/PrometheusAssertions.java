package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.registry.Collector;
import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Unified AssertJ entry point for Prometheus Java Client 1.x assertions.
 * <p>
 * Pairs cleanly with {@link BDDPrometheusAssertions}, {@link PrometheusSoftAssertions},
 * and {@link PrometheusAssertFactories}.
 * <pre>{@code
 * PrometheusAssertions.assertThat(registry)
 *     .containsMetric("http_requests")
 *     .metric("http_requests")
 *     .hasTypeOfCounter()
 *     .hasValue(labels("status", "200"), 42);
 * }</pre>
 */
public class PrometheusAssertions {

    /**
     * Protected constructor allowing subclassing if desired.
     */
    protected PrometheusAssertions() {
    }

    /**
     * Creates a new assertion for a {@link MetricSnapshot}.
     *
     * @param actual the metric snapshot.
     * @return new assertion instance.
     */
    public static MetricSnapshotAssert assertThat(@Nullable MetricSnapshot actual) {
        return MetricSnapshotAssert.assertThat(actual);
    }

    /**
     * Collects a snapshot from the given {@link Collector} and creates a new assertion for it.
     *
     * @param collector the collector.
     * @return new assertion instance.
     */
    public static MetricSnapshotAssert assertThat(@Nullable Collector collector) {
        return MetricSnapshotAssert.assertThat(collector);
    }

    /**
     * Creates a new assertion for a {@link CounterSnapshot}.
     *
     * @param actual the counter snapshot.
     * @return new assertion instance.
     */
    public static CounterSnapshotAssert assertThat(@Nullable CounterSnapshot actual) {
        return CounterSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link GaugeSnapshot}.
     *
     * @param actual the gauge snapshot.
     * @return new assertion instance.
     */
    public static GaugeSnapshotAssert assertThat(@Nullable GaugeSnapshot actual) {
        return GaugeSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link HistogramSnapshot}.
     *
     * @param actual the histogram snapshot.
     * @return new assertion instance.
     */
    public static HistogramSnapshotAssert assertThat(@Nullable HistogramSnapshot actual) {
        return HistogramSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link SummarySnapshot}.
     *
     * @param actual the summary snapshot.
     * @return new assertion instance.
     */
    public static SummarySnapshotAssert assertThat(@Nullable SummarySnapshot actual) {
        return SummarySnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link InfoSnapshot}.
     *
     * @param actual the info snapshot.
     * @return new assertion instance.
     */
    public static InfoSnapshotAssert assertThat(@Nullable InfoSnapshot actual) {
        return InfoSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link StateSetSnapshot}.
     *
     * @param actual the state set snapshot.
     * @return new assertion instance.
     */
    public static StateSetSnapshotAssert assertThat(@Nullable StateSetSnapshot actual) {
        return StateSetSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link UnknownSnapshot}.
     *
     * @param actual the unknown snapshot.
     * @return new assertion instance.
     */
    public static UnknownSnapshotAssert assertThat(@Nullable UnknownSnapshot actual) {
        return UnknownSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for {@link MetricSnapshots}.
     *
     * @param actual the metric snapshots.
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert assertThat(@Nullable MetricSnapshots actual) {
        return MetricSnapshotsAssert.assertThat(actual);
    }

    /**
     * Scrapes the given {@link PrometheusRegistry} and creates a new assertion for its snapshots.
     *
     * @param registry the registry to scrape.
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert assertThat(@Nullable PrometheusRegistry registry) {
        return MetricSnapshotsAssert.assertThat(registry);
    }

    /**
     * Collects snapshots from the given {@link MultiCollector} and creates a new assertion for them.
     *
     * @param collector the multi-collector.
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert assertThat(@Nullable MultiCollector collector) {
        return MetricSnapshotsAssert.assertThat(collector);
    }

    /**
     * Creates a new assertion for an {@link Exemplar}.
     *
     * @param actual the exemplar.
     * @return new assertion instance.
     */
    public static ExemplarAssert assertThat(@Nullable Exemplar actual) {
        return ExemplarAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link CounterSnapshot.CounterDataPointSnapshot}.
     *
     * @param actual the counter data point snapshot.
     * @return new assertion instance.
     */
    public static CounterDataPointSnapshotAssert assertThat(
            CounterSnapshot.@Nullable CounterDataPointSnapshot actual) {
        return CounterDataPointSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link GaugeSnapshot.GaugeDataPointSnapshot}.
     *
     * @param actual the gauge data point snapshot.
     * @return new assertion instance.
     */
    public static GaugeDataPointSnapshotAssert assertThat(
            GaugeSnapshot.@Nullable GaugeDataPointSnapshot actual) {
        return GaugeDataPointSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link HistogramSnapshot.HistogramDataPointSnapshot}.
     *
     * @param actual the histogram data point snapshot.
     * @return new assertion instance.
     */
    public static HistogramDataPointSnapshotAssert assertThat(
            HistogramSnapshot.@Nullable HistogramDataPointSnapshot actual) {
        return HistogramDataPointSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link SummarySnapshot.SummaryDataPointSnapshot}.
     *
     * @param actual the summary data point snapshot.
     * @return new assertion instance.
     */
    public static SummaryDataPointSnapshotAssert assertThat(
            SummarySnapshot.@Nullable SummaryDataPointSnapshot actual) {
        return SummaryDataPointSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link InfoSnapshot.InfoDataPointSnapshot}.
     *
     * @param actual the info data point snapshot.
     * @return new assertion instance.
     */
    public static InfoDataPointSnapshotAssert assertThat(
            InfoSnapshot.@Nullable InfoDataPointSnapshot actual) {
        return InfoDataPointSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link StateSetSnapshot.StateSetDataPointSnapshot}.
     *
     * @param actual the state set data point snapshot.
     * @return new assertion instance.
     */
    public static StateSetDataPointSnapshotAssert assertThat(
            StateSetSnapshot.@Nullable StateSetDataPointSnapshot actual) {
        return StateSetDataPointSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link UnknownSnapshot.UnknownDataPointSnapshot}.
     *
     * @param actual the unknown data point snapshot.
     * @return new assertion instance.
     */
    public static UnknownDataPointSnapshotAssert assertThat(
            UnknownSnapshot.@Nullable UnknownDataPointSnapshot actual) {
        return UnknownDataPointSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates {@link Labels} from alternating name/value pairs.
     *
     * @param keyValuePairs alternating label names and values.
     * @return the {@link Labels} instance.
     */
    public static Labels labels(String... keyValuePairs) {
        return MetricSnapshotAssert.labels(keyValuePairs);
    }

    /**
     * Returns vararg label values as an unmodifiable list for positional label matching.
     *
     * @param labelValues the label values.
     * @return an unmodifiable list of label values.
     */
    public static List<String> labelValues(String... labelValues) {
        return MetricSnapshotAssert.labelValues(labelValues);
    }
}
