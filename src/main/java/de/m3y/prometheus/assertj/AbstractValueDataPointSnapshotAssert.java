package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.DataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import org.assertj.core.api.DoubleAssert;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for single-value {@link DataPointSnapshot}s (Counter, Gauge, Unknown)
 * that expose a {@code double} value and an optional {@link Exemplar}.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link DataPointSnapshot} type.
 */
public abstract class AbstractValueDataPointSnapshotAssert<
        SELF extends AbstractValueDataPointSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends DataPointSnapshot>
        extends AbstractDataPointSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the data point snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractValueDataPointSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Extracts the numeric value from {@code actual}.
     *
     * @return the data point's {@code double} value.
     */
    protected abstract double getValue();

    /**
     * Extracts the optional exemplar from {@code actual}.
     *
     * @return the data point's {@link Exemplar}, or {@code null} if none was recorded.
     */
    protected abstract @Nullable Exemplar getExemplar();

    /**
     * Verifies the data point value.
     *
     * @param expectedValue the expected value.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(double expectedValue) {
        return hasValue(AbstractMetricSnapshotAssert.doubleEqualTo(expectedValue));
    }

    /**
     * Verifies the data point value using a custom {@link DoubleAssert}.
     *
     * @param valueAssert assertion for the value.
     * @return {@code this} assertion object.
     */
    public SELF hasValue(Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        isNotNull();
        assertDoubleValue("value", getValue(), valueAssert);
        return myself;
    }

    /**
     * Verifies that an {@link Exemplar} is present on this data point.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasExemplar() {
        isNotNull();
        if (getExemplar() == null) {
            failWithMessage("Expected %s to have an exemplar, but none was present", targetDescription());
        }
        return myself;
    }

    /**
     * Verifies that no {@link Exemplar} is present on this data point.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplar() {
        isNotNull();
        Exemplar exemplar = getExemplar();
        if (exemplar != null) {
            failWithMessage("Expected %s not to have an exemplar, but found %s",
                    targetDescription(), PrometheusRepresentation.formatExemplar(exemplar));
        }
        return myself;
    }

    /**
     * Verifies the {@link Exemplar} of this data point using a callback assertion.
     *
     * @param exemplarAssert assertion for the exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasExemplar(Consumer<? super ExemplarAssert> exemplarAssert) {
        Objects.requireNonNull(exemplarAssert, "exemplarAssert must not be null");
        hasExemplar();
        ExemplarAssert ea = extracting(ignored -> getExemplar(), ExemplarAssert::new);
        exemplarAssert.accept(ea);
        return myself;
    }

    /**
     * Verifies that an {@link Exemplar} is present and navigates to an {@link ExemplarAssert} for it.
     *
     * @return an {@link ExemplarAssert} for this data point's exemplar.
     */
    public ExemplarAssert exemplar() {
        hasExemplar();
        return extracting(ignored -> getExemplar(), ExemplarAssert::new);
    }
}
