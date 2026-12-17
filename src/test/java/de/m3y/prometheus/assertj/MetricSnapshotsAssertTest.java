package de.m3y.prometheus.assertj;

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import org.junit.jupiter.api.Test;

import static de.m3y.prometheus.assertj.MetricSnapshotAssertTest.expectAssertionError;
import static de.m3y.prometheus.assertj.PrometheusAssertions.assertThat;
import static de.m3y.prometheus.assertj.PrometheusAssertions.labels;

class MetricSnapshotsAssertTest {

    @Test
    void testRegistryAndMetricSnapshotsAssertions() {
        PrometheusRegistry registry = new PrometheusRegistry();
        assertThat(registry).isEmpty().hasSize(0);
        expectAssertionError(() -> assertThat(registry).isNotEmpty(), "not to be empty");

        Counter requests = Counter.builder().name("http_requests").help("Requests").labelNames("status").register(registry);
        Gauge active = Gauge.builder().name("active_connections").help("Active").register(registry);
        requests.labelValues("200").inc(12);
        active.set(3);

        assertThat(registry)
                .isNotEmpty()
                .hasSize(2)
                .containsMetric("http_requests")
                .containsMetrics("http_requests", "active_connections")
                .containsOnlyMetrics("active_connections", "http_requests")
                .doesNotContainMetric("debug_metric")
                .metric("http_requests", m -> m
                        .hasTypeOfCounter()
                        .hasValue(labels("status", "200"), 12))
                .metric("active_connections", m -> m
                        .hasTypeOfGauge()
                        .hasValue(3));

        // Navigational style
        assertThat(registry)
                .metric("http_requests")
                .hasTypeOfCounter()
                .hasValue(labels("status", "200"), 12);

        // MultiCollector and MetricSnapshots directly
        MultiCollector mc = registry::scrape;
        assertThat(mc).hasSize(2).containsMetric("active_connections");
        assertThat(registry.scrape()).hasSize(2);

        // Failure paths with helpful messages
        expectAssertionError(() -> assertThat(registry).hasSize(5), "have size <5> but had <2>");
        expectAssertionError(() -> assertThat(registry).containsMetric("http_request"), "closest names are [http_requests");
        expectAssertionError(() -> assertThat(registry).containsOnlyMetrics("http_requests"), "active_connections");
        expectAssertionError(() -> assertThat(registry).doesNotContainMetric("http_requests"), "http_requests");
        expectAssertionError(() -> assertThat((PrometheusRegistry) null).isNotEmpty(), "not to be null");
        expectAssertionError(() -> assertThat((MetricSnapshots) null).hasSize(1), "not to be null");
    }

    @Test
    void testBddEntryPoint() {
        PrometheusRegistry registry = new PrometheusRegistry();
        Counter counter = Counter.builder().name("orders").help("Orders").register(registry);
        counter.inc(7);

        BDDPrometheusAssertions.then(registry)
                .containsMetric("orders")
                .metric("orders")
                .hasTypeOfCounter()
                .hasValue(7);

        BDDPrometheusAssertions.then(counter.collect()).hasValue(7);
        BDDPrometheusAssertions.then((io.prometheus.metrics.model.registry.Collector) counter)
                .hasTypeOfCounter()
                .hasValue(7);
    }

    @Test
    void testAssertFactoriesWithStandardAssertJ() {
        Counter counter = Counter.builder().name("factory_counter").help("help").build();
        counter.inc(4);
        MetricSnapshot snapshot = counter.collect();

        org.assertj.core.api.Assertions.assertThat(snapshot)
                .asInstanceOf(PrometheusAssertFactories.COUNTER_SNAPSHOT)
                .hasValue(4);

        org.assertj.core.api.Assertions.assertThat(snapshot)
                .asInstanceOf(PrometheusAssertFactories.METRIC_SNAPSHOT)
                .hasName("factory_counter");

        Exemplar exemplar = Exemplar.builder().value(2.0).labels(labels(Exemplar.TRACE_ID, "t1")).build();
        org.assertj.core.api.Assertions.assertThat(exemplar)
                .asInstanceOf(PrometheusAssertFactories.EXEMPLAR)
                .hasTraceId("t1");
    }

    @Test
    void testPrometheusRepresentation() {
        Counter counter = Counter.builder().name("repr_counter").help("help").labelNames("k").build();
        counter.labelValues("v").inc(3);
        var snapshot = counter.collect();
        var dp = snapshot.getDataPoints().getFirst();
        var snapshots = MetricSnapshots.of(snapshot);
        var exemplar = Exemplar.builder().value(1.5).labels(labels("trace_id", "t1")).timestampMillis(1000L).build();

        org.assertj.core.api.Assertions.assertThat(PrometheusRepresentation.INSTANCE.toStringOf(labels("a", "1")))
                .isEqualTo("{a=1}");
        org.assertj.core.api.Assertions.assertThat(PrometheusRepresentation.INSTANCE.toStringOf(snapshot))
                .contains("repr_counter [COUNTER] (1 data points)");
        org.assertj.core.api.Assertions.assertThat(PrometheusRepresentation.INSTANCE.toStringOf(dp))
                .isEqualTo("{k=v} 3.0");
        org.assertj.core.api.Assertions.assertThat(PrometheusRepresentation.INSTANCE.toStringOf(snapshots))
                .isEqualTo("MetricSnapshots[repr_counter]");
        org.assertj.core.api.Assertions.assertThat(PrometheusRepresentation.INSTANCE.toStringOf(exemplar))
                .contains("value=1.5", "trace_id=t1", "timestampMillis=1000");
    }
}
