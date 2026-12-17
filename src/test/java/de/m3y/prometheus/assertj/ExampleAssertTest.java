package de.m3y.prometheus.assertj;

import io.prometheus.metrics.instrumentation.jvm.JvmRuntimeInfoMetric;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import org.junit.jupiter.api.Test;

import static de.m3y.prometheus.assertj.PrometheusAssertions.assertThat;
import static de.m3y.prometheus.assertj.PrometheusAssertions.labelValues;
import static de.m3y.prometheus.assertj.PrometheusAssertions.labels;

/**
 * Example test for {@link JvmRuntimeInfoMetric}.
 */
class ExampleAssertTest {
    @Test
    void testJvmRuntimeInfoMetric() {
        PrometheusRegistry registry = new PrometheusRegistry();
        JvmRuntimeInfoMetric.builder().register(registry);

        String runtime = System.getProperty("java.runtime.name", "unknown");
        String vendor = System.getProperty("java.vm.vendor", "unknown");
        String version = System.getProperty("java.runtime.version", "unknown");

        // Verify jvm_runtime_info (metadata name is "jvm_runtime") directly via registry
        assertThat(registry)
                .containsMetric("jvm_runtime")
                .metric("jvm_runtime")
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
