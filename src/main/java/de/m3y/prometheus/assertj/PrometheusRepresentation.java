package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.DataPointSnapshot;
import io.prometheus.metrics.model.snapshots.DistributionDataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.assertj.core.presentation.StandardRepresentation;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.StringJoiner;

/**
 * AssertJ {@link org.assertj.core.presentation.Representation} that formats Prometheus
 * {@link MetricSnapshot}, {@link DataPointSnapshot}, {@link Labels}, {@link Exemplar},
 * and {@link MetricSnapshots} instances in a readable form.
 * <p>
 * Can be registered globally via {@link org.assertj.core.api.Assertions#useRepresentation}
 * or per-assertion via {@code withRepresentation(PrometheusRepresentation.INSTANCE)}.
 */
public class PrometheusRepresentation extends StandardRepresentation {

    /**
     * Singleton instance of {@link PrometheusRepresentation}.
     */
    public static final PrometheusRepresentation INSTANCE = new PrometheusRepresentation();

    /**
     * Creates a new {@link PrometheusRepresentation}.
     */
    public PrometheusRepresentation() {
        super();
    }

    @Override
    public @Nullable String toStringOf(@Nullable Object object) {
        if (object == null) {
            return null;
        }
        return switch (object) {
            case Labels labels -> formatLabels(labels);
            case Exemplar exemplar -> formatExemplar(exemplar);
            case DataPointSnapshot dp -> formatDataPoint(null, dp);
            case MetricSnapshot snapshot -> formatMetricSnapshot(snapshot);
            case MetricSnapshots snapshots -> formatMetricSnapshots(snapshots);
            default -> super.toStringOf(object);
        };
    }

    static String formatMetricSnapshot(MetricSnapshot snapshot) {
        String type = AbstractMetricSnapshotAssert.resolveMetricType(snapshot).name();
        int size = snapshot.getDataPoints() != null ? snapshot.getDataPoints().size() : 0;
        return snapshot.getMetadata().getName() + " [" + type + "] (" + size + " data points)";
    }

    static String formatMetricSnapshots(MetricSnapshots snapshots) {
        StringJoiner joiner = new StringJoiner(", ", "MetricSnapshots[", "]");
        for (MetricSnapshot snapshot : snapshots) {
            joiner.add(snapshot.getMetadata().getName());
        }
        return joiner.toString();
    }

    static String formatLabels(Labels labels) {
        StringJoiner joiner = new StringJoiner(", ", "{", "}");
        for (int i = 0; i < labels.size(); i++) {
            joiner.add(labels.getName(i) + "=" + labels.getValue(i));
        }
        return joiner.toString();
    }

    static String formatExemplar(Exemplar exemplar) {
        StringBuilder sb = new StringBuilder("Exemplar{value=").append(exemplar.getValue())
                .append(", labels=").append(formatLabels(exemplar.getLabels()));
        if (exemplar.hasTimestamp()) {
            sb.append(", timestampMillis=").append(exemplar.getTimestampMillis());
        }
        return sb.append('}').toString();
    }

    static String formatDataPoint(@Nullable String metricName, DataPointSnapshot dp) {
        StringBuilder entry = new StringBuilder();
        if (metricName != null && !metricName.isEmpty()) {
            entry.append(metricName);
        }
        entry.append(formatLabels(dp.getLabels()));
        switch (dp) {
            case CounterSnapshot.CounterDataPointSnapshot c -> entry.append(' ').append(c.getValue());
            case GaugeSnapshot.GaugeDataPointSnapshot g -> entry.append(' ').append(g.getValue());
            case UnknownSnapshot.UnknownDataPointSnapshot u -> entry.append(' ').append(u.getValue());
            case InfoSnapshot.InfoDataPointSnapshot ignored -> entry.append(" 1");
            case DistributionDataPointSnapshot d -> {
                StringJoiner parts = new StringJoiner(", ", " ", "");
                parts.setEmptyValue("");
                if (d.hasCount()) {
                    parts.add("count=" + d.getCount());
                }
                if (d.hasSum()) {
                    parts.add("sum=" + d.getSum());
                }
                entry.append(parts);
            }
            case StateSetSnapshot.StateSetDataPointSnapshot ss -> {
                StringJoiner states = new StringJoiner(", ", " [", "]");
                for (int i = 0; i < ss.size(); i++) {
                    states.add(ss.getName(i) + "=" + ss.isTrue(i));
                }
                entry.append(states);
            }
            default -> {
                // Nothing extra
            }
        }
        return entry.toString();
    }

    static String toPrettyString(@Nullable String metricName, List<? extends DataPointSnapshot> dataPoints) {
        StringJoiner joiner = new StringJoiner(",\n", "[", "]");
        for (DataPointSnapshot dp : dataPoints) {
            joiner.add(formatDataPoint(metricName, dp));
        }
        return joiner.toString();
    }
}
