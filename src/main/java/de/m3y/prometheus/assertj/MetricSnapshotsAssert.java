package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for {@link MetricSnapshots} (and scraped {@link PrometheusRegistry} / {@link MultiCollector}).
 * <p>
 * Usage:
 * <pre>{@code
 * PrometheusAssertions.assertThat(registry)
 *     .containsMetric("http_requests_seconds")
 *     .metric("http_requests_seconds")
 *     .hasTypeOfCounter()
 *     .hasValue(labels("status", "200"), 5);
 * }</pre>
 *
 * @see PrometheusAssertions#assertThat(MetricSnapshots)
 * @see PrometheusAssertions#assertThat(PrometheusRegistry)
 */
public class MetricSnapshotsAssert extends AbstractMetricSnapshotsAssert<MetricSnapshotsAssert, MetricSnapshots> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the metric snapshots.
     */
    public MetricSnapshotsAssert(@Nullable MetricSnapshots actual) {
        super(actual, MetricSnapshotsAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link MetricSnapshots}.
     *
     * @param actual the metric snapshots.
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert assertThat(@Nullable MetricSnapshots actual) {
        return new MetricSnapshotsAssert(actual);
    }

    /**
     * Scrapes the given {@link PrometheusRegistry} and creates a new assertion for its snapshots.
     *
     * @param registry the registry to scrape (if {@code null}, asserts on {@code null}).
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert assertThat(@Nullable PrometheusRegistry registry) {
        return new MetricSnapshotsAssert(registry != null ? registry.scrape() : null);
    }

    /**
     * Collects snapshots from the given {@link MultiCollector} and creates a new assertion for them.
     *
     * @param collector the multi-collector (if {@code null}, asserts on {@code null}).
     * @return new assertion instance.
     */
    public static MetricSnapshotsAssert assertThat(@Nullable MultiCollector collector) {
        return new MetricSnapshotsAssert(collector != null ? collector.collect() : null);
    }
}
