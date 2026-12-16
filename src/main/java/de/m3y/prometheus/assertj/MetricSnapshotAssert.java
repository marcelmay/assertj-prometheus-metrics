package de.m3y.prometheus.assertj;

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

import java.util.Arrays;
import java.util.List;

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
 */
public class MetricSnapshotAssert extends AbstractMetricSnapshotAssert<MetricSnapshotAssert, MetricSnapshot> {

    /**
     * Should not be directly instantiated. Use {@link #assertThat(MetricSnapshot)}.
     *
     * @param actual the metric snapshot.
     */
    protected MetricSnapshotAssert(MetricSnapshot actual) {
        super(actual, MetricSnapshotAssert.class);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#INFO} and narrows to {@link InfoSnapshotAssert}.
     *
     * @return an {@link InfoSnapshotAssert} for the snapshot.
     */
    public InfoSnapshotAssert hasTypeOfInfo() {
        hasType(MetricType.INFO);
        return new InfoSnapshotAssert((InfoSnapshot) actual).copyAssertionStateFrom(this);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#COUNTER} and narrows to {@link CounterSnapshotAssert}.
     *
     * @return a {@link CounterSnapshotAssert} for the snapshot.
     */
    public CounterSnapshotAssert hasTypeOfCounter() {
        hasType(MetricType.COUNTER);
        return new CounterSnapshotAssert((CounterSnapshot) actual).copyAssertionStateFrom(this);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#GAUGE} and narrows to {@link GaugeSnapshotAssert}.
     *
     * @return a {@link GaugeSnapshotAssert} for the snapshot.
     */
    public GaugeSnapshotAssert hasTypeOfGauge() {
        hasType(MetricType.GAUGE);
        return new GaugeSnapshotAssert((GaugeSnapshot) actual).copyAssertionStateFrom(this);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#SUMMARY} and narrows to {@link SummarySnapshotAssert}.
     *
     * @return a {@link SummarySnapshotAssert} for the snapshot.
     */
    public SummarySnapshotAssert hasTypeOfSummary() {
        hasType(MetricType.SUMMARY);
        return new SummarySnapshotAssert((SummarySnapshot) actual).copyAssertionStateFrom(this);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#HISTOGRAM} and narrows to {@link HistogramSnapshotAssert}.
     *
     * @return a {@link HistogramSnapshotAssert} for the snapshot.
     */
    public HistogramSnapshotAssert hasTypeOfHistogram() {
        hasType(MetricType.HISTOGRAM);
        return new HistogramSnapshotAssert((HistogramSnapshot) actual).copyAssertionStateFrom(this);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#STATESET} and narrows to {@link StateSetSnapshotAssert}.
     *
     * @return a {@link StateSetSnapshotAssert} for the snapshot.
     */
    public StateSetSnapshotAssert hasTypeOfStateSet() {
        hasType(MetricType.STATESET);
        return new StateSetSnapshotAssert((StateSetSnapshot) actual).copyAssertionStateFrom(this);
    }

    /**
     * Asserts that the snapshot is of type {@link MetricType#UNKNOWN} and narrows to {@link UnknownSnapshotAssert}.
     *
     * @return an {@link UnknownSnapshotAssert} for the snapshot.
     */
    public UnknownSnapshotAssert hasTypeOfUnknown() {
        hasType(MetricType.UNKNOWN);
        return new UnknownSnapshotAssert((UnknownSnapshot) actual).copyAssertionStateFrom(this);
    }

    /**
     * Creates a new assertion for the given {@link MetricSnapshot}.
     *
     * @param actual the metric snapshot.
     * @return new assertion instance.
     */
    public static MetricSnapshotAssert assertThat(MetricSnapshot actual) {
        return new MetricSnapshotAssert(actual);
    }

    /**
     * Creates a new assertion for the given {@link CounterSnapshot}.
     *
     * @param actual the counter snapshot.
     * @return new assertion instance.
     */
    public static CounterSnapshotAssert assertThat(CounterSnapshot actual) {
        return CounterSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link GaugeSnapshot}.
     *
     * @param actual the gauge snapshot.
     * @return new assertion instance.
     */
    public static GaugeSnapshotAssert assertThat(GaugeSnapshot actual) {
        return GaugeSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link HistogramSnapshot}.
     *
     * @param actual the histogram snapshot.
     * @return new assertion instance.
     */
    public static HistogramSnapshotAssert assertThat(HistogramSnapshot actual) {
        return HistogramSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link SummarySnapshot}.
     *
     * @param actual the summary snapshot.
     * @return new assertion instance.
     */
    public static SummarySnapshotAssert assertThat(SummarySnapshot actual) {
        return SummarySnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link InfoSnapshot}.
     *
     * @param actual the info snapshot.
     * @return new assertion instance.
     */
    public static InfoSnapshotAssert assertThat(InfoSnapshot actual) {
        return InfoSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link StateSetSnapshot}.
     *
     * @param actual the state set snapshot.
     * @return new assertion instance.
     */
    public static StateSetSnapshotAssert assertThat(StateSetSnapshot actual) {
        return StateSetSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates a new assertion for the given {@link UnknownSnapshot}.
     *
     * @param actual the unknown snapshot.
     * @return new assertion instance.
     */
    public static UnknownSnapshotAssert assertThat(UnknownSnapshot actual) {
        return UnknownSnapshotAssert.assertThat(actual);
    }

    /**
     * Creates {@link Labels} from alternating name/value pairs. DSL syntactic sugar for {@link Labels#of(String...)}.
     *
     * @param keyValuePairs alternating label names and values (e.g. {@code "method", "GET", "status", "200"}).
     * @return the {@link Labels} instance.
     */
    public static Labels labels(String... keyValuePairs) {
        return Labels.of(keyValuePairs);
    }

    /**
     * Returns vararg label values as a list. DSL syntactic sugar for positional label matching
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the label values.
     * @return the list of label values.
     */
    public static List<String> labelValues(String... labelValues) {
        return Arrays.asList(labelValues);
    }
}
