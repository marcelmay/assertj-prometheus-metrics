package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.Quantile;
import io.prometheus.metrics.model.snapshots.Quantiles;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import org.assertj.core.api.DoubleAssert;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link SummarySnapshot}s.
 *
 * @param <SELF> the self type for fluent chaining.
 */
public abstract class AbstractSummarySnapshotAssert<SELF extends AbstractSummarySnapshotAssert<SELF>>
        extends AbstractDistributionSnapshotAssert<SELF, SummarySnapshot, SummarySnapshot.SummaryDataPointSnapshot> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the summary snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractSummarySnapshotAssert(SummarySnapshot actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    protected List<SummarySnapshot.SummaryDataPointSnapshot> getDistributionDataPoints() {
        return actual.getDataPoints();
    }

    /**
     * Verifies the unlabeled quantile value.
     *
     * @param quantile the quantile (e.g. {@code 0.5}, {@code 0.9}, {@code 0.99}).
     * @param value    the expected quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(double quantile, double value) {
        return hasQuantile(Labels.EMPTY, quantile, doubleEqualTo(value));
    }

    /**
     * Verifies the unlabeled quantile value using a custom {@link DoubleAssert}.
     *
     * @param quantile    the quantile (e.g. {@code 0.5}, {@code 0.9}, {@code 0.99}).
     * @param valueAssert assertion for the quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(double quantile, Consumer<? super DoubleAssert> valueAssert) {
        return hasQuantile(Labels.EMPTY, quantile, valueAssert);
    }

    /**
     * Verifies the quantile value for the data point matching {@code labels}.
     *
     * @param labels   the expected labels.
     * @param quantile the quantile.
     * @param value    the expected quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(Labels labels, double quantile, double value) {
        return hasQuantile(labels, quantile, doubleEqualTo(value));
    }

    /**
     * Verifies the quantile value for the data point matching {@code labels} using a custom {@link DoubleAssert}.
     *
     * @param labels      the expected labels.
     * @param quantile    the quantile.
     * @param valueAssert assertion for the quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(Labels labels, double quantile, Consumer<? super DoubleAssert> valueAssert) {
        isNotNull();
        SummarySnapshot.SummaryDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        assertQuantile(dp, quantile, valueAssert);
        return myself;
    }

    /**
     * Verifies the quantile value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @param quantile    the quantile.
     * @param value       the expected quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(List<String> labelValues, double quantile, double value) {
        return hasQuantile(labelValues, quantile, doubleEqualTo(value));
    }

    /**
     * Verifies the quantile value for the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names) using a custom {@link DoubleAssert}.
     *
     * @param labelValues the expected label values.
     * @param quantile    the quantile.
     * @param valueAssert assertion for the quantile value.
     * @return {@code this} assertion object.
     */
    public SELF hasQuantile(List<String> labelValues, double quantile, Consumer<? super DoubleAssert> valueAssert) {
        isNotNull();
        SummarySnapshot.SummaryDataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertQuantile(dp, quantile, valueAssert);
        return myself;
    }

    private void assertQuantile(SummarySnapshot.SummaryDataPointSnapshot dp,
                                double expectedQuantile,
                                Consumer<? super DoubleAssert> valueAssert) {
        Quantiles quantiles = dp.getQuantiles();
        for (Quantile q : quantiles) {
            if (Double.compare(q.getQuantile(), expectedQuantile) == 0) {
                assertDoubleValue("quantile " + expectedQuantile, dp.getLabels(), q.getValue(), valueAssert);
                return;
            }
        }
        List<Double> available = new ArrayList<>(quantiles.size());
        for (Quantile q : quantiles) {
            available.add(q.getQuantile());
        }
        failWithMessage("Expected quantile <%s> for %s%s, but available quantiles were %s",
                expectedQuantile, metricName(), formatLabels(dp.getLabels()), available);
    }
}
