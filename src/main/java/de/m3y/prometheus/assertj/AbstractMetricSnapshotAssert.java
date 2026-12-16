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
import org.assertj.core.api.DoubleAssert;
import org.assertj.core.api.LongAssert;
import org.assertj.core.api.WritableAssertionInfo;

import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.function.Consumer;

/**
 * Base AssertJ assertion for Prometheus {@link MetricSnapshot}s.
 * <p>
 * Do not use directly; use {@link MetricSnapshotAssert#assertThat(MetricSnapshot)} instead.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the concrete {@link MetricSnapshot} type.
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
    protected AbstractMetricSnapshotAssert(ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    SELF copyAssertionStateFrom(AbstractMetricSnapshotAssert<?, ?> source) {
        WritableAssertionInfo sourceInfo = source.getWritableAssertionInfo();
        WritableAssertionInfo targetInfo = getWritableAssertionInfo();
        if (sourceInfo.description() != null) {
            targetInfo.description(sourceInfo.description());
        }
        if (sourceInfo.overridingErrorMessage() != null) {
            targetInfo.overridingErrorMessage(sourceInfo.overridingErrorMessage());
        }
        if (sourceInfo.representation() != null) {
            targetInfo.useRepresentation(sourceInfo.representation());
        }
        return myself;
    }

    /**
     * Verifies the metric name (matches either {@link MetricMetadata#getName()} or
     * {@link MetricMetadata#getPrometheusName()}).
     *
     * @param expectedName the expected metric name.
     * @return {@code this} assertion object.
     */
    public SELF hasName(String expectedName) {
        isNotNull();
        MetricMetadata metadata = actual.getMetadata();
        if (!Objects.equals(metadata.getName(), expectedName)
                && !Objects.equals(metadata.getPrometheusName(), expectedName)) {
            failWithMessage("Expected MetricSnapshot name to be <%s> but was <%s>",
                    expectedName, metadata.getName());
        }
        return myself;
    }

    /**
     * Verifies the metric help text.
     *
     * @param expectedHelp the expected help text.
     * @return {@code this} assertion object.
     */
    public SELF hasHelp(String expectedHelp) {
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
    public SELF hasUnit(Unit expectedUnit) {
        isNotNull();
        Unit actualUnit = actual.getMetadata().getUnit();
        if (!Objects.equals(actualUnit, expectedUnit)) {
            failWithMessage("Expected MetricSnapshot %s unit to be <%s> but was <%s>",
                    metricName(), expectedUnit, actualUnit);
        }
        return myself;
    }

    /**
     * Verifies the {@link MetricType} of the snapshot.
     *
     * @param type the expected metric type.
     * @return {@code this} assertion object.
     */
    public SELF hasType(MetricType type) {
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
     * Verifies the label names of the snapshot's data points (order-independent).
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
                org.assertj.core.api.Assertions.assertThat(actualLabelNames).containsExactlyInAnyOrder(labelNames);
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
        isNotNull();
        DataPointSnapshot dp = findDataPoint(actual.getDataPoints(), labelValues);
        assertCreatedTimestamp(dp, timestampAssert);
        return myself;
    }

    private void assertCreatedTimestamp(DataPointSnapshot dp, Consumer<? super LongAssert> timestampAssert) {
        Objects.requireNonNull(timestampAssert, "timestampAssert must not be null");
        if (!dp.hasCreatedTimestamp()) {
            failWithMessage("Expected %s%s to have a created timestamp, but none was set",
                    metricName(), formatLabels(dp.getLabels()));
        }
        assertLongValue("created timestamp", dp.getLabels(), dp.getCreatedTimestampMillis(), timestampAssert);
    }

    /**
     * Finds the data point matching the exact {@link Labels}, failing the assertion if none exists.
     *
     * @param dataPoints     the data points to search.
     * @param expectedLabels the expected labels.
     * @param <DP>           the data point type.
     * @return the matching data point.
     */
    protected <DP extends DataPointSnapshot> DP findDataPoint(List<DP> dataPoints, Labels expectedLabels) {
        hasAnyDataPoints();
        Labels target = expectedLabels != null ? expectedLabels : Labels.EMPTY;
        for (DP dp : dataPoints) {
            if (dp.getLabels().equals(target)) {
                return dp;
            }
        }
        throw failure("Expected %s%s in data points:\n%s",
                metricName(), formatLabels(target), toPrettyString(dataPoints));
    }

    /**
     * Finds the data point matching the positional {@code expectedLabelValues} (ordered by alphabetically
     * sorted label names in {@link Labels}), failing the assertion if none exists.
     *
     * @param dataPoints          the data points to search.
     * @param expectedLabelValues the expected label values.
     * @param <DP>                the data point type.
     * @return the matching data point.
     */
    protected <DP extends DataPointSnapshot> DP findDataPoint(List<DP> dataPoints, List<String> expectedLabelValues) {
        hasAnyDataPoints();
        List<String> targetValues = expectedLabelValues != null ? expectedLabelValues : List.of();
        for (DP dp : dataPoints) {
            Labels dpLabels = dp.getLabels();
            if (dpLabels.size() == targetValues.size()) {
                boolean match = true;
                for (int i = 0; i < dpLabels.size(); i++) {
                    if (!Objects.equals(dpLabels.getValue(i), targetValues.get(i))) {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    return dp;
                }
            }
        }
        Labels firstLabels = dataPoints.getFirst().getLabels();
        throw failure("Expected %s{%s} in data points:\n%s",
                metricName(), joinLabelNamesAndValues(firstLabels, targetValues), toPrettyString(dataPoints));
    }

    /**
     * Returns a {@link Consumer} that asserts equality using {@link Double#valueOf(double)} so that
     * {@link Double#NaN} matches {@link Double#NaN} (AssertJ's primitive {@code isEqualTo(double)}
     * compares with {@code ==}, which fails for {@code NaN}).
     *
     * @param expected the expected value.
     * @return the equality assertion consumer.
     */
    protected static Consumer<DoubleAssert> doubleEqualTo(double expected) {
        return da -> da.isEqualTo(Double.valueOf(expected));
    }

    /**
     * Applies a {@link DoubleAssert} consumer to {@code actualValue}, wrapping any {@link AssertionError}
     * with metric and label context.
     *
     * @param description  the field description (e.g. "value", "sum", "quantile 0.9").
     * @param labels       the data point labels.
     * @param actualValue  the actual double value.
     * @param valueAssert  the assertion consumer.
     */
    protected void assertDoubleValue(String description,
                                     Labels labels,
                                     double actualValue,
                                     Consumer<? super DoubleAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        try {
            valueAssert.accept(new DoubleAssert(actualValue));
        } catch (AssertionError ae) {
            failWithMessage("Unexpected %s for %s%s: %s",
                    description, metricName(), formatLabels(labels), ae.getMessage());
        }
    }

    /**
     * Applies a {@link LongAssert} consumer to {@code actualValue}, wrapping any {@link AssertionError}
     * with metric and label context.
     *
     * @param description  the field description (e.g. "count", "bucket le=10.0 count").
     * @param labels       the data point labels.
     * @param actualValue  the actual long value.
     * @param valueAssert  the assertion consumer.
     */
    protected void assertLongValue(String description,
                                   Labels labels,
                                   long actualValue,
                                   Consumer<? super LongAssert> valueAssert) {
        Objects.requireNonNull(valueAssert, "valueAssert must not be null");
        try {
            valueAssert.accept(new LongAssert(actualValue));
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
     * @param snapshot the snapshot.
     * @return the corresponding {@link MetricType}.
     */
    protected static MetricType resolveMetricType(MetricSnapshot snapshot) {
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
        StringJoiner joiner = new StringJoiner(", ", "{", "}");
        for (int i = 0; i < labels.size(); i++) {
            joiner.add(labels.getName(i) + "=" + labels.getValue(i));
        }
        return joiner.toString();
    }

    /**
     * Pretty-prints a list of data points for assertion error messages.
     *
     * @param dataPoints the data points.
     * @return pretty-printed representation.
     */
    protected String toPrettyString(List<? extends DataPointSnapshot> dataPoints) {
        StringJoiner joiner = new StringJoiner(",\n", "[", "]");
        for (DataPointSnapshot dp : dataPoints) {
            StringBuilder entry = new StringBuilder();
            entry.append(metricName()).append(formatLabels(dp.getLabels()));
            switch (dp) {
                case CounterSnapshot.CounterDataPointSnapshot c -> entry.append(' ').append(c.getValue());
                case GaugeSnapshot.GaugeDataPointSnapshot g -> entry.append(' ').append(g.getValue());
                case UnknownSnapshot.UnknownDataPointSnapshot u -> entry.append(' ').append(u.getValue());
                case InfoSnapshot.InfoDataPointSnapshot ignored -> entry.append(" 1");
                case SummarySnapshot.SummaryDataPointSnapshot s ->
                        entry.append(" count=").append(s.getCount()).append(", sum=").append(s.getSum());
                case HistogramSnapshot.HistogramDataPointSnapshot h ->
                        entry.append(" count=").append(h.getCount()).append(", sum=").append(h.getSum());
                case StateSetSnapshot.StateSetDataPointSnapshot ss -> {
                    StringJoiner states = new StringJoiner(", ", " [", "]");
                    for (int i = 0; i < ss.size(); i++) {
                        states.add(ss.getName(i) + "=" + ss.isTrue(i));
                    }
                    entry.append(states);
                }
                default -> {
                    // Nothing extra
                }
            }
            joiner.add(entry);
        }
        return joiner.toString();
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
