package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import io.prometheus.metrics.model.snapshots.Labels;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Base AssertJ assertion for Prometheus {@link InfoSnapshot}s.
 *
 * @param <SELF> the self type for fluent chaining.
 */
public abstract class AbstractInfoSnapshotAssert<SELF extends AbstractInfoSnapshotAssert<SELF>>
        extends AbstractMetricSnapshotAssert<SELF, InfoSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the info snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractInfoSnapshotAssert(InfoSnapshot actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Verifies that an info data point exists with the given {@link Labels}.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasLabels(Labels labels) {
        isNotNull();
        findDataPoint(actual.getDataPoints(), labels);
        return myself;
    }

    /**
     * Verifies that an info data point exists with the given positional label values
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values (empty to assert a data point with no labels).
     * @return {@code this} assertion object.
     */
    public SELF hasLabelValues(String... labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        return hasLabelValues(Arrays.asList(labelValues));
    }

    /**
     * Verifies that an info data point exists with the given positional label values
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasLabelValues(List<String> labelValues) {
        isNotNull();
        findDataPoint(actual.getDataPoints(), labelValues);
        return myself;
    }
}
