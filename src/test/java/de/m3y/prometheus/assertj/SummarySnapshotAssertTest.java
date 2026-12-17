package de.m3y.prometheus.assertj;

import io.prometheus.metrics.core.metrics.Summary;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static de.m3y.prometheus.assertj.MetricSnapshotAssert.assertThat;
import static de.m3y.prometheus.assertj.MetricSnapshotAssert.labelValues;
import static de.m3y.prometheus.assertj.MetricSnapshotAssert.labels;
import static de.m3y.prometheus.assertj.MetricSnapshotAssertTest.expectAssertionError;
import static de.m3y.prometheus.assertj.MetricSnapshotUtils.getMetricSnapshot;

class SummarySnapshotAssertTest {
    @BeforeEach
    void setUp() {
        PrometheusRegistry.defaultRegistry.clear();
    }

    @Test
    void testSummaryHasQuantile() {
        Summary summary = Summary.builder()
                .name("test_summary_quantiles").help("help")
                .quantile(0.5, 0.05)
                .quantile(0.9, 0.01)
                .quantile(0.99, 0.001)
                .register();
        MetricSnapshot snapshot = getMetricSnapshot("test_summary_quantiles");
        assertThat(snapshot)
                .hasTypeOfSummary()
                .hasQuantiles(0.5, 0.9, 0.99)
                .hasQuantile(0.5, Double.NaN)
                .hasQuantile(0.9, Double.NaN)
                .hasQuantile(0.99, Double.NaN)
                .hasCount(0)
                .hasCount(la -> la.isEqualTo(0))
                .hasSum(0)
                .hasSum(da -> da.isEqualTo(0));

        // Should fail:
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary().hasQuantile(0.1, 5), "available quantiles");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary().hasQuantile(0.5, da -> da.isEqualTo(5)), "quantile 0.5");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary().hasQuantiles(0.5, 0.9), "quantiles");

        summary.observe(10);
        summary.observe(10);
        summary.observe(10);
        summary.observe(20);
        summary.observe(20);

        MetricSnapshot snapshot2 = getMetricSnapshot("test_summary_quantiles");
        assertThat(snapshot2)
                .hasTypeOfSummary()
                .hasQuantiles(0.5, 0.9, 0.99)
                .hasQuantile(0.5, 10)
                .hasQuantile(0.9, 20)
                .hasQuantile(0.99, 20)
                .hasCount(5)
                .hasCount(la -> la.isEqualTo(5))
                .hasSum(70)
                .hasSum(da -> da.isEqualTo(70));
    }

    @Test
    void testSummaryHasQuantileWithLabel() {
        Summary summary = Summary.builder()
                .name("test_summary_quantiles_with_label").help("help")
                .quantile(0.5, 0.05)
                .quantile(0.9, 0.01)
                .quantile(0.99, 0.001)
                .labelNames("label")
                .register();

        summary.labelValues("A").observe(10);
        summary.labelValues("A").observe(10);
        summary.labelValues("A").observe(10);
        summary.labelValues("A").observe(20);
        summary.labelValues("A").observe(20);

        MetricSnapshot snapshot = getMetricSnapshot("test_summary_quantiles_with_label");

        assertThat(snapshot)
                .hasTypeOfSummary()
                // Using Labels
                .hasQuantiles(labels("label", "A"), 0.5, 0.9, 0.99)
                .hasQuantile(labels("label", "A"), 0.5, 10)
                .hasQuantile(labels("label", "A"), 0.9, 20)
                .hasQuantile(labels("label", "A"), 0.99, 20)
                .hasCount(labels("label", "A"), 5)
                .hasCount(labels("label", "A"), la -> la.isEqualTo(5))
                .hasSum(labels("label", "A"), 70)
                .hasSum(labels("label", "A"), da -> da.isEqualTo(70))
                // Using positional labelValues
                .hasQuantile(labelValues("A"), 0.5, 10)
                .hasQuantile(labelValues("A"), 0.9, 20)
                .hasQuantile(labelValues("A"), 0.99, 20)
                .hasCount(labelValues("A"), 5)
                .hasCount(labelValues("A"), la -> la.isEqualTo(5))
                .hasSum(labelValues("A"), 70)
                .hasSum(labelValues("A"), da -> da.isEqualTo(70))
                // Using scoped forLabels
                .forLabels(labels("label", "A"), dp -> dp
                        .hasQuantiles(0.5, 0.9, 0.99)
                        .hasQuantile(0.5, 10)
                        .hasCount(5)
                        .hasSum(70));

        // Should fail:
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary()
                .hasQuantile(labels("label", "Nonexistent"), 0.1, 5), "Nonexistent");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary()
                .hasQuantile(labelValues("Nonexistent"), 0.1, 5), "Nonexistent");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary()
                .hasQuantile(labelValues("A"), 0.1, 5), "available quantiles");
        expectAssertionError(() -> assertThat(snapshot).hasTypeOfSummary()
                .hasQuantile(labelValues("A"), 0.5, da -> da.isEqualTo(5)), "quantile 0.5");
    }
}
