# AGENTS.md

Guidance for coding agents working in `assertj-prometheus-metrics`.

## Project Overview

- **Artifact**: `de.m3y.prometheus.assertj:assertj-prometheus`
- **Purpose**: AssertJ assertion library for [Prometheus Java Client 1.x](https://github.com/prometheus/client_java) (`io.prometheus:prometheus-metrics-model`).
- **Requirements**: JDK 21+, Maven 3.9+ (enforced by `maven-enforcer-plugin`).
- **Runtime dependencies**: `assertj-core`, `prometheus-metrics-model`, `org.jspecify:jspecify` (`@NullMarked` package with explicit `@Nullable`).
- **Test dependencies**: JUnit 5 Jupiter (`org.junit.jupiter:junit-jupiter`), `prometheus-metrics-core`, `prometheus-metrics-instrumentation-jvm`.

## Build & Verification Commands

Use the Maven wrapper (`./mvnw`):

```bash
./mvnw clean verify                            # Full build, tests, enforcer, JAR manifest
./mvnw test                                    # Run all unit tests
./mvnw test -Dtest=MetricSnapshotAssertTest    # Run a single test class
./mvnw javadoc:javadoc                         # Verify Javadoc generation (no broken links/tags)
```

Compiler is configured with `<release>21</release>`, `-Xlint:all`, `-Werror`, `showWarnings=true`, and `showDeprecation=true`. Builds must stay warning-free.

## Architecture

All production and test code lives in `de.m3y.prometheus.assertj` (`src/main/java` and `src/test/java`).

### Entry Points & Utilities

- `PrometheusAssertions`: Unified standalone AssertJ entry point (`assertThat(...)` for `PrometheusRegistry`, `MetricSnapshots`, `MultiCollector`, `Collector`, all `MetricSnapshot` types, all `DataPointSnapshot` types, and `Exemplar`, plus `labels(...)` and `labelValues(...)`).
- `BDDPrometheusAssertions`: BDD-style (`then(...)`) mirror of `PrometheusAssertions`.
- `PrometheusSoftAssertions`: `AutoCloseableSoftAssertionsProvider` supporting `PrometheusSoftAssertions.assertSoftly(...)` and try-with-resources across narrowing/navigation calls.
- `PrometheusAssertFactories`: `InstanceOfAssertFactory` constants for use with standard `org.assertj.core.api.Assertions.assertThat(...).asInstanceOf(...)`.
- `PrometheusRepresentation`: Custom AssertJ `StandardRepresentation` for readable formatting of Prometheus snapshots, data points, labels, and exemplars.
- `MetricSnapshotAssert`: Direct `MetricSnapshot` entry point, DSL helpers (`labels(String...)`, `labelValues(String...)`), and type-narrowing methods (`hasTypeOfCounter()`, `hasTypeOfGauge()`, `hasTypeOfHistogram()`, `hasTypeOfSummary()`, `hasTypeOfInfo()`, `hasTypeOfStateSet()`, `hasTypeOfUnknown()`).
- `MetricSnapshotUtils`: Static helpers (`getMetricSnapshot(...)`) to look up a `MetricSnapshot` by name from `PrometheusRegistry.defaultRegistry`, a specific `PrometheusRegistry`, a `MultiCollector`, `MetricSnapshots`, or `Iterable<? extends MetricSnapshot>`. Throws `IllegalArgumentException` with closest metric name suggestions (via `StringUtils.similar(...)`).
- `StringUtils`: Levenshtein-based similarity helper with deterministic alphabetical tie-breaking.

### Assertion Hierarchies

Every abstract assertion keeps `<SELF, ACTUAL>` as its first two type parameters and every concrete assertion exposes a **`public` 1-arg constructor** (`ConcreteAssert(@Nullable ActualType actual)`), which is required by AssertJ's `SoftProxies` / `ProxifyMethodChangingTheObjectUnderTest` when proxying narrowed or navigated assertions via public `extracting(...)`:

```text
AbstractMetricSnapshotsAssert<SELF, ACTUAL>  -> MetricSnapshotsAssert

AbstractExemplarAssert<SELF, ACTUAL>         -> ExemplarAssert

AbstractMetricSnapshotAssert<SELF, ACTUAL>
├── MetricSnapshotAssert
├── AbstractInfoSnapshotAssert<SELF, ACTUAL>         -> InfoSnapshotAssert
├── AbstractStateSetSnapshotAssert<SELF, ACTUAL>     -> StateSetSnapshotAssert
├── AbstractValueSnapshotAssert<SELF, ACTUAL, DP, DPA>
│   ├── AbstractCounterSnapshotAssert<SELF, ACTUAL>  -> CounterSnapshotAssert
│   ├── AbstractGaugeSnapshotAssert<SELF, ACTUAL>    -> GaugeSnapshotAssert
│   └── AbstractUnknownSnapshotAssert<SELF, ACTUAL>  -> UnknownSnapshotAssert
└── AbstractDistributionSnapshotAssert<SELF, ACTUAL, DP, DPA>
    ├── AbstractSummarySnapshotAssert<SELF, ACTUAL>  -> SummarySnapshotAssert
    └── AbstractHistogramSnapshotAssert<SELF, ACTUAL>-> HistogramSnapshotAssert

AbstractDataPointSnapshotAssert<SELF, ACTUAL>
├── InfoDataPointSnapshotAssert
├── AbstractStateSetDataPointSnapshotAssert<SELF, ACTUAL>     -> StateSetDataPointSnapshotAssert
├── AbstractValueDataPointSnapshotAssert<SELF, ACTUAL>
│   ├── CounterDataPointSnapshotAssert
│   ├── GaugeDataPointSnapshotAssert
│   └── UnknownDataPointSnapshotAssert
└── AbstractDistributionDataPointSnapshotAssert<SELF, ACTUAL>
    ├── AbstractSummaryDataPointSnapshotAssert<SELF, ACTUAL>  -> SummaryDataPointSnapshotAssert
    └── AbstractHistogramDataPointSnapshotAssert<SELF, ACTUAL>-> HistogramDataPointSnapshotAssert
```

Each typed `*SnapshotAssert` supports both callback-scoped assertions (`forUnlabeled`, `forLabels`, `forLabelValues`) and navigational assertions (`dataPoint()`, `dataPoint(Labels)`, `dataPoint(List<String>)`).

## Conventions & Design Patterns

### Nullability & Fail-Fast Validation
- The package is `@NullMarked` (JSpecify). Only `actual` assertion targets and explicitly nullable metadata (`help`, `unit`) are `@Nullable`.
- Non-null arguments (`Labels`, `List<String> labelValues`, assertion callbacks, names) fail fast with `Objects.requireNonNull(...)`.
- `labelValues(String...)` returns an unmodifiable `List.of(...)` (rejecting `null` elements).

### Assertion Overloads
Value-based assertions on snapshots consistently provide 6 overloads:
1. Unlabeled (`Labels.EMPTY`) — exact primitive (`double`/`long`) and `Consumer<? super DoubleAssert|LongAssert>`
2. `Labels` (order-independent, recommended) — exact primitive and `Consumer<...>`
3. Positional `List<String> labelValues` (ordered by alphabetically sorted label names) — exact primitive and `Consumer<...>`

Delegate exact `double` comparisons to `doubleEqualTo(double)` (which uses `DoubleAssert::isNaN` for `NaN` and primitive `da.isEqualTo(expected)` otherwise so `-0.0 == +0.0`), and propagate `info.representation()` to nested AssertJ assertions.

### Prometheus Java Client 1.x Semantics
- **Metric names**: Match against both `MetricMetadata#getName()` and `MetricMetadata#getPrometheusName()` (e.g., an `Info` metric registered as `app_build_info` has metadata name `app_build`).
- **Data points**: Each `DataPointSnapshot` represents one unique label combination (unlike legacy `simpleclient` where `_sum`, `_count`, `_bucket`, and `_created` were separate samples).
- **Classic histogram buckets**: `ClassicHistogramBuckets` stores non-cumulative per-bucket counts; `hasBucketCount` sums them to assert **cumulative** counts (`<= le`, using `Double.POSITIVE_INFINITY` for `+Inf`), while `hasNonCumulativeBucketCount` asserts per-bucket counts directly.
- **Native histograms & exemplars**: Supported via `AbstractHistogramDataPointSnapshotAssert` / `AbstractHistogramSnapshotAssert` and `ExemplarAssert`.

### Error Messages & Javadoc
- Use `failWithMessage(...)` / `failure(...)` with `metricName()`, `formatLabels(...)`, and `toPrettyString(...)` (or available bounds/quantiles/indices) so test failures are immediately actionable.
- Keep Javadoc complete on all `public` and `protected` classes and methods (`@param`, `@return`, `@see`); the `release` profile attaches Javadocs.

### Testing
- Uses **JUnit 5 Jupiter** (`org.junit.jupiter.api.Test`, `org.junit.jupiter.api.BeforeEach`).
- Always reset `PrometheusRegistry.defaultRegistry.clear()` in `@BeforeEach` when tests register metrics on the default registry, or use a local `new PrometheusRegistry()`.
- Test both positive assertions and failure paths, verifying failure message content via `assertThatExceptionOfType(AssertionError.class).isThrownBy(...).withMessageContaining(...)`.
