package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.MetricMetadata;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AssertFactory;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Base AssertJ assertion for a collection of Prometheus {@link MetricSnapshots}
 * (such as from {@link io.prometheus.metrics.model.registry.PrometheusRegistry#scrape()} or
 * {@link io.prometheus.metrics.model.registry.MultiCollector#collect()}).
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link MetricSnapshots} type.
 * @see MetricSnapshotsAssert
 */
public abstract class AbstractMetricSnapshotsAssert<
        SELF extends AbstractMetricSnapshotsAssert<SELF, ACTUAL>,
        ACTUAL extends MetricSnapshots>
        extends AbstractAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the metric snapshots.
     * @param selfType the concrete assertion class.
     */
    protected AbstractMetricSnapshotsAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Publicly exposes {@link AbstractAssert#extracting(Function, AssertFactory)} so AssertJ
     * {@link org.assertj.core.api.SoftAssertions} proxies navigated metric assertions.
     */
    @Override
    public <T, ASSERT extends AbstractAssert<?, ?>> ASSERT extracting(
            Function<? super ACTUAL, ? extends T> extractor,
            AssertFactory<T, ASSERT> assertFactory) {
        return super.extracting(extractor, assertFactory);
    }

    /**
     * Verifies the number of metrics in {@link MetricSnapshots}.
     *
     * @param expectedSize the expected number of metrics.
     * @return {@code this} assertion object.
     */
    public SELF hasSize(int expectedSize) {
        isNotNull();
        if (actual.size() != expectedSize) {
            failWithMessage("Expected MetricSnapshots to have size <%s> but had <%s>: %s",
                    expectedSize, actual.size(), availableMetricNames());
        }
        return myself;
    }

    /**
     * Verifies that {@link MetricSnapshots} contains no metrics.
     *
     * @return {@code this} assertion object.
     */
    public SELF isEmpty() {
        return hasSize(0);
    }

    /**
     * Verifies that {@link MetricSnapshots} contains at least one metric.
     *
     * @return {@code this} assertion object.
     */
    public SELF isNotEmpty() {
        isNotNull();
        if (actual.size() == 0) {
            failWithMessage("Expected MetricSnapshots not to be empty, but it contained no metrics");
        }
        return myself;
    }

    /**
     * Verifies that a metric with the given name exists (matching {@link MetricMetadata#getName()}
     * or {@link MetricMetadata#getPrometheusName()}).
     *
     * @param name the expected metric name.
     * @return {@code this} assertion object.
     */
    public SELF containsMetric(String name) {
        Objects.requireNonNull(name, "name must not be null");
        isNotNull();
        findMetricOrFail(name);
        return myself;
    }

    /**
     * Verifies that metrics with all given names exist (order-independent, additional metrics allowed).
     *
     * @param names the expected metric names.
     * @return {@code this} assertion object.
     */
    public SELF containsMetrics(String... names) {
        Objects.requireNonNull(names, "names must not be null");
        isNotNull();
        for (String name : names) {
            Objects.requireNonNull(name, "metric name must not be null");
            findMetricOrFail(name);
        }
        return myself;
    }

    /**
     * Verifies that {@link MetricSnapshots} contains exactly the given metric names (order-independent).
     *
     * @param names the exact expected metric names.
     * @return {@code this} assertion object.
     */
    public SELF containsOnlyMetrics(String... names) {
        Objects.requireNonNull(names, "names must not be null");
        isNotNull();
        for (String name : names) {
            Objects.requireNonNull(name, "metric name must not be null");
            findMetricOrFail(name);
        }
        if (actual.size() != names.length) {
            List<String> extra = new ArrayList<>();
            for (MetricSnapshot snapshot : actual) {
                MetricMetadata md = snapshot.getMetadata();
                boolean matched = false;
                for (String name : names) {
                    if (name.equals(md.getName()) || name.equals(md.getPrometheusName())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    extra.add(md.getName());
                }
            }
            failWithMessage("Expected MetricSnapshots to contain only %s, but also found unexpected metrics %s",
                    List.of(names), extra);
        }
        return myself;
    }

    /**
     * Verifies that no metric with the given name exists.
     *
     * @param name the unexpected metric name.
     * @return {@code this} assertion object.
     */
    public SELF doesNotContainMetric(String name) {
        Objects.requireNonNull(name, "name must not be null");
        isNotNull();
        MetricSnapshot found = findMetricOrNull(name);
        if (found != null) {
            failWithMessage("Expected MetricSnapshots not to contain metric <%s>, but found %s",
                    name, PrometheusRepresentation.formatMetricSnapshot(found));
        }
        return myself;
    }

    /**
     * Navigates to a {@link MetricSnapshotAssert} for the metric with the given name.
     *
     * @param name the metric name (matching {@link MetricMetadata#getName()} or {@link MetricMetadata#getPrometheusName()}).
     * @return a {@link MetricSnapshotAssert} for the matching snapshot.
     */
    public MetricSnapshotAssert metric(String name) {
        Objects.requireNonNull(name, "name must not be null");
        isNotNull();
        MetricSnapshot found = findMetricOrFail(name);
        return extracting(ignored -> found, MetricSnapshotAssert::new);
    }

    /**
     * Runs scoped assertions on the metric with the given name while preserving fluent chaining on this collection.
     *
     * @param name         the metric name.
     * @param metricAssert callback receiving the {@link MetricSnapshotAssert}.
     * @return {@code this} assertion object.
     */
    public SELF metric(String name, Consumer<? super MetricSnapshotAssert> metricAssert) {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(metricAssert, "metricAssert must not be null");
        isNotNull();
        MetricSnapshot found = findMetricOrFail(name);
        MetricSnapshotAssert msa = extracting(ignored -> found, MetricSnapshotAssert::new);
        metricAssert.accept(msa);
        return myself;
    }

    private @Nullable MetricSnapshot findMetricOrNull(String name) {
        for (MetricSnapshot snapshot : actual) {
            MetricMetadata metadata = snapshot.getMetadata();
            if (name.equals(metadata.getName()) || name.equals(metadata.getPrometheusName())) {
                return snapshot;
            }
        }
        return null;
    }

    private MetricSnapshot findMetricOrFail(String name) {
        MetricSnapshot found = findMetricOrNull(name);
        if (found != null) {
            return found;
        }
        throw failure("%s", MetricSnapshotUtils.formatMetricNotFoundMessage(name, availableMetricNames()));
    }

    private List<String> availableMetricNames() {
        List<String> names = new ArrayList<>(actual.size());
        for (MetricSnapshot snapshot : actual) {
            names.add(snapshot.getMetadata().getName());
        }
        return names;
    }
}
