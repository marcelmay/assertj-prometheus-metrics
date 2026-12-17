package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.registry.MetricType;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;
import io.prometheus.metrics.model.snapshots.DataPointSnapshot;
import io.prometheus.metrics.model.snapshots.GaugeSnapshot;
import io.prometheus.metrics.model.snapshots.HistogramSnapshot;
import io.prometheus.metrics.model.snapshots.InfoSnapshot;
import io.prometheus.metrics.model.snapshots.Label;
import io.prometheus.metrics.model.snapshots.Labels;
import io.prometheus.metrics.model.snapshots.MetricMetadata;
import io.prometheus.metrics.model.snapshots.MetricSnapshot;
import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import io.prometheus.metrics.model.snapshots.SummarySnapshot;
import io.prometheus.metrics.model.snapshots.Unit;
import io.prometheus.metrics.model.snapshots.UnknownSnapshot;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.AssertFactory;
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Base AssertJ assertion for Prometheus {@link MetricSnapshot}s.
 * <p>
 * Do not use directly; use {@link PrometheusAssertions#assertThat(MetricSnapshot)} or
 * {@link MetricSnapshotAssert#assertThat(MetricSnapshot)} instead.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link MetricSnapshot} type.
 * @see PrometheusAssertions#assertThat(MetricSnapshot)
 * @see MetricSnapshotAssert#assertThat(MetricSnapshot)
 */
public abstract class AbstractMetricSnapshotAssert<
        SELF extends AbstractMetricSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends MetricSnapshot>
        extends AbstractAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the metric snapshot to assert.
     * @param selfType the concrete assertion class.
     */
    protected AbstractMetricSnapshotAssert(@Nullable ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Publicly exposes {@link AbstractAssert#extracting(Function, AssertFactory)} so AssertJ
     * {@link org.assertj.core.api.SoftAssertions} proxies narrowed and navigated assertions.
     */
    @Override
    public <T, ASSERT extends AbstractAssert<?, ?>> ASSERT extracting(
            Function<? super ACTUAL, ? extends T> extractor,
            AssertFactory<T, ASSERT> assertFactory) {
        return super.extracting(extractor, assertFactory);
    }

    /**
     * Verifies the metric name (matches either {@link MetricMetadata#getName()} or
     * {@link MetricMetadata#getPrometheusName()}).
     *
     * @param expectedName the expected metric name.
     * @return {@code this} assertion object.
     */
    public SELF hasName(String expectedName) {
        Objects.requireNonNull(expectedName, "expectedName must not be null");
        isNotNull();
        MetricMetadata metadata = actual.getMetadata();
        if (!Objects.equals(metadata.getName(), expectedName)
                && !Objects.equals(metadata.getPrometheusName(), expectedName)) {
            if (Objects.equals(metadata.getName(), metadata.getPrometheusName())) {
                failWithMessage("Expected MetricSnapshot name to be <%s> but was <%s>",
                        expectedName, metadata.getName());
            } else {
                failWithMessage("Expected MetricSnapshot name to be <%s> but was <%s> (prometheusName: <%s>)",
                        expectedName, metadata.getName(), metadata.getPrometheusName());
            }
        }
        return myself;
    }

    /**
     * Verifies the metric help text.
     *
     * @param expectedHelp the expected help text (may be {@code null} to assert no help).
     * @return {@code this} assertion object.
     */
    public SELF hasHelp(@Nullable String expectedHelp) {
        isNotNull();
        String actualHelp = actual.getMetadata().getHelp();
        if (!Objects.equals(actualHelp, expectedHelp)) {
            failWithMessage("Expected MetricSnapshot %s help to be <%s> but was <%s>",
                    metricName(), expectedHelp, actualHelp);
        }
        return myself;
    }

    /**
     * Verifies the metric unit.
     *
     * @param expectedUnit the expected unit (may be {@code null} to assert no unit).
     * @return {@code this} assertion object.
     */
    public SELF hasUnit(@Nullable Unit expectedUnit) {
        isNotNull();
        Unit actualUnit = actual.getMetadata().getUnit();
        if (!Objects.equals(actualUnit, expectedUnit)) {
            failWithMessage("Expected MetricSnapshot %s unit to be <%s> but was <%s>",
                    metricName(), expectedUnit, actualUnit);
        }
        return myself;
    }

    /**
     * Verifies that the metric has no unit ({@code null}).
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoUnit() {
        return hasUnit(null);
    }

    /**
     * Verifies the {@link MetricType} of the snapshot.
     *
     * @param type the expected metric type.
     * @return {@code this} assertion object.
     */
    public SELF hasType(MetricType type) {
        Objects.requireNonNull(type, "type must not be null");
        isNotNull();
        MetricType actualType = resolveMetricType(actual);
        if (!Objects.equals(actualType, type)) {
            failWithMessage("Expected MetricSnapshot %s type to be <%s> but was <%s>",
                    metricName(), type, actualType);
        }
        return myself;
    }

    /**
     * Verifies that one or more data points exist.
     * <p>
     * Note: Metrics without labels always have a single initial data point.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasAnyDataPoints() {
        isNotNull();
        List<? extends DataPointSnapshot> dataPoints = actual.getDataPoints();
        if (dataPoints == null || dataPoints.isEmpty()) {
            failWithMessage("Expected one or more MetricSnapshot %s data points but was <%s>",
                    metricName(), dataPoints);
        }
        return myself;
    }

    /**
     * Verifies that no data points exist.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoDataPoints() {
        return hasDataPointSize(0);
    }

    /**
     * Verifies the number of data points in this snapshot.
     * <p>
     * Note: In Prometheus Java client 1.x, each data point represents one unique label combination
     * (unlike legacy simpleclient where {@code _sum}, {@code _count}, {@code _bucket}, and
     * {@code _created} were separate samples).
     *
     * @param size the expected number of data points.
     * @return {@code this} assertion object.
     */
    public SELF hasDataPointSize(int size) {
        isNotNull();
        List<? extends DataPointSnapshot> dataPoints = actual.getDataPoints();
        if (dataPoints == null) {
            failWithMessage("Expected MetricSnapshot %s to have %s data points but data points list was null",
                    metricName(), size);
        } else if (dataPoints.size() != size) {
            failWithMessage("Expected MetricSnapshot %s to have %s data points but had %s.\nData points are:\n%s",
                    metricName(), size, dataPoints.size(), toPrettyString(dataPoints));
        }
        return myself;
    }

    /**
     * Verifies the label names of all data points in this snapshot (order-independent).
     * <p>
     * Note: Because {@link MetricMetadata} does not store label names in Prometheus Java Client 1.x,
     * this assertion requires at least one data point to exist.
     *
     * @param labelNames the expected label names (empty to assert no labels).
     * @return {@code this} assertion object.
     */
    public SELF hasLabelNames(String... labelNames) {
        Objects.requireNonNull(labelNames, "labelNames must not be null");
        hasAnyDataPoints();
        for (DataPointSnapshot dp : actual.getDataPoints()) {
            List<String> actualLabelNames = dp.getLabels().stream().map(Label::getName).toList();
            try {
                org.assertj.core.api.Assertions.assertThat(actualLabelNames)
                        .withRepresentation(info.representation())
                        .containsExactlyInAnyOrder(labelNames);
            } catch (AssertionError ae) {
                if (labelNames.length == 0) {
                    failWithMessage("Expected MetricSnapshot %s data points to have no labels: %s",
                            metricName(), ae.getMessage());
                } else {
                    failWithMessage("Expected MetricSnapshot %s data points to have given labels: %s\nData points are:\n%s",
                            metricName(), ae.getMessage(), toPrettyString(actual.getDataPoints()));
                }
            }
        }
        return myself;
    }

    /**
     * Verifies that a data point exists with the exact given {@link Labels}.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasLabels(Labels labels) {
        Objects.requireNonNull(labels, "labels must not be null");
        isNotNull();
        findDataPoint(actual.getDataPoints(), labels);
        return myself;
    }

    /**
     * Verifies that no data point exists with the exact given {@link Labels}.
     *
     * @param labels the unexpected labels.
     * @return {@code this} assertion object.
     */
    public SELF doesNotHaveLabels(Labels labels) {
        Objects.requireNonNull(labels, "labels must not be null");
        isNotNull();
        List<? extends DataPointSnapshot> dataPoints = actual.getDataPoints();
        if (dataPoints != null) {
            DataPointSnapshot match = findDataPointOrNull(dataPoints, labels);
            if (match != null) {
                failWithMessage("Expected MetricSnapshot %s not to contain data point with labels %s, but found:\n%s",
                        metricName(), formatLabels(labels), toPrettyString(List.of(match)));
            }
        }
        return myself;
    }

    /**
     * Verifies that a data point exists with the given positional label values
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values (empty to assert a data point with no labels).
     * @return {@code this} assertion object.
     */
    public SELF hasLabelValues(String... labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        return hasLabelValues(List.of(labelValues));
    }

    /**
     * Verifies that a data point exists with the given positional label values
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasLabelValues(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        findDataPoint(actual.getDataPoints(), labelValues);
        return myself;
    }

    /**
     * Verifies that no data point exists with the given positional label values
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues the unexpected label values.
     * @return {@code this} assertion object.
     */
    public SELF doesNotHaveLabelValues(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        List<? extends DataPointSnapshot> dataPoints = actual.getDataPoints();
        if (dataPoints != null) {
            DataPointSnapshot match = findDataPointOrNull(dataPoints, labelValues);
            if (match != null) {
                failWithMessage("Expected MetricSnapshot %s not to contain data point with label values %s, but found:\n%s",
                        metricName(), labelValues, toPrettyString(List.of(match)));
            }
        }
        return myself;
    }

    /**
     * Verifies that at least one data point contains all of the given {@code partialLabels}
     * (additional labels on the data point are allowed).
     *
     * @param partialLabels the subset of labels that must be present on a data point.
     * @return {@code this} assertion object.
     */
    public SELF hasAnyDataPointWithLabels(Labels partialLabels) {
        Objects.requireNonNull(partialLabels, "partialLabels must not be null");
        hasAnyDataPoints();
        for (DataPointSnapshot dp : actual.getDataPoints()) {
            if (containsAllLabels(dp.getLabels(), partialLabels)) {
                return myself;
            }
        }
        failWithMessage("Expected MetricSnapshot %s to have a data point containing labels %s, but data points were:\n%s",
                metricName(), formatLabels(partialLabels), toPrettyString(actual.getDataPoints()));
        return myself;
    }

    /**
     * Verifies the created timestamp (in milliseconds) of the unlabeled data point.
     *
     * @param expectedTimestampMillis the expected created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(long expectedTimestampMillis) {
        return hasCreatedTimestamp(Labels.EMPTY, la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the created timestamp (in milliseconds) of the unlabeled data point.
     *
     * @param timestampAssert AssertJ assertion for the created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(Consumer<? super LongAssert> timestampAssert) {
        return hasCreatedTimestamp(Labels.EMPTY, timestampAssert);
    }

    /**
     * Verifies the created timestamp (in milliseconds) of the data point matching {@code labels}.
     *
     * @param labels                  the expected labels.
     * @param expectedTimestampMillis the expected created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(Labels labels, long expectedTimestampMillis) {
        return hasCreatedTimestamp(labels, la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the created timestamp (in milliseconds) of the data point matching {@code labels}.
     *
     * @param labels          the expected labels.
     * @param timestampAssert AssertJ assertion for the created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(Labels labels, Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        assertCreatedTimestamp(dp, timestampAssert);
        return myself;
    }

    /**
     * Verifies the created timestamp (in milliseconds) of the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues             the expected label values.
     * @param expectedTimestampMillis the expected created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(List<String> labelValues, long expectedTimestampMillis) {
        return hasCreatedTimestamp(labelValues, la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the created timestamp (in milliseconds) of the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues     the expected label values.
     * @param timestampAssert AssertJ assertion for the created timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasCreatedTimestamp(List<String> labelValues, Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertCreatedTimestamp(dp, timestampAssert);
        return myself;
    }

    /**
     * Verifies that the unlabeled data point has no created timestamp.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoCreatedTimestamp() {
        return hasNoCreatedTimestamp(Labels.EMPTY);
    }

    /**
     * Verifies that the data point matching {@code labels} has no created timestamp.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasNoCreatedTimestamp(Labels labels) {
        Objects.requireNonNull(labels, "labels must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        assertNoCreatedTimestamp(dp);
        return myself;
    }

    /**
     * Verifies that the data point matching positional {@code labelValues} has no created timestamp.
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasNoCreatedTimestamp(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertNoCreatedTimestamp(dp);
        return myself;
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of the unlabeled data point.
     *
     * @param expectedTimestampMillis the expected scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(long expectedTimestampMillis) {
        return hasScrapeTimestamp(Labels.EMPTY, la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of the unlabeled data point.
     *
     * @param timestampAssert AssertJ assertion for the scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(Consumer<? super LongAssert> timestampAssert) {
        return hasScrapeTimestamp(Labels.EMPTY, timestampAssert);
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of the data point matching {@code labels}.
     *
     * @param labels                  the expected labels.
     * @param expectedTimestampMillis the expected scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(Labels labels, long expectedTimestampMillis) {
        return hasScrapeTimestamp(labels, la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of the data point matching {@code labels}.
     *
     * @param labels          the expected labels.
     * @param timestampAssert AssertJ assertion for the scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(Labels labels, Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(labels, "labels must not be null");
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        assertScrapeTimestamp(dp, timestampAssert);
        return myself;
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues             the expected label values.
     * @param expectedTimestampMillis the expected scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(List<String> labelValues, long expectedTimestampMillis) {
        return hasScrapeTimestamp(labelValues, la -> la.isEqualTo(expectedTimestampMillis));
    }

    /**
     * Verifies the scrape timestamp (in milliseconds) of the data point matching positional {@code labelValues}
     * (ordered by alphabetically sorted label names).
     *
     * @param labelValues     the expected label values.
     * @param timestampAssert AssertJ assertion for the scrape timestamp in milliseconds.
     * @return {@code this} assertion object.
     */
    public SELF hasScrapeTimestamp(List<String> labelValues, Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertScrapeTimestamp(dp, timestampAssert);
        return myself;
    }

    /**
     * Verifies that the unlabeled data point has no scrape timestamp.
     *
     * @return {@code this} assertion object.
     */
    public SELF hasNoScrapeTimestamp() {
        return hasNoScrapeTimestamp(Labels.EMPTY);
    }

    /**
     * Verifies that the data point matching {@code labels} has no scrape timestamp.
     *
     * @param labels the expected labels.
     * @return {@code this} assertion object.
     */
    public SELF hasNoScrapeTimestamp(Labels labels) {
        Objects.requireNonNull(labels, "labels must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labels);
        assertNoScrapeTimestamp(dp);
        return myself;
    }

    /**
     * Verifies that the data point matching positional {@code labelValues} has no scrape timestamp.
     *
     * @param labelValues the expected label values.
     * @return {@code this} assertion object.
     */
    public SELF hasNoScrapeTimestamp(List<String> labelValues) {
        Objects.requireNonNull(labelValues, "labelValues must not be null");
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertNoScrapeTimestamp(dp);
        return myself;
    }

    private void assertCreatedTimestamp(DataPointSnapshot dp, Consumer<? super LongAssert> timestampAssert) {
        if (!dp.hasCreatedTimestamp()) {
            failWithMessage("Expected %s%s to have a created timestamp, but none was set",
                    metricName(), formatLabels(dp.getLabels()));
        }
        assertLongValue("created timestamp", dp.getLabels(), dp.getCreatedTimestampMillis(), timestampAssert);
    }

    private void assertNoCreatedTimestamp(DataPointSnapshot dp) {
        if (dp.hasCreatedTimestamp()) {
            failWithMessage("Expected %s%s not to have a created timestamp, but was <%s>",
                    metricName(), formatLabels(dp.getLabels()), dp.getCreatedTimestampMillis());
        }
    }

    private void assertScrapeTimestamp(DataPointSnapshot dp, Consumer<? super LongAssert> timestampAssert) {
        if (!dp.hasScrapeTimestamp()) {
            failWithMessage("Expected %s%s to have a scrape timestamp, but none was set",
                    metricName(), formatLabels(dp.getLabels()));
        }
        assertLongValue("scrape timestamp", dp.getLabels(), dp.getScrapeTimestampMillis(), timestampAssert);
    }

    private void assertNoScrapeTimestamp(DataPointSnapshot dp) {
        if (dp.hasScrapeTimestamp()) {
            failWithMessage("Expected %s%s not to have a scrape timestamp, but was <%s>",
                    metricName(), formatLabels(dp.getLabels()), dp.getScrapeTimestampMillis());
        }
    }

    /**
     * Finds the data point matching the exact {@link Labels}, failing the assertion if none exists.
     *
     * @param dataPoints     the data points to search.
     * @param expectedLabels the expected labels (must not be {@code null}).
     * @param <DP>           the data point type.
     * @return the matching data point.
     */
    protected <DP extends DataPointSnapshot> DP findDataPoint(@Nullable List<DP> dataPoints, Labels expectedLabels) {
        Objects.requireNonNull(expectedLabels, "expectedLabels must not be null");
        isNotNull();
        if (dataPoints == null || dataPoints.isEmpty()) {
            throw failure("Expected one or more MetricSnapshot %s data points but was <%s>",
                    metricName(), dataPoints);
        }
        DP match = findDataPointOrNull(dataPoints, expectedLabels);
        if (match != null) {
            return match;
        }
        throw failure("Expected %s%s in data points:\n%s",
                metricName(), formatLabels(expectedLabels), toPrettyString(dataPoints));
    }

    /**
     * Finds the data point matching the positional {@code expectedLabelValues} (ordered by alphabetically
     * sorted label names in {@link Labels}), failing the assertion if none exists.
     *
     * @param dataPoints          the data points to search.
     * @param expectedLabelValues the expected label values (must not be {@code null}).
     * @param <DP>                the data point type.
     * @return the matching data point.
     */
    protected <DP extends DataPointSnapshot> DP findDataPoint(@Nullable List<DP> dataPoints, List<String> expectedLabelValues) {
        Objects.requireNonNull(expectedLabelValues, "expectedLabelValues must not be null");
        isNotNull();
        if (dataPoints == null || dataPoints.isEmpty()) {
            throw failure("Expected one or more MetricSnapshot %s data points but was <%s>",
                    metricName(), dataPoints);
        }
        DP match = findDataPointOrNull(dataPoints, expectedLabelValues);
        if (match != null) {
            return match;
        }
        Labels firstLabels = dataPoints.getFirst().getLabels();
        throw failure("Expected %s{%s} in data points:\n%s",
                metricName(), joinLabelNamesAndValues(firstLabels, expectedLabelValues), toPrettyString(dataPoints));
    }

    static <DP extends DataPointSnapshot> @Nullable DP findDataPointOrNull(List<DP> dataPoints, Labels expectedLabels) {
        for (DP dp : dataPoints) {
            if (dp.getLabels().equals(expectedLabels)) {
                return dp;
            }
        }
        return null;
    }

    static <DP extends DataPointSnapshot> @Nullable DP findDataPointOrNull(List<DP> dataPoints, List<String> expectedLabelValues) {
        for (DP dp : dataPoints) {
            Labels dpLabels = dp.getLabels();
            if (dpLabels.size() == expectedLabelValues.size()) {
                boolean match = true;
                for (int i = 0; i < dpLabels.size(); i++) {
                    if (!Objects.equals(dpLabels.getValue(i), expectedLabelValues.get(i))) {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    return dp;
                }
            }
        }
        return null;
    }

    static boolean containsAllLabels(Labels actualLabels, Labels requiredLabels) {
        for (int i = 0; i < requiredLabels.size(); i++) {
            String name = requiredLabels.getName(i);
            String expectedValue = requiredLabels.getValue(i);
            if (!actualLabels.contains(name) || !Objects.equals(actualLabels.get(name), expectedValue)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns a {@link Consumer} that asserts equality on a {@link DoubleAssert} such that
     * {@link Double#NaN} matches {@link Double#NaN} via {@link DoubleAssert#isNaN()}, while
     * non-NaN values use primitive {@link DoubleAssert#isEqualTo(double)} (so {@code -0.0 == +0.0}).
     *
     * @param expected the expected value.
     * @return the equality assertion consumer.
     */
    protected static Consumer<DoubleAssert> doubleEqualTo(double expected) {
        return Double.isNaN(expected) ? DoubleAssert::isNaN : da -> da.isEqualTo(expected);
    }

    /**
     * Applies a {@link DoubleAssert} consumer to {@code actualValue}, wrapping any {@link AssertionError}
     * with metric and label context.
     *
     * @param description the field description (e.g. "value", "sum", "quantile 0.9").
     * @param labels      the data point labels.
     * @param actualValue the actual double value.
     * @param valueAssert the assertion consumer.
     */
    protected void assertDoubleValue(String description,
                                     Labels labels,
                                     double actualValue,
                                     Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        try {
            DoubleAssert doubleAssert = new DoubleAssert(actualValue);
            doubleAssert.withRepresentation(info.representation());
            valueAssert.accept(doubleAssert);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected %s for %s%s: %s",
                    description, metricName(), formatLabels(labels), ae.getMessage());
        }
    }

    /**
     * Applies a {@link LongAssert} consumer to {@code actualValue}, wrapping any {@link AssertionError}
     * with metric and label context.
     *
     * @param description the field description (e.g. "count", "bucket le=10.0 count").
     * @param labels      the data point labels.
     * @param actualValue the actual long value.
     * @param valueAssert the assertion consumer.
     */
    protected void assertLongValue(String description,
                                   Labels labels,
                                   long actualValue,
                                   Consumer<? super LongAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        try {
            LongAssert longAssert = new LongAssert(actualValue);
            longAssert.withRepresentation(info.representation());
            valueAssert.accept(longAssert);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected %s for %s%s: %s",
                    description, metricName(), formatLabels(labels), ae.getMessage());
        }
    }

    /**
     * Returns the metric name from metadata.
     *
     * @return the metric name.
     */
    protected String metricName() {
        return actual.getMetadata().getName();
    }

    /**
     * Resolves the {@link MetricType} for a {@link MetricSnapshot}.
     *
     * @param snapshot the snapshot (must not be {@code null}).
     * @return the corresponding {@link MetricType}.
     */
    protected static MetricType resolveMetricType(MetricSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot must not be null");
        return switch (snapshot) {
            case CounterSnapshot ignored -> MetricType.COUNTER;
            case GaugeSnapshot ignored -> MetricType.GAUGE;
            case HistogramSnapshot ignored -> MetricType.HISTOGRAM;
            case SummarySnapshot ignored -> MetricType.SUMMARY;
            case InfoSnapshot ignored -> MetricType.INFO;
            case StateSetSnapshot ignored -> MetricType.STATESET;
            case UnknownSnapshot ignored -> MetricType.UNKNOWN;
            default -> throw new IllegalStateException("Unsupported MetricSnapshot type: " + snapshot.getClass().getName());
        };
    }

    /**
     * Formats {@link Labels} as {@code {k1=v1, k2=v2}}.
     *
     * @param labels the labels to format.
     * @return formatted label string.
     */
    protected static String formatLabels(Labels labels) {
        return PrometheusRepresentation.formatLabels(labels);
    }

    /**
     * Pretty-prints a list of data points for assertion error messages.
     *
     * @param dataPoints the data points.
     * @return pretty-printed representation.
     */
    protected String toPrettyString(List<? extends DataPointSnapshot> dataPoints) {
        return PrometheusRepresentation.toPrettyString(metricName(), dataPoints);
    }

    private static String joinLabelNamesAndValues(Labels labelNamesSource, List<String> labelValues) {
        StringJoiner joiner = new StringJoiner(", ");
        int max = Math.max(labelNamesSource.size(), labelValues.size());
        for (int i = 0; i < max; i++) {
            String name = i < labelNamesSource.size() ? labelNamesSource.getName(i) : "";
            String value = i < labelValues.size() ? labelValues.get(i) : "";
            joiner.add(name + "=" + value);
        }
        return joiner.toString();
    }
}
