package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.registry.Collector;
import io.prometheus.metrics.model.registry.MetricType;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * AssertJ entry point for Prometheus {@link MetricSnapshot} assertions.
 * <p>
 * Recommended usage:
 * <pre>{@code
 * MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_metric");
 * MetricSnapshotAssert.assertThat(snapshot)
 *     .hasTypeOfCounter()
 *     .hasValue(labels("status", "ok"), 42d);
 * }</pre>
 *
 * @see PrometheusAssertions
 */
public class MetricSnapshotAssert extends AbstractMetricSnapshotAssert<MetricSnapshotAssert, MetricSnapshot> {

    /**
     * Creates a new assertion instance. Prefer {@link #assertThat(MetricSnapshot)} or
     * {@link PrometheusAssertions#assertThat(MetricSnapshot)}.
     *
     * @param actual the metric snapshot.
     */
    public MetricSnapshotAssert(@Nullable MetricSnapshot actual) {
        super(actual, MetricSnapshotAssert.class);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#INFO} and narrows to {@link InfoSnapshotAssert}.
     *
     * @return an {@link InfoSnapshotAssert} for the snapshot.
     */
    public InfoSnapshotAssert hasTypeOfInfo() {
        hasType(MetricType.INFO);
        InfoSnapshot target = actual instanceof InfoSnapshot s ? s : null;
        return extracting(ignored -> target, InfoSnapshotAssert::new);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#COUNTER} and narrows to {@link CounterSnapshotAssert}.
     *
     * @return a {@link CounterSnapshotAssert} for the snapshot.
     */
    public CounterSnapshotAssert hasTypeOfCounter() {
        hasType(MetricType.COUNTER);
        CounterSnapshot target = actual instanceof CounterSnapshot s ? s : null;
        return extracting(ignored -> target, CounterSnapshotAssert::new);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#GAUGE} and narrows to {@link GaugeSnapshotAssert}.
     *
     * @return a {@link GaugeSnapshotAssert} for the snapshot.
     */
    public GaugeSnapshotAssert hasTypeOfGauge() {
        hasType(MetricType.GAUGE);
        GaugeSnapshot target = actual instanceof GaugeSnapshot s ? s : null;
        return extracting(ignored -> target, GaugeSnapshotAssert::new);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#SUMMARY} and narrows to {@link SummarySnapshotAssert}.
     *
     * @return a {@link SummarySnapshotAssert} for the snapshot.
     */
    public SummarySnapshotAssert hasTypeOfSummary() {
        hasType(MetricType.SUMMARY);
        SummarySnapshot target = actual instanceof SummarySnapshot s ? s : null;
        return extracting(ignored -> target, SummarySnapshotAssert::new);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#HISTOGRAM} and narrows to {@link HistogramSnapshotAssert}.
     *
     * @return a {@link HistogramSnapshotAssert} for the snapshot.
     */
    public HistogramSnapshotAssert hasTypeOfHistogram() {
        hasType(MetricType.HISTOGRAM);
        HistogramSnapshot target = actual instanceof HistogramSnapshot s ? s : null;
        return extracting(ignored -> target, HistogramSnapshotAssert::new);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#STATESET} and narrows to {@link StateSetSnapshotAssert}.
     *
     * @return a {@link StateSetSnapshotAssert} for the snapshot.
     */
    public StateSetSnapshotAssert hasTypeOfStateSet() {
        hasType(MetricType.STATESET);
        StateSetSnapshot target = actual instanceof StateSetSnapshot s ? s : null;
        return extracting(ignored -> target, StateSetSnapshotAssert::new);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#UNKNOWN} and narrows to {@link UnknownSnapshotAssert}.
     *
     * @return an {@link UnknownSnapshotAssert} for the snapshot.
     */
    public UnknownSnapshotAssert hasTypeOfUnknown() {
        hasType(MetricType.UNKNOWN);
        UnknownSnapshot target = actual instanceof UnknownSnapshot s ? s : null;
        return extracting(ignored -> target, UnknownSnapshotAssert::new);
    }

    /**
     * Creates a new assertion for the given {@link MetricSnapshot}.
     *
     * @param actual the metric snapshot.
     * @return new assertion instance.
     */
    public static MetricSnapshotAssert assertThat(@Nullable MetricSnapshot actual) {
        return new MetricSnapshotAssert(actual);
    }

    /**
     * Collects a snapshot from the given {@link Collector} and creates a new assertion for it.
     *
     * @param collector the collector to collect from (if {@code null}, asserts on a {@code null} snapshot).
     * @return new assertion instance.
     */
    public static MetricSnapshotAssert assertThat(@Nullable Collector collector) {
        return new MetricSnapshotAssert(collector != null ? collector.collect() : null);
    }

    /**
     * Creates a new assertion for the given {@link CounterSnapshot}.
     *
     * @param actual the counter snapshot.
     * @return new assertion instance.
     */
    public static CounterSnapshotAssert assertThat(@Nullable CounterSnapshot actual) {
        return CounterSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link GaugeSnapshot}.
     *
     * @param actual the gauge snapshot.
     * @return new assertion instance.
     */
    public static GaugeSnapshotAssert assertThat(@Nullable GaugeSnapshot actual) {
        return GaugeSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link HistogramSnapshot}.
     *
     * @param actual the histogram snapshot.
     * @return new assertion instance.
     */
    public static HistogramSnapshotAssert assertThat(@Nullable HistogramSnapshot actual) {
        return HistogramSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link SummarySnapshot}.
     *
     * @param actual the summary snapshot.
     * @return new assertion instance.
     */
    public static SummarySnapshotAssert assertThat(@Nullable SummarySnapshot actual) {
        return SummarySnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link InfoSnapshot}.
     *
     * @param actual the info snapshot.
     * @return new assertion instance.
     */
    public static InfoSnapshotAssert assertThat(@Nullable InfoSnapshot actual) {
        return InfoSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link StateSetSnapshot}.
     *
     * @param actual the state set snapshot.
     * @return new assertion instance.
     */
    public static StateSetSnapshotAssert assertThat(@Nullable StateSetSnapshot actual) {
        return StateSetSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link UnknownSnapshot}.
     *
     * @param actual the unknown snapshot.
     * @return new assertion instance.
     */
    public static UnknownSnapshotAssert assertThat(@Nullable UnknownSnapshot actual) {
        return UnknownSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates {@link Labels} from alternating name/value pairs. DSL syntactic sugar for {@link Labels#of(String...)}.
     *
     * @param keyValuePairs alternating label names and values (e.g. {@code "method", "GET", "status", "200"}).
     * @return the {@link Labels} instance.
     */
    public static Labels labels(String... keyValuePairs) {
        Objects.requireNonNull(keyValuePairs, "keyValuePairs must not be null");
        return Labels.of(keyValuePairs);
    }

    /**
     * Returns vararg label values as an immutable list. DSL syntactic sugar for positional label matching
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the label values (must not be {@code null} or contain {@code null} elements).
     * @return an unmodifiable list of label values.
     */
    public static List<String> labelValues(String... labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        return List.of(labelValues);
    }
}
