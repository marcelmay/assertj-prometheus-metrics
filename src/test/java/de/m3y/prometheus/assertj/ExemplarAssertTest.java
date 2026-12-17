package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.ClassicHistogramBuckets;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.Exemplars;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricMetadata;
import org.junit.jupiter.api.Test;

import java.util.List;

import static de.m3y.prometheus.assertj.MetricSnapshotAssertTest.expectAssertionError;
import static de.m3y.prometheus.assertj.PrometheusAssertions.assertThat;
import static de.m3y.prometheus.assertj.PrometheusAssertions.labelValues;
import static de.m3y.prometheus.assertj.PrometheusAssertions.labels;

class ExemplarAssertTest {

    @Test
    void testExemplarAssertDirectly() {
        long ts = 1_700_000_000_000L;
        Exemplar exemplar = Exemplar.builder()
                .value(1.25)
                .labels(labels(Exemplar.TRACE_ID, "trace-123", Exemplar.SPAN_ID, "span-456"))
                .timestampMillis(ts)
                .build();

        assertThat(exemplar)
                .hasValue(1.25)
                .hasValue(v -> v.isGreaterThan(1.0))
                .hasLabels(labels(Exemplar.TRACE_ID, "trace-123", Exemplar.SPAN_ID, "span-456"))
                .hasLabel(Exemplar.TRACE_ID, "trace-123")
                .hasLabelNames(Exemplar.TRACE_ID, Exemplar.SPAN_ID)
                .hasTraceId("trace-123")
                .hasSpanId("span-456")
                .hasTimestamp()
                .hasTimestamp(ts)
                .hasTimestamp(t -> t.isEqualTo(ts));

        expectAssertionError(() -> assertThat(exemplar).hasValue(2.0), "2.0");
        expectAssertionError(() -> assertThat(exemplar).hasTraceId("other"), "other");
        expectAssertionError(() -> assertThat(exemplar).hasSpanId("other"), "other");
        expectAssertionError(() -> assertThat(exemplar).hasLabel("missing", "v"), "missing");
        expectAssertionError(() -> assertThat(exemplar).hasLabelNames("only_one"), "only_one");
        expectAssertionError(() -> assertThat(exemplar).hasNoTimestamp(), "not to have a timestamp");

        Exemplar noTs = Exemplar.builder().value(0.5).labels(Labels.EMPTY).build();
        assertThat(noTs).hasNoTimestamp();
        expectAssertionError(() -> assertThat(noTs).hasTimestamp(), "to have a timestamp");
        expectAssertionError(() -> assertThat((Exemplar) null).hasValue(1.0), "not to be null");
    }

    @Test
    void testCounterAndGaugeExemplars() {
        Exemplar exemplar = Exemplar.builder()
                .value(1.0)
                .labels(labels(Exemplar.TRACE_ID, "abc"))
                .timestampMillis(1_700_000_000_000L)
                .build();

        CounterSnapshot counter = new CounterSnapshot(
                new MetricMetadata("requests", "help"),
                List.of(
                        new CounterSnapshot.CounterDataPointSnapshot(10.0, labels("route", "/a"), exemplar, 0L, 0L),
                        new CounterSnapshot.CounterDataPointSnapshot(5.0, labels("route", "/b"), null, 0L, 0L)
                )
        );

        assertThat(counter)
                .hasExemplar(labels("route", "/a"), e -> e.hasValue(1.0).hasTraceId("abc"))
                .hasExemplar(labelValues("/a"), e -> e.hasTraceId("abc"))
                .hasNoExemplar(labels("route", "/b"))
                .hasNoExemplar(labelValues("/b"))
                .dataPoint(labels("route", "/a"))
                .exemplar()
                .hasTraceId("abc");

        expectAssertionError(() -> assertThat(counter).hasNoExemplar(labels("route", "/a")), "not to have an exemplar");
        expectAssertionError(() -> assertThat(counter).hasExemplar(labels("route", "/b"), e -> e.hasValue(1.0)),
                "to have an exemplar");

        GaugeSnapshot unlabeled = new GaugeSnapshot(
                new MetricMetadata("temp", "help"),
                List.of(new GaugeSnapshot.GaugeDataPointSnapshot(3.0, Labels.EMPTY, exemplar))
        );
        assertThat(unlabeled).hasExemplar(e -> e.hasValue(1.0).hasTraceId("abc"));
    }

    @Test
    void testHistogramExemplars() {
        Exemplar e1 = Exemplar.builder()
                .value(0.2)
                .labels(labels(Exemplar.TRACE_ID, "t1"))
                .timestampMillis(1_700_000_001_000L)
                .build();
        Exemplar e2 = Exemplar.builder()
                .value(1.8)
                .labels(labels(Exemplar.TRACE_ID, "t2"))
                .timestampMillis(1_700_000_002_000L)
                .build();

        HistogramSnapshot snapshot = HistogramSnapshot.builder()
                .name("latency")
                .help("Latency")
                .dataPoint(HistogramSnapshot.HistogramDataPointSnapshot.builder()
                        .labels(labels("op", "read"))
                        .classicHistogramBuckets(ClassicHistogramBuckets.of(
                                new double[]{0.5, 2.0, Double.POSITIVE_INFINITY},
                                new long[]{1, 1, 0}
                        ))
                        .sum(2.0)
                        .exemplars(Exemplars.of(e1, e2))
                        .build())
                .dataPoint(HistogramSnapshot.HistogramDataPointSnapshot.builder()
                        .labels(labels("op", "empty"))
                        .classicHistogramBuckets(ClassicHistogramBuckets.of(
                                new double[]{0.5, 2.0, Double.POSITIVE_INFINITY},
                                new long[]{0, 0, 0}
                        ))
                        .sum(0.0)
                        .build())
                .build();

        assertThat(snapshot)
                .hasLatestExemplar(labels("op", "read"), e -> e.hasTraceId("t2").hasValue(1.8))
                .hasLatestExemplar(labelValues("read"), e -> e.hasTraceId("t2"))
                .hasNoExemplars(labels("op", "empty"))
                .hasNoExemplars(labelValues("empty"))
                .forLabels(labels("op", "read"), dp -> dp
                        .hasAnyExemplars()
                        .hasExemplarCount(2)
                        .hasLatestExemplar(e -> e.hasTraceId("t2"))
                        .hasExemplar(0.0, 0.5, e -> e.hasTraceId("t1").hasValue(0.2))
                        .hasExemplar(0.5, 2.0, e -> e.hasTraceId("t2").hasValue(1.8)));

        assertThat(snapshot)
                .dataPoint(labels("op", "read"))
                .latestExemplar()
                .hasTraceId("t2");

        assertThat(snapshot)
                .dataPoint(labels("op", "read"))
                .exemplar(0.0, 0.5)
                .hasTraceId("t1");

        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("op", "read")).hasNoExemplars(), "0 exemplars");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("op", "empty")).hasAnyExemplars(),
                "one or more exemplars");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("op", "empty")).latestExemplar(),
                "latest exemplar");
        expectAssertionError(() -> assertThat(snapshot).dataPoint(labels("op", "read")).exemplar(5.0, 10.0),
                "(5.0, 10.0]");
    }
}
