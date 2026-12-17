package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Quantile;
import io.prometheus.metrics.model.snapshots.Quantiles;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import org.assertj.core.api.DoubleAssert;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for {@link SummarySnapshot.SummaryDataPointSnapshot}.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link SummarySnapshot.SummaryDataPointSnapshot} type.
 * @see SummaryDataPointSnapshotAssert
 */
public abstract class AbstractSummaryDataPointSnapshotAssert<
        SELF extends AbstractSummaryDataPointSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends SummarySnapshot.SummaryDataPointSnapshot>
        extends AbstractDistributionDataPointSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the summary data point snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractSummaryDataPointSnapshotAssert(
            @Nullable ACTUAL actual,
            Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Verifies the quantile value.
     *
     * @param quantile the quantile (e.g. {@code 0.5}, {@code 0.9}, {@code 0.99}).
     * @param value    the expected quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(double quantile, double value) {
        return hasQuantile(quantile, AbstractMetricSnapshotAssert.doubleEqualTo(value));
    }

    /**
     * Verifies the quantile value using a custom {@link DoubleAssert}.
     *
     * @param quantile    the quantile (e.g. {@code 0.5}, {@code 0.9}, {@code 0.99}).
     * @param valueAssert assertion for the quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(double quantile, Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        isNotNull();
        Quantiles quantiles = actual.getQuantiles();
        for (Quantile q : quantiles) {
            if (q.getQuantile() == quantile) {
                assertDoubleValue("quantile " + quantile, q.getValue(), valueAssert);
                return myself;
            }
        }
        List<Double> available = new ArrayList<>(quantiles.size());
        for (Quantile q : quantiles) {
            available.add(q.getQuantile());
        }
        failWithMessage("Expected quantile <%s> for %s, but available quantiles were %s",
                quantile, targetDescription(), available);
        return myself;
    }

    /**
     * Verifies the exact ordered quantile keys present on this data point.
     *
     * @param expectedQuantiles the expected quantiles in ascending order (e.g. {@code 0.5, 0.9, 0.99}).
     * @return {@code this} assertion object.
     */
    public SELF hasQuantiles(double... expectedQuantiles) {
        Objects.requireNonNull(expectedQuantiles, "expectedQuantiles must not be null");
        isNotNull();
        Quantiles quantiles = actual.getQuantiles();
        double[] actualQuantiles = new double[quantiles.size()];
        for (int i = 0; i < quantiles.size(); i++) {
            actualQuantiles[i] = quantiles.get(i).getQuantile();
        }
        if (!Arrays.equals(actualQuantiles, expectedQuantiles)) {
            failWithMessage("Expected quantiles for %s to be %s but were %s",
                    targetDescription(), Arrays.toString(expectedQuantiles), Arrays.toString(actualQuantiles));
        }
        return myself;
    }
}
