package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.registry.Collector;
import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.assertj.core.api.AbstractSoftAssertions;
import org.assertj.core.api.AutoCloseableSoftAssertionsProvider;
import org.assertj.core.api.SoftAssertionsProvider;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Soft assertions for Prometheus Java Client 1.x types, collecting all failures before reporting them together.
 * <p>
 * Usage with {@link #assertSoftly(Consumer)}:
 * <pre>{@code
 * PrometheusSoftAssertions.assertSoftly(softly -> {
 *     softly.assertThat(registry).metric("http_requests").hasTypeOfCounter().hasValue(42);
 *     softly.assertThat(gauge.collect()).hasValue(10);
 * });
 * }</pre>
 * Or with try-with-resources:
 * <pre>{@code
 * try (PrometheusSoftAssertions softly = new PrometheusSoftAssertions()) {
 *     softly.assertThat(counter.collect()).hasValue(42);
 * }
 * }</pre>
 */
public class PrometheusSoftAssertions extends AbstractSoftAssertions implements AutoCloseableSoftAssertionsProvider {

    /**
     * Creates a new {@link PrometheusSoftAssertions} instance.
     */
    public PrometheusSoftAssertions() {
        super();
    }

    /**
     * Convenience entry point that creates a {@link PrometheusSoftAssertions}, passes it to {@code softly},
     * and calls {@link #assertAll()} afterwards.
     *
     * @param softly consumer executing soft assertions.
     */
    public static void assertSoftly(Consumer<PrometheusSoftAssertions> softly) {
        SoftAssertionsProvider.assertSoftly(PrometheusSoftAssertions.class, softly);
    }

    /**
     * Creates a soft assertion for a {@link MetricSnapshot}.
     *
     * @param actual the metric snapshot.
     * @return proxied assertion instance.
     */
    public MetricSnapshotAssert assertThat(@Nullable MetricSnapshot actual) {
        return proxy(MetricSnapshotAssert.class, MetricSnapshot.class, actual);
    }

    /**
     * Collects a snapshot from {@link Collector} and creates a soft assertion for it.
     *
     * @param collector the collector.
     * @return proxied assertion instance.
     */
    public MetricSnapshotAssert assertThat(@Nullable Collector collector) {
        return proxy(MetricSnapshotAssert.class, MetricSnapshot.class,
                collector != null ? collector.collect() : null);
    }

    /**
     * Creates a soft assertion for a {@link CounterSnapshot}.
     *
     * @param actual the counter snapshot.
     * @return proxied assertion instance.
     */
    public CounterSnapshotAssert assertThat(@Nullable CounterSnapshot actual) {
        return proxy(CounterSnapshotAssert.class, CounterSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link GaugeSnapshot}.
     *
     * @param actual the gauge snapshot.
     * @return proxied assertion instance.
     */
    public GaugeSnapshotAssert assertThat(@Nullable GaugeSnapshot actual) {
        return proxy(GaugeSnapshotAssert.class, GaugeSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link HistogramSnapshot}.
     *
     * @param actual the histogram snapshot.
     * @return proxied assertion instance.
     */
    public HistogramSnapshotAssert assertThat(@Nullable HistogramSnapshot actual) {
        return proxy(HistogramSnapshotAssert.class, HistogramSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link SummarySnapshot}.
     *
     * @param actual the summary snapshot.
     * @return proxied assertion instance.
     */
    public SummarySnapshotAssert assertThat(@Nullable SummarySnapshot actual) {
        return proxy(SummarySnapshotAssert.class, SummarySnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for an {@link InfoSnapshot}.
     *
     * @param actual the info snapshot.
     * @return proxied assertion instance.
     */
    public InfoSnapshotAssert assertThat(@Nullable InfoSnapshot actual) {
        return proxy(InfoSnapshotAssert.class, InfoSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link StateSetSnapshot}.
     *
     * @param actual the state set snapshot.
     * @return proxied assertion instance.
     */
    public StateSetSnapshotAssert assertThat(@Nullable StateSetSnapshot actual) {
        return proxy(StateSetSnapshotAssert.class, StateSetSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for an {@link UnknownSnapshot}.
     *
     * @param actual the unknown snapshot.
     * @return proxied assertion instance.
     */
    public UnknownSnapshotAssert assertThat(@Nullable UnknownSnapshot actual) {
        return proxy(UnknownSnapshotAssert.class, UnknownSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for {@link MetricSnapshots}.
     *
     * @param actual the metric snapshots.
     * @return proxied assertion instance.
     */
    public MetricSnapshotsAssert assertThat(@Nullable MetricSnapshots actual) {
        return proxy(MetricSnapshotsAssert.class, MetricSnapshots.class, actual);
    }

    /**
     * Scrapes {@link PrometheusRegistry} and creates a soft assertion for its snapshots.
     *
     * @param registry the registry to scrape.
     * @return proxied assertion instance.
     */
    public MetricSnapshotsAssert assertThat(@Nullable PrometheusRegistry registry) {
        return proxy(MetricSnapshotsAssert.class, MetricSnapshots.class,
                registry != null ? registry.scrape() : null);
    }

    /**
     * Collects snapshots from {@link MultiCollector} and creates a soft assertion for them.
     *
     * @param collector the multi-collector.
     * @return proxied assertion instance.
     */
    public MetricSnapshotsAssert assertThat(@Nullable MultiCollector collector) {
        return proxy(MetricSnapshotsAssert.class, MetricSnapshots.class,
                collector != null ? collector.collect() : null);
    }

    /**
     * Creates a soft assertion for an {@link Exemplar}.
     *
     * @param actual the exemplar.
     * @return proxied assertion instance.
     */
    public ExemplarAssert assertThat(@Nullable Exemplar actual) {
        return proxy(ExemplarAssert.class, Exemplar.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link CounterSnapshot.CounterDataPointSnapshot}.
     *
     * @param actual the counter data point snapshot.
     * @return proxied assertion instance.
     */
    public CounterDataPointSnapshotAssert assertThat(
            CounterSnapshot.@Nullable CounterDataPointSnapshot actual) {
        return proxy(CounterDataPointSnapshotAssert.class, CounterSnapshot.CounterDataPointSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link GaugeSnapshot.GaugeDataPointSnapshot}.
     *
     * @param actual the gauge data point snapshot.
     * @return proxied assertion instance.
     */
    public GaugeDataPointSnapshotAssert assertThat(
            GaugeSnapshot.@Nullable GaugeDataPointSnapshot actual) {
        return proxy(GaugeDataPointSnapshotAssert.class, GaugeSnapshot.GaugeDataPointSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link HistogramSnapshot.HistogramDataPointSnapshot}.
     *
     * @param actual the histogram data point snapshot.
     * @return proxied assertion instance.
     */
    public HistogramDataPointSnapshotAssert assertThat(
            HistogramSnapshot.@Nullable HistogramDataPointSnapshot actual) {
        return proxy(HistogramDataPointSnapshotAssert.class, HistogramSnapshot.HistogramDataPointSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link SummarySnapshot.SummaryDataPointSnapshot}.
     *
     * @param actual the summary data point snapshot.
     * @return proxied assertion instance.
     */
    public SummaryDataPointSnapshotAssert assertThat(
            SummarySnapshot.@Nullable SummaryDataPointSnapshot actual) {
        return proxy(SummaryDataPointSnapshotAssert.class, SummarySnapshot.SummaryDataPointSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for an {@link InfoSnapshot.InfoDataPointSnapshot}.
     *
     * @param actual the info data point snapshot.
     * @return proxied assertion instance.
     */
    public InfoDataPointSnapshotAssert assertThat(
            InfoSnapshot.@Nullable InfoDataPointSnapshot actual) {
        return proxy(InfoDataPointSnapshotAssert.class, InfoSnapshot.InfoDataPointSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for a {@link StateSetSnapshot.StateSetDataPointSnapshot}.
     *
     * @param actual the state set data point snapshot.
     * @return proxied assertion instance.
     */
    public StateSetDataPointSnapshotAssert assertThat(
            StateSetSnapshot.@Nullable StateSetDataPointSnapshot actual) {
        return proxy(StateSetDataPointSnapshotAssert.class, StateSetSnapshot.StateSetDataPointSnapshot.class, actual);
    }

    /**
     * Creates a soft assertion for an {@link UnknownSnapshot.UnknownDataPointSnapshot}.
     *
     * @param actual the unknown data point snapshot.
     * @return proxied assertion instance.
     */
    public UnknownDataPointSnapshotAssert assertThat(
            UnknownSnapshot.@Nullable UnknownDataPointSnapshot actual) {
        return proxy(UnknownDataPointSnapshotAssert.class, UnknownSnapshot.UnknownDataPointSnapshot.class, actual);
    }
}
