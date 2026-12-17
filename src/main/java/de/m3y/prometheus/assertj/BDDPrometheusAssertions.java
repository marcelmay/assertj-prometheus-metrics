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
 * BDD-style ({@code then(...)}) entry point for Prometheus Java Client 1.x assertions.
 *
 * @see PrometheusAssertions
 */
public class BDDPrometheusAssertions {

    /**
     * Protected constructor allowing subclassing if desired.
     */
    protected BDDPrometheusAssertions() {
    }

    /**
     * Creates a new assertion for a {@link MetricSnapshot}.
     *
     * @param actual the metric snapshot.
     * @return new assertion instance.
     */
    public static MetricSnapshotAssert then(@Nullable MetricSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Collects a snapshot from the given {@link Collector} and creates a new assertion for it.
     *
     * @param collector the collector.
     * @return new assertion instance.
     */
    public static MetricSnapshotAssert then(@Nullable Collector collector) {
        return PrometheusAssertions.assertThat(collector);
    }

    /**
     * Creates a new assertion for a {@link CounterSnapshot}.
     *
     * @param actual the counter snapshot.
     * @return new assertion instance.
     */
    public static CounterSnapshotAssert then(@Nullable CounterSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link GaugeSnapshot}.
     *
     * @param actual the gauge snapshot.
     * @return new assertion instance.
     */
    public static GaugeSnapshotAssert then(@Nullable GaugeSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link HistogramSnapshot}.
     *
     * @param actual the histogram snapshot.
     * @return new assertion instance.
     */
    public static HistogramSnapshotAssert then(@Nullable HistogramSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link SummarySnapshot}.
     *
     * @param actual the summary snapshot.
     * @return new assertion instance.
     */
    public static SummarySnapshotAssert then(@Nullable SummarySnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link InfoSnapshot}.
     *
     * @param actual the info snapshot.
     * @return new assertion instance.
     */
    public static InfoSnapshotAssert then(@Nullable InfoSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link StateSetSnapshot}.
     *
     * @param actual the state set snapshot.
     * @return new assertion instance.
     */
    public static StateSetSnapshotAssert then(@Nullable StateSetSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link UnknownSnapshot}.
     *
     * @param actual the unknown snapshot.
     * @return new assertion instance.
     */
    public static UnknownSnapshotAssert then(@Nullable UnknownSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for {@link MetricSnapshots}.
     *
     * @param actual the metric snapshots.
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert then(@Nullable MetricSnapshots actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Scrapes the given {@link PrometheusRegistry} and creates a new assertion for its snapshots.
     *
     * @param registry the registry to scrape.
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert then(@Nullable PrometheusRegistry registry) {
        return PrometheusAssertions.assertThat(registry);
    }

    /**
     * Collects snapshots from the given {@link MultiCollector} and creates a new assertion for them.
     *
     * @param collector the multi-collector.
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert then(@Nullable MultiCollector collector) {
        return PrometheusAssertions.assertThat(collector);
    }

    /**
     * Creates a new assertion for an {@link Exemplar}.
     *
     * @param actual the exemplar.
     * @return new assertion instance.
     */
    public static ExemplarAssert then(@Nullable Exemplar actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link CounterSnapshot.CounterDataPointSnapshot}.
     *
     * @param actual the counter data point snapshot.
     * @return new assertion instance.
     */
    public static CounterDataPointSnapshotAssert then(
            CounterSnapshot.@Nullable CounterDataPointSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link GaugeSnapshot.GaugeDataPointSnapshot}.
     *
     * @param actual the gauge data point snapshot.
     * @return new assertion instance.
     */
    public static GaugeDataPointSnapshotAssert then(
            GaugeSnapshot.@Nullable GaugeDataPointSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link HistogramSnapshot.HistogramDataPointSnapshot}.
     *
     * @param actual the histogram data point snapshot.
     * @return new assertion instance.
     */
    public static HistogramDataPointSnapshotAssert then(
            HistogramSnapshot.@Nullable HistogramDataPointSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link SummarySnapshot.SummaryDataPointSnapshot}.
     *
     * @param actual the summary data point snapshot.
     * @return new assertion instance.
     */
    public static SummaryDataPointSnapshotAssert then(
            SummarySnapshot.@Nullable SummaryDataPointSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link InfoSnapshot.InfoDataPointSnapshot}.
     *
     * @param actual the info data point snapshot.
     * @return new assertion instance.
     */
    public static InfoDataPointSnapshotAssert then(
            InfoSnapshot.@Nullable InfoDataPointSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for a {@link StateSetSnapshot.StateSetDataPointSnapshot}.
     *
     * @param actual the state set data point snapshot.
     * @return new assertion instance.
     */
    public static StateSetDataPointSnapshotAssert then(
            StateSetSnapshot.@Nullable StateSetDataPointSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates a new assertion for an {@link UnknownSnapshot.UnknownDataPointSnapshot}.
     *
     * @param actual the unknown data point snapshot.
     * @return new assertion instance.
     */
    public static UnknownDataPointSnapshotAssert then(
            UnknownSnapshot.@Nullable UnknownDataPointSnapshot actual) {
        return PrometheusAssertions.assertThat(actual);
    }

    /**
     * Creates {@link Labels} from alternating name/value pairs.
     *
     * @param keyValuePairs alternating label names and values.
     * @return the {@link Labels} instance.
     */
    public static Labels labels(String... keyValuePairs) {
        return PrometheusAssertions.labels(keyValuePairs);
    }

    /**
     * Returns vararg label values as an unmodifiable list for positional label matching.
     *
     * @param labelValues the label values.
     * @return an unmodifiable list of label values.
     */
    public static List<String> labelValues(String... labelValues) {
        return PrometheusAssertions.labelValues(labelValues);
    }
}
