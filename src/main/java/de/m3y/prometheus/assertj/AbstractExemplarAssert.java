package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.Label;
import io.prometheus.metrics.model.snapshots.Labels;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link Exemplar}s.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link Exemplar} type.
 * @see ExemplarAssert
 */
public abstract class AbstractExemplarAssert<
        SELF extends AbstractExemplarAssert<SELF, ACTUAL>,
        ACTUAL extends Exemplar>
        extends AbstractAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the exemplar to assert.
     * @param selfType the concrete assertion class.
     */
    protected AbstractExemplarAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Verifies the exemplar value.
     *
     * @param expectedValue the expected value.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(double expectedValue) {
        return hasValue(AbstractMetricSnapshotAssert.doubleEqualTo(expectedValue));
    }

    /**
     * Verifies the exemplar value using a custom {@link DoubleAssert}.
     *
     * @param valueAssert assertion for the exemplar value.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        isNotNull();
        try {
            DoubleAssert doubleAssert = new DoubleAssert(actual.getValue());
            doubleAssert.withRepresentation(info.representation());
            valueAssert.accept(doubleAssert);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected value for %s: %s",
                    PrometheusRepresentation.formatExemplar(actual), ae.getMessage());
        }
        return myself;
    }

    /**
     * Verifies that the exemplar has the exact given {@link Labels}.
     *
     * @param expectedLabels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasLabels(Labels expectedLabels) {
        Objects.requireNonNull(expectedLabels, "expectedLabels must not be null");
        isNotNull();
        if (!actual.getLabels().equals(expectedLabels)) {
            failWithMessage("Expected exemplar labels to be <%s> but was <%s>",
                    PrometheusRepresentation.formatLabels(expectedLabels),
                    PrometheusRepresentation.formatLabels(actual.getLabels()));
        }
        return myself;
    }

    /**
     * Verifies that the exemplar contains a label with the given {@code name} and {@code expectedValue}.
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
            failWithMessage("Expected exemplar to have label <%s=%s>, but label <%s> was not present in %s",
                    name, expectedValue, name, PrometheusRepresentation.formatLabels(labels));
        }
        String actualValue = labels.get(name);
        if (!Objects.equals(actualValue, expectedValue)) {
            failWithMessage("Expected exemplar label <%s> to be <%s> but was <%s>",
                    name, expectedValue, actualValue);
        }
        return myself;
    }

    /**
     * Verifies that the exemplar has the exact given label names (order-independent).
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
            failWithMessage("Unexpected label names for %s: %s",
                    PrometheusRepresentation.formatExemplar(actual), ae.getMessage());
        }
        return myself;
    }

    /**
     * Verifies that the exemplar has the given {@link Exemplar#TRACE_ID} label value.
     *
     * @param expectedTraceId the expected trace ID.
     * @return {@code this} assertion object.
     */
    public SELF hasTraceId(String expectedTraceId) {
        return hasLabel(Exemplar.TRACE_ID, expectedTraceId);
    }

    /**
     * Verifies that the exemplar has the given {@link Exemplar#SPAN_ID} label value.
     *
     * @param expectedSpanId the expected span ID.
     * @return {@code this} assertion object.
     */
    public SELF hasSpanId(String expectedSpanId) {
        return hasLabel(Exemplar.SPAN_ID, expectedSpanId);
    }

    /**
     * Verifies that the exemplar has a timestamp set.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasTimestamp() {
        isNotNull();
        if (!actual.hasTimestamp()) {
            failWithMessage("Expected %s to have a timestamp, but none was set",
                    PrometheusRepresentation.formatExemplar(actual));
        }
        return myself;
    }

    /**
     * Verifies that the exemplar has no timestamp set.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoTimestamp() {
        isNotNull();
        if (actual.hasTimestamp()) {
            failWithMessage("Expected %s not to have a timestamp, but was <%s>",
                    PrometheusRepresentation.formatExemplar(actual), actual.getTimestampMillis());
        }
        return myself;
    }

    /**
     * Verifies the exemplar timestamp in milliseconds.
     *
     * @param expectedTimestampMillis the expected timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasTimestamp(long expectedTimestampMillis) {
        return hasTimestamp(la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the exemplar timestamp in milliseconds using a custom {@link LongAssert}.
     *
     * @param timestampAssert assertion for the timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasTimestamp(Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        hasTimestamp();
        try {
            LongAssert longAssert = new LongAssert(actual.getTimestampMillis());
            longAssert.withRepresentation(info.representation());
            timestampAssert.accept(longAssert);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected timestamp for %s: %s",
                    PrometheusRepresentation.formatExemplar(actual), ae.getMessage());
        }
        return myself;
    }
}
