package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link InfoSnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link InfoSnapshot} type.
 */
public abstract class AbstractInfoSnapshotAssert<
        SELF extends AbstractInfoSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends InfoSnapshot>
        extends AbstractMetricSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the info snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractInfoSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Navigates to the unlabeled info data point assertion.
     *
     * @return the {@link InfoDataPointSnapshotAssert}.
     */
    public InfoDataPointSnapshotAssert dataPoint() {
        return dataPoint(Labels.EMPTY);
    }

    /**
     * Navigates to the info data point assertion matching {@code labels}.
     *
     * @param labels the expected labels.
     * @return the {@link InfoDataPointSnapshotAssert}.
     */
    public InfoDataPointSnapshotAssert dataPoint(Labels labels) {
        Objects.requireNonNull(labels, "labels must not be null");
        isNotNull();
        InfoSnapshot.InfoDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        return extracting(ignored -> dp, InfoDataPointSnapshotAssert::new).withMetricName(metricName());
    }

    /**
     * Navigates to the info data point assertion matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @return the {@link InfoDataPointSnapshotAssert}.
     */
    public InfoDataPointSnapshotAssert dataPoint(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        InfoSnapshot.InfoDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        return extracting(ignored -> dp, InfoDataPointSnapshotAssert::new).withMetricName(metricName());
    }

    /**
     * Runs scoped assertions on the unlabeled info data point.
     *
     * @param dataPointAssert callback receiving the {@link InfoDataPointSnapshotAssert}.
     * @return {@code this} assertion object.
     */
    public SELF forUnlabeled(Consumer<? super InfoDataPointSnapshotAssert> dataPointAssert) {
        return forLabels(Labels.EMPTY, dataPointAssert);
    }

    /**
     * Runs scoped assertions on the info data point matching {@code labels}.
     *
     * @param labels          the expected labels.
     * @param dataPointAssert callback receiving the {@link InfoDataPointSnapshotAssert}.
     * @return {@code this} assertion object.
     */
    public SELF forLabels(Labels labels, Consumer<? super InfoDataPointSnapshotAssert> dataPointAssert) {
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(dataPointAssert, "dataPointAssert must not be null");
        isNotNull();
        InfoSnapshot.InfoDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        InfoDataPointSnapshotAssert dpa = extracting(ignored -> dp, InfoDataPointSnapshotAssert::new)
                .withMetricName(metricName());
        dataPointAssert.accept(dpa);
        return myself;
    }

    /**
     * Runs scoped assertions on the info data point matching positional {@code labelValues}.
     *
     * @param labelValues     the expected label values.
     * @param dataPointAssert callback receiving the {@link InfoDataPointSnapshotAssert}.
     * @return {@code this} assertion object.
     */
    public SELF forLabelValues(List<String> labelValues, Consumer<? super InfoDataPointSnapshotAssert> dataPointAssert) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(dataPointAssert, "dataPointAssert must not be null");
        isNotNull();
        InfoSnapshot.InfoDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        InfoDataPointSnapshotAssert dpa = extracting(ignored -> dp, InfoDataPointSnapshotAssert::new)
                .withMetricName(metricName());
        dataPointAssert.accept(dpa);
        return myself;
    }
}
