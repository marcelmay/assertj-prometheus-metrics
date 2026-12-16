package de.m3y.prometheus.assertj;

import io.prometheus.metrics.instrumentation.jvm.JvmRuntimeInfoMetric;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import org.junit.Test;

import static de.m3y.prometheus.assertj.MetricSnapshotAssert.assertThat;
import static de.m3y.prometheus.assertj.MetricSnapshotAssert.labels;
import static de.m3y.prometheus.assertj.MetricSnapshotAssert.labelValues;

/**
 * Example test for {@link JvmRuntimeInfoMetric}.
 */
public class ExampleAssertTest {
    @Test
    public void testJvmRuntimeInfoMetric() {
        PrometheusRegistry registry = new PrometheusRegistry();
        JvmRuntimeInfoMetric.builder().register(registry);

        // Verify jvm_runtime_info (metadata name is "jvm_runtime")
        MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot(registry, "jvm_runtime");
        String runtime = System.getProperty("java.runtime.name", "unknown");
        String vendor = System.getProperty("java.vm.vendor", "unknown");
        String version = System.getProperty("java.runtime.version", "unknown");

        assertThat(snapshot)
                .hasTypeOfInfo()
                .hasLabelNames("vendor", "runtime", "version")
                .hasLabels(labels(
                        "runtime", runtime,
                        "vendor", vendor,
                        "version", version
                ))
                // Positional labelValues match alphabetically sorted label names (runtime, vendor, version)
                .hasLabelValues(labelValues(runtime, vendor, version));
    }
}
