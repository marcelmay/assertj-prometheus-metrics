package de.m3y.prometheus.assertj;

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.MetricMetadata;
import org.assertj.core.error.AssertJMultipleFailuresError;
import org.junit.jupiter.api.Test;

import java.util.List;

import static de.m3y.prometheus.assertj.PrometheusAssertions.labels;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PrometheusSoftAssertionsTest {

    @Test
    void testSoftAssertionsPassWhenAllSucceed() {
        PrometheusRegistry registry = new PrometheusRegistry();
        Counter counter = Counter.builder().name("soft_counter").help("help").register(registry);
        counter.inc(10);
        Gauge gauge = Gauge.builder().name("soft_gauge").help("help").register(registry);
        gauge.set(5);

        PrometheusSoftAssertions.assertSoftly(softly -> {
            softly.assertThat(registry)
                    .hasSize(2)
                    .metric("soft_counter")
                    .hasTypeOfCounter()
                    .hasValue(10);
            softly.assertThat(gauge.collect())
                    .hasValue(5);
        });
    }

    @Test
    void testSoftAssertionsCollectAllFailuresAcrossNarrowingAndDataPoints() {
        PrometheusRegistry registry = new PrometheusRegistry();
        Histogram histogram = Histogram.builder()
                .name("soft_hist")
                .help("help")
                .classicOnly()
                .classicUpperBounds(10, 20)
                .labelNames("env")
                .register(registry);
        histogram.labelValues("prod").observe(15);

        CounterSnapshot counterWithExemplar = new CounterSnapshot(
                new MetricMetadata("soft_ex", "help"),
                List.of(new CounterSnapshot.CounterDataPointSnapshot(
                        3.0,
                        labels("k", "v"),
                        Exemplar.builder().value(1.0).labels(labels(Exemplar.TRACE_ID, "t1")).build(),
                        0L,
                        0L))
        );

        assertThatThrownBy(() -> PrometheusSoftAssertions.assertSoftly(softly -> {
            softly.assertThat(registry)
                    .hasSize(99) // failure 1
                    .metric("soft_hist")
                    .hasTypeOfHistogram()
                    .dataPoint(labels("env", "prod"))
                    .hasCount(99) // failure 2
                    .hasSum(999); // failure 3

            softly.assertThat(counterWithExemplar)
                    .hasValue(labels("k", "v"), 99) // failure 4
                    .dataPoint(labels("k", "v"))
                    .exemplar()
                    .hasTraceId("wrong_trace"); // failure 5
        }))
                .isInstanceOf(AssertJMultipleFailuresError.class)
                .hasMessageContaining("have size <99>")
                .hasMessageContaining("count")
                .hasMessageContaining("sum")
                .hasMessageContaining("99.0")
                .hasMessageContaining("wrong_trace");
    }

    @Test
    void testSoftAssertionsWrongTypeNarrowingDoesNotThrowClassCastException() {
        Gauge gauge = Gauge.builder().name("wrong_type_gauge").help("help").build();
        gauge.set(42);

        assertThatThrownBy(() -> {
            try (PrometheusSoftAssertions softly = new PrometheusSoftAssertions()) {
                softly.assertThat((io.prometheus.metrics.model.snapshots.MetricSnapshot) gauge.collect())
                        .hasTypeOfCounter();
                softly.assertThat(gauge.collect())
                        .hasValue(99);
            }
        })
                .isInstanceOf(AssertJMultipleFailuresError.class)
                .hasMessageContaining("COUNTER")
                .hasMessageContaining("GAUGE")
                .hasMessageContaining("99.0");
    }
}
