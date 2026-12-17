package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.MetricMetadata;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Helpers for fetching a {@link MetricSnapshot} from a {@link PrometheusRegistry},
 * {@link MultiCollector}, or {@link MetricSnapshots}.
 */
public final class MetricSnapshotUtils {
    private MetricSnapshotUtils() {
        // Prevent instantiation
    }

    /**
     * Gets a {@link MetricSnapshot} by its name from {@link PrometheusRegistry#defaultRegistry}.
     *
     * @param name the metric name (matching {@link MetricMetadata#getName()} or {@link MetricMetadata#getPrometheusName()}).
     * @return the snapshot found, or throws {@link IllegalArgumentException} if not found.
     * @see PrometheusRegistry#defaultRegistry
     */
    public static MetricSnapshot getMetricSnapshot(String name) {
        return getMetricSnapshot(PrometheusRegistry.defaultRegistry, name);
    }

    /**
     * Gets a {@link MetricSnapshot} by its name from the given {@link PrometheusRegistry}.
     *
     * @param registry the registry to scrape.
     * @param name     the metric name (matching {@link MetricMetadata#getName()} or {@link MetricMetadata#getPrometheusName()}).
     * @return the snapshot found, or throws {@link IllegalArgumentException} if not found.
     */
    public static MetricSnapshot getMetricSnapshot(PrometheusRegistry registry, String name) {
        Objects.requireNonNull(registry, "registry must not be null");
        return getMetricSnapshot(registry.scrape(), name);
    }

    /**
     * Gets a {@link MetricSnapshot} by its name from the given {@link MultiCollector}.
     *
     * @param collector the multi-collector to collect snapshots from.
     * @param name      the metric name (matching {@link MetricMetadata#getName()} or {@link MetricMetadata#getPrometheusName()}).
     * @return the snapshot found, or throws {@link IllegalArgumentException} if not found.
     */
    public static MetricSnapshot getMetricSnapshot(MultiCollector collector, String name) {
        Objects.requireNonNull(collector, "collector must not be null");
        return getMetricSnapshot(collector.collect(), name);
    }

    /**
     * Gets a {@link MetricSnapshot} by its name from the given {@link MetricSnapshots}.
     *
     * @param metricSnapshots the snapshots to search.
     * @param name            the metric name (matching {@link MetricMetadata#getName()} or {@link MetricMetadata#getPrometheusName()}).
     * @return the snapshot found, or throws {@link IllegalArgumentException} if not found.
     */
    public static MetricSnapshot getMetricSnapshot(MetricSnapshots metricSnapshots, String name) {
        Objects.requireNonNull(metricSnapshots, "metricSnapshots must not be null");
        return getMetricSnapshot((Iterable<? extends MetricSnapshot>) metricSnapshots, name);
    }

    /**
     * Gets a {@link MetricSnapshot} by its name from the given iterable of {@link MetricSnapshot}s.
     *
     * @param metricSnapshots an iterable of snapshots.
     * @param name            the metric name (matching {@link MetricMetadata#getName()} or {@link MetricMetadata#getPrometheusName()}).
     * @return the snapshot found, or throws {@link IllegalArgumentException} if not found.
     */
    public static MetricSnapshot getMetricSnapshot(Iterable<? extends MetricSnapshot> metricSnapshots, String name) {
        Objects.requireNonNull(metricSnapshots, "metricSnapshots must not be null");
        Objects.requireNonNull(name, "name must not be null");
        List<String> availableNames = new ArrayList<>();
        for (MetricSnapshot snapshot : metricSnapshots) {
            if (snapshot == null) {
                continue;
            }
            MetricMetadata metadata = snapshot.getMetadata();
            if (name.equals(metadata.getName()) || name.equals(metadata.getPrometheusName())) {
                return snapshot;
            }
            availableNames.add(metadata.getName());
        }
        throw new IllegalArgumentException(formatMetricNotFoundMessage(name, availableNames));
    }

    static String formatMetricNotFoundMessage(String name, List<String> availableNames) {
        if (availableNames.isEmpty()) {
            return "No MetricSnapshot found by name <" + name + "> (no metrics available)";
        }
        String[] similar = StringUtils.similar(name, availableNames.toArray(String[]::new), 5);
        return "No MetricSnapshot found by name <" + name + ">, closest names are " + Arrays.toString(similar);
    }
}
