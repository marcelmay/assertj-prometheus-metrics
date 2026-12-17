package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.DistributionDataPointSnapshot;
import io.prometheus.metrics.model.snapshots.Exemplar;
import io.prometheus.metrics.model.snapshots.Exemplars;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for distribution {@link DistributionDataPointSnapshot}s (Summary and Histogram)
 * that expose {@code count}, {@code sum}, and {@link Exemplars}.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link DistributionDataPointSnapshot} type.
 */
public abstract class AbstractDistributionDataPointSnapshotAssert<
        SELF extends AbstractDistributionDataPointSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends DistributionDataPointSnapshot>
        extends AbstractDataPointSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the distribution data point snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractDistributionDataPointSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Verifies the sum value.
     *
     * @param expectedSum the expected sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(double expectedSum) {
        return hasSum(AbstractMetricSnapshotAssert.doubleEqualTo(expectedSum));
    }

    /**
     * Verifies the sum value using a custom {@link DoubleAssert}.
     *
     * @param valueAssert assertion for the sum value.
     * @return {@code this} assertion object.
     */
    public SELF hasSum(Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        isNotNull();
        if (!actual.hasSum()) {
            failWithMessage("Expected %s to have a sum, but none was recorded", targetDescription());
        }
        assertDoubleValue("sum", actual.getSum(), valueAssert);
        return myself;
    }

    /**
     * Verifies that no sum was recorded on this data point.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoSum() {
        isNotNull();
        if (actual.hasSum()) {
            failWithMessage("Expected %s not to have a sum, but was <%s>", targetDescription(), actual.getSum());
        }
        return myself;
    }

    /**
     * Verifies the count value.
     *
     * @param expectedCount the expected count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(long expectedCount) {
        return hasCount(la -> la.isEqualTo(expectedCount));
    }

    /**
     * Verifies the count value using a custom {@link LongAssert}.
     *
     * @param valueAssert assertion for the count value.
     * @return {@code this} assertion object.
     */
    public SELF hasCount(Consumer<? super LongAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        isNotNull();
        if (!actual.hasCount()) {
            failWithMessage("Expected %s to have a count, but none was recorded", targetDescription());
        }
        assertLongValue("count", actual.getCount(), valueAssert);
        return myself;
    }

    /**
     * Verifies that no count was recorded on this data point.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoCount() {
        isNotNull();
        if (actual.hasCount()) {
            failWithMessage("Expected %s not to have a count, but was <%s>", targetDescription(), actual.getCount());
        }
        return myself;
    }

    /**
     * Verifies that at least one {@link Exemplar} is present.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasAnyExemplars() {
        isNotNull();
        Exemplars exemplars = actual.getExemplars();
        if (exemplars == null || exemplars.size() == 0) {
            failWithMessage("Expected %s to have one or more exemplars, but none were present", targetDescription());
        }
        return myself;
    }

    /**
     * Verifies that no {@link Exemplar}s are present.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoExemplars() {
        return hasExemplarCount(0);
    }

    /**
     * Verifies the number of {@link Exemplar}s recorded on this data point.
     *
     * @param expectedCount the expected number of exemplars.
     * @return {@code this} assertion object.
     */
    public SELF hasExemplarCount(int expectedCount) {
        isNotNull();
        Exemplars exemplars = actual.getExemplars();
        int actualCount = exemplars != null ? exemplars.size() : 0;
        if (actualCount != expectedCount) {
            failWithMessage("Expected %s to have %s exemplars, but had %s",
                    targetDescription(), expectedCount, actualCount);
        }
        return myself;
    }

    /**
     * Verifies the latest {@link Exemplar} using a callback assertion.
     *
     * @param exemplarAssert assertion for the latest exemplar.
     * @return {@code this} assertion object.
     */
    public SELF hasLatestExemplar(Consumer<? super ExemplarAssert> exemplarAssert) {
        Objects.requireNonNull(exemplarAssert, "exemplarAssert must not be null");
        Exemplar latest = requireLatestExemplar();
        ExemplarAssert ea = extracting(ignored -> latest, ExemplarAssert::new);
        exemplarAssert.accept(ea);
        return myself;
    }

    /**
     * Verifies that a latest {@link Exemplar} exists and navigates to an {@link ExemplarAssert} for it.
     *
     * @return an {@link ExemplarAssert} for the latest exemplar.
     */
    public ExemplarAssert latestExemplar() {
        Exemplar latest = requireLatestExemplar();
        return extracting(ignored -> latest, ExemplarAssert::new);
    }

    /**
     * Verifies the {@link Exemplar} in the interval {@code (lowerBound, upperBound]} using a callback assertion.
     *
     * @param lowerBound     exclusive lower bound.
     * @param upperBound     inclusive upper bound.
     * @param exemplarAssert assertion for the matching exemplar.
     * @return {@code this} assertion object.
     * @see Exemplars#get(double, double)
     */
    public SELF hasExemplar(double lowerBound, double upperBound, Consumer<? super ExemplarAssert> exemplarAssert) {
        Objects.requireNonNull(exemplarAssert, "exemplarAssert must not be null");
        Exemplar exemplar = requireExemplarInRange(lowerBound, upperBound);
        ExemplarAssert ea = extracting(ignored -> exemplar, ExemplarAssert::new);
        exemplarAssert.accept(ea);
        return myself;
    }

    /**
     * Verifies that an {@link Exemplar} exists in {@code (lowerBound, upperBound]} and navigates to an
     * {@link ExemplarAssert} for it.
     *
     * @param lowerBound exclusive lower bound.
     * @param upperBound inclusive upper bound.
     * @return an {@link ExemplarAssert} for the matching exemplar.
     * @see Exemplars#get(double, double)
     */
    public ExemplarAssert exemplar(double lowerBound, double upperBound) {
        Exemplar exemplar = requireExemplarInRange(lowerBound, upperBound);
        return extracting(ignored -> exemplar, ExemplarAssert::new);
    }

    private Exemplar requireLatestExemplar() {
        isNotNull();
        Exemplars exemplars = actual.getExemplars();
        Exemplar latest = exemplars != null ? exemplars.getLatest() : null;
        if (latest == null) {
            throw failure("Expected %s to have a latest exemplar, but none was present", targetDescription());
        }
        return latest;
    }

    private Exemplar requireExemplarInRange(double lowerBound, double upperBound) {
        isNotNull();
        Exemplars exemplars = actual.getExemplars();
        Exemplar exemplar = exemplars != null ? exemplars.get(lowerBound, upperBound) : null;
        if (exemplar == null) {
            throw failure("Expected %s to have an exemplar in (%s, %s], but none was present",
                    targetDescription(), lowerBound, upperBound);
        }
        return exemplar;
    }
}
