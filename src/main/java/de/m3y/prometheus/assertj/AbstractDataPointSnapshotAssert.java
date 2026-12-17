package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.DataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Label;
import io.prometheus.metrics.model.snapshots.Labels;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AssertFactory;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Base AssertJ assertion for Prometheus {@link DataPointSnapshot}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link DataPointSnapshot} type.
 */
public abstract class AbstractDataPointSnapshotAssert<
        SELF extends AbstractDataPointSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends DataPointSnapshot>
        extends AbstractAssert<SELF, ACTUAL> {

    private @Nullable String metricName;

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the data point snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractDataPointSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Publicly exposes {@link AbstractAssert#extracting(Function, AssertFactory)} so AssertJ
     * {@link org.assertj.core.api.SoftAssertions} proxies navigated assertions such as {@code exemplar()}.
     */
    @Override
    public <T, ASSERT extends AbstractAssert<?, ?>> ASSERT extracting(
            Function<? super ACTUAL, ? extends T> extractor,
            AssertFactory<T, ASSERT> assertFactory) {
        return super.extracting(extractor, assertFactory);
    }

    SELF withMetricName(@Nullable String metricName) {
        this.metricName = metricName;
        return myself;
    }

    /**
     * Verifies that this data point has the exact given {@link Labels}.
     *
     * @param expectedLabels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasLabels(Labels expectedLabels) {
        Objects.requireNonNull(expectedLabels, "expectedLabels must not be null");
        isNotNull();
        if (!actual.getLabels().equals(expectedLabels)) {
            failWithMessage("Expected %s labels to be <%s> but was <%s>",
                    targetPrefix(),
                    PrometheusRepresentation.formatLabels(expectedLabels),
                    PrometheusRepresentation.formatLabels(actual.getLabels()));
        }
        return myself;
    }

    /**
     * Verifies that this data point contains a label with the given {@code name} and {@code expectedValue}.
     *
     * @param name          the label name.
     * @param expectedValue the expected label value.
     * @return {@code this} assertion object.
     */
    public SELF hasLabel(String name, String expectedValue) {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(expectedValue, "expectedValue must not be null");
        isNotNull();
        Labels labels = actual.getLabels();
        if (!labels.contains(name)) {
            failWithMessage("Expected %s to have label <%s=%s>, but label <%s> was not present",
                    targetDescription(), name, expectedValue, name);
        }
        String actualValue = labels.get(name);
        if (!Objects.equals(actualValue, expectedValue)) {
            failWithMessage("Expected %s label <%s> to be <%s> but was <%s>",
                    targetDescription(), name, expectedValue, actualValue);
        }
        return myself;
    }

    /**
     * Verifies the label names of this data point (order-independent).
     *
     * @param labelNames the expected label names.
     * @return {@code this} assertion object.
     */
    public SELF hasLabelNames(String... labelNames) {
        Objects.requireNonNull(labelNames, "labelNames must not be null");
        isNotNull();
        List<String> actualNames = actual.getLabels().stream().map(Label::getName).toList();
        try {
            org.assertj.core.api.Assertions.assertThat(actualNames)
                    .withRepresentation(info.representation())
                    .containsExactlyInAnyOrder(labelNames);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected label names for %s: %s", targetDescription(), ae.getMessage());
        }
        return myself;
    }

    /**
     * Verifies the positional label values of this data point (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasLabelValues(String... labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        return hasLabelValues(List.of(labelValues));
    }

    /**
     * Verifies the positional label values of this data point (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasLabelValues(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        List<String> actualValues = actual.getLabels().stream().map(Label::getValue).toList();
        if (!actualValues.equals(labelValues)) {
            failWithMessage("Expected %s label values to be <%s> but was <%s>",
                    targetDescription(), labelValues, actualValues);
        }
        return myself;
    }

    /**
     * Verifies that this data point has a created timestamp.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp() {
        isNotNull();
        if (!actual.hasCreatedTimestamp()) {
            failWithMessage("Expected %s to have a created timestamp, but none was set", targetDescription());
        }
        return myself;
    }

    /**
     * Verifies that this data point has no created timestamp.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoCreatedTimestamp() {
        isNotNull();
        if (actual.hasCreatedTimestamp()) {
            failWithMessage("Expected %s not to have a created timestamp, but was <%s>",
                    targetDescription(), actual.getCreatedTimestampMillis());
        }
        return myself;
    }

    /**
     * Verifies the created timestamp (in milliseconds) of this data point.
     *
     * @param expectedTimestampMillis the expected created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(long expectedTimestampMillis) {
        return hasCreatedTimestamp(la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the created timestamp (in milliseconds) of this data point using a custom {@link LongAssert}.
     *
     * @param timestampAssert assertion for the created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        hasCreatedTimestamp();
        assertLongValue("created timestamp", actual.getCreatedTimestampMillis(), timestampAssert);
        return myself;
    }

    /**
     * Verifies that this data point has a scrape timestamp.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp() {
        isNotNull();
        if (!actual.hasScrapeTimestamp()) {
            failWithMessage("Expected %s to have a scrape timestamp, but none was set", targetDescription());
        }
        return myself;
    }

    /**
     * Verifies that this data point has no scrape timestamp.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoScrapeTimestamp() {
        isNotNull();
        if (actual.hasScrapeTimestamp()) {
            failWithMessage("Expected %s not to have a scrape timestamp, but was <%s>",
                    targetDescription(), actual.getScrapeTimestampMillis());
        }
        return myself;
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of this data point.
     *
     * @param expectedTimestampMillis the expected scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(long expectedTimestampMillis) {
        return hasScrapeTimestamp(la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of this data point using a custom {@link LongAssert}.
     *
     * @param timestampAssert assertion for the scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        hasScrapeTimestamp();
        assertLongValue("scrape timestamp", actual.getScrapeTimestampMillis(), timestampAssert);
        return myself;
    }

    /**
     * Applies a {@link DoubleAssert} consumer to {@code actualValue}, wrapping any {@link AssertionError}
     * with data point context.
     *
     * @param description the field description (e.g. "value", "sum").
     * @param actualValue the actual value.
     * @param valueAssert the assertion consumer.
     */
    protected void assertDoubleValue(String description,
                                     double actualValue,
                                     Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        try {
            DoubleAssert doubleAssert = new DoubleAssert(actualValue);
            doubleAssert.withRepresentation(info.representation());
            valueAssert.accept(doubleAssert);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected %s for %s: %s", description, targetDescription(), ae.getMessage());
        }
    }

    /**
     * Applies a {@link LongAssert} consumer to {@code actualValue}, wrapping any {@link AssertionError}
     * with data point context.
     *
     * @param description the field description (e.g. "count", "bucket le=10.0 count").
     * @param actualValue the actual value.
     * @param valueAssert the assertion consumer.
     */
    protected void assertLongValue(String description,
                                   long actualValue,
                                   Consumer<? super LongAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        try {
            LongAssert longAssert = new LongAssert(actualValue);
            longAssert.withRepresentation(info.representation());
            valueAssert.accept(longAssert);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected %s for %s: %s", description, targetDescription(), ae.getMessage());
        }
    }

    /**
     * Returns a human-readable identifier for this data point including metric name (if available) and labels.
     *
     * @return formatted target description.
     */
    protected String targetDescription() {
        return targetPrefix() + PrometheusRepresentation.formatLabels(actual.getLabels());
    }

    /**
     * Returns the metric name if known, or {@code "data point"} when asserting on a standalone data point.
     *
     * @return target prefix.
     */
    protected String targetPrefix() {
        return (metricName != null && !metricName.isEmpty()) ? metricName : "data point";
    }
}
