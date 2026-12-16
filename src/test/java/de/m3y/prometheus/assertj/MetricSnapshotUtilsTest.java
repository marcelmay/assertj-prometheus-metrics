package de.m3y.prometheus.assertj;

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.instrumentation.jvm.JvmRuntimeInfoMetric;
import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

public class MetricSnapshotUtilsTest {
    @Before
    public void setUp() {
        PrometheusRegistry.defaultRegistry.clear();
    }

    @Test
    public void testGetMetricSnapshotFromDefaultRegistry() {
        String name = "test_get_metric_snapshot_default";
        Counter.builder()
                .name(name).help("example counter")
                .register();

        MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot(name);
        assertThat(snapshot).isNotNull();
        assertThat(snapshot.getMetadata().getName()).isEqualTo(name);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot("nonexistent_metric_name"))
                .withMessageContaining(name);
    }

    @Test
    public void testGetMetricSnapshotFromCustomRegistry() {
        PrometheusRegistry registry = new PrometheusRegistry();
        String name = "test_get_metric_snapshot_custom";
        Counter.builder()
                .name(name).help("example counter")
                .register(registry);

        MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot(registry, name);
        assertThat(snapshot).isNotNull();
        assertThat(snapshot.getMetadata().getName()).isEqualTo(name);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot(registry, "nonexistent_metric_name"));
    }

    @Test
    public void testGetMetricSnapshotWithMultiCollectorAndSnapshots() {
        Counter c1 = Counter.builder().name("multi_counter_a").help("counter a").build();
        Counter c2 = Counter.builder().name("multi_counter_b").help("counter b").build();
        MultiCollector collector = () -> new MetricSnapshots(c1.collect(), c2.collect());

        MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot(collector, "multi_counter_a");
        assertThat(snapshot).isNotNull();
        assertThat(snapshot.getMetadata().getName()).isEqualTo("multi_counter_a");

        List<CounterSnapshot> counterSnapshots = List.of(c1.collect(), c2.collect());
        MetricSnapshot fromCollection = MetricSnapshotUtils.getMetricSnapshot(counterSnapshots, "multi_counter_b");
        assertThat(fromCollection.getMetadata().getName()).isEqualTo("multi_counter_b");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot(collector, "nonexistent_metric_name"));
    }

    @Test
    public void testGetMetricSnapshotForJvmRuntimeInfo() {
        PrometheusRegistry registry = new PrometheusRegistry();
        JvmRuntimeInfoMetric.builder().register(registry);

        MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot(registry, "jvm_runtime");
        assertThat(snapshot).isNotNull();
        assertThat(snapshot.getMetadata().getName()).isEqualTo("jvm_runtime");
    }

    @Test
    public void testNullArgumentsFailFast() {
        assertThatNullPointerException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot((String) null));
        assertThatNullPointerException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot((PrometheusRegistry) null, "foo"));
        assertThatNullPointerException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot((MultiCollector) null, "foo"));
        assertThatNullPointerException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot((MetricSnapshots) null, "foo"));
        assertThatNullPointerException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot((List<MetricSnapshot>) null, "foo"));
        assertThatNullPointerException()
                .isThrownBy(() -> MetricSnapshotUtils.getMetricSnapshot(List.of(), null));
    }
}
