package de.m3y.prometheus.assertj;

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
import org.assertj.core.api.InstanceOfAssertFactory;

/**
 * {@link InstanceOfAssertFactory} constants for Prometheus Java Client 1.x types, enabling seamless
 * narrowing from standard {@link org.assertj.core.api.Assertions#assertThat(Object)} via {@code asInstanceOf(...)}.
 * <pre>{@code
 * org.assertj.core.api.Assertions.assertThat(snapshot)
 *     .asInstanceOf(PrometheusAssertFactories.COUNTER_SNAPSHOT)
 *     .hasValue(42);
 * }</pre>
 */
public final class PrometheusAssertFactories {

    private PrometheusAssertFactories() {
        // Prevent instantiation
    }

    /**
     * {@link InstanceOfAssertFactory} for {@link MetricSnapshot}.
     */
    public static final InstanceOfAssertFactory<MetricSnapshot, MetricSnapshotAssert> METRIC_SNAPSHOT =
            new InstanceOfAssertFactory<>(MetricSnapshot.class, MetricSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link CounterSnapshot}.
     */
    public static final InstanceOfAssertFactory<CounterSnapshot, CounterSnapshotAssert> COUNTER_SNAPSHOT =
            new InstanceOfAssertFactory<>(CounterSnapshot.class, CounterSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link GaugeSnapshot}.
     */
    public static final InstanceOfAssertFactory<GaugeSnapshot, GaugeSnapshotAssert> GAUGE_SNAPSHOT =
            new InstanceOfAssertFactory<>(GaugeSnapshot.class, GaugeSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link HistogramSnapshot}.
     */
    public static final InstanceOfAssertFactory<HistogramSnapshot, HistogramSnapshotAssert> HISTOGRAM_SNAPSHOT =
            new InstanceOfAssertFactory<>(HistogramSnapshot.class, HistogramSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link SummarySnapshot}.
     */
    public static final InstanceOfAssertFactory<SummarySnapshot, SummarySnapshotAssert> SUMMARY_SNAPSHOT =
            new InstanceOfAssertFactory<>(SummarySnapshot.class, SummarySnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link InfoSnapshot}.
     */
    public static final InstanceOfAssertFactory<InfoSnapshot, InfoSnapshotAssert> INFO_SNAPSHOT =
            new InstanceOfAssertFactory<>(InfoSnapshot.class, InfoSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link StateSetSnapshot}.
     */
    public static final InstanceOfAssertFactory<StateSetSnapshot, StateSetSnapshotAssert> STATE_SET_SNAPSHOT =
            new InstanceOfAssertFactory<>(StateSetSnapshot.class, StateSetSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link UnknownSnapshot}.
     */
    public static final InstanceOfAssertFactory<UnknownSnapshot, UnknownSnapshotAssert> UNKNOWN_SNAPSHOT =
            new InstanceOfAssertFactory<>(UnknownSnapshot.class, UnknownSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link MetricSnapshots}.
     */
    public static final InstanceOfAssertFactory<MetricSnapshots, MetricSnapshotsAssert> METRIC_SNAPSHOTS =
            new InstanceOfAssertFactory<>(MetricSnapshots.class, MetricSnapshotsAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link Exemplar}.
     */
    public static final InstanceOfAssertFactory<Exemplar, ExemplarAssert> EXEMPLAR =
            new InstanceOfAssertFactory<>(Exemplar.class, ExemplarAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link CounterSnapshot.CounterDataPointSnapshot}.
     */
    public static final InstanceOfAssertFactory<CounterSnapshot.CounterDataPointSnapshot, CounterDataPointSnapshotAssert>
            COUNTER_DATA_POINT = new InstanceOfAssertFactory<>(
                    CounterSnapshot.CounterDataPointSnapshot.class, CounterDataPointSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link GaugeSnapshot.GaugeDataPointSnapshot}.
     */
    public static final InstanceOfAssertFactory<GaugeSnapshot.GaugeDataPointSnapshot, GaugeDataPointSnapshotAssert>
            GAUGE_DATA_POINT = new InstanceOfAssertFactory<>(
                    GaugeSnapshot.GaugeDataPointSnapshot.class, GaugeDataPointSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link HistogramSnapshot.HistogramDataPointSnapshot}.
     */
    public static final InstanceOfAssertFactory<HistogramSnapshot.HistogramDataPointSnapshot, HistogramDataPointSnapshotAssert>
            HISTOGRAM_DATA_POINT = new InstanceOfAssertFactory<>(
                    HistogramSnapshot.HistogramDataPointSnapshot.class, HistogramDataPointSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link SummarySnapshot.SummaryDataPointSnapshot}.
     */
    public static final InstanceOfAssertFactory<SummarySnapshot.SummaryDataPointSnapshot, SummaryDataPointSnapshotAssert>
            SUMMARY_DATA_POINT = new InstanceOfAssertFactory<>(
                    SummarySnapshot.SummaryDataPointSnapshot.class, SummaryDataPointSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link InfoSnapshot.InfoDataPointSnapshot}.
     */
    public static final InstanceOfAssertFactory<InfoSnapshot.InfoDataPointSnapshot, InfoDataPointSnapshotAssert>
            INFO_DATA_POINT = new InstanceOfAssertFactory<>(
                    InfoSnapshot.InfoDataPointSnapshot.class, InfoDataPointSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link StateSetSnapshot.StateSetDataPointSnapshot}.
     */
    public static final InstanceOfAssertFactory<StateSetSnapshot.StateSetDataPointSnapshot, StateSetDataPointSnapshotAssert>
            STATE_SET_DATA_POINT = new InstanceOfAssertFactory<>(
                    StateSetSnapshot.StateSetDataPointSnapshot.class, StateSetDataPointSnapshotAssert::assertThat);

    /**
     * {@link InstanceOfAssertFactory} for {@link UnknownSnapshot.UnknownDataPointSnapshot}.
     */
    public static final InstanceOfAssertFactory<UnknownSnapshot.UnknownDataPointSnapshot, UnknownDataPointSnapshotAssert>
            UNKNOWN_DATA_POINT = new InstanceOfAssertFactory<>(
                    UnknownSnapshot.UnknownDataPointSnapshot.class, UnknownDataPointSnapshotAssert::assertThat);
}
