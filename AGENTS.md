# AGENTS.md

Guidance for coding agents working in `assertj-prometheus-metrics`.

## Project Overview

- **Artifact**: `de.m3y.prometheus.assertj:assertj-prometheus`
- **Purpose**: AssertJ assertion library for [Prometheus Java Client 1.x](https://github.com/prometheus/client_java) (`io.prometheus:prometheus-metrics-model`).
- **Requirements**: JDK 21+, Maven 3.9+ (enforced by `maven-enforcer-plugin`).
- **Runtime dependencies**: `assertj-core`, `prometheus-metrics-model`.
- **Test dependencies**: JUnit 4 (`junit:junit:4.13.2`), `prometheus-metrics-core`, `prometheus-metrics-instrumentation-jvm`.

## Build & Verification Commands

Use the Maven wrapper (`./mvnw`):

```bash
./mvnw clean verify                            # Full build, tests, enforcer, sources jar
./mvnw test                                    # Run all unit tests
./mvnw test -Dtest=MetricSnapshotAssertTest    # Run a single test class
./mvnw javadoc:javadoc                         # Verify Javadoc generation (no broken links/tags)
```

Compiler is configured with `<release>21</release>`, `-Xlint:all`, `showWarnings=true`, and `showDeprecation=true`. Keep builds warning-free.

## Architecture

All production and test code lives in `de.m3y.prometheus.assertj` (`src/main/java` and `src/test/java`).

### Entry Points & Utilities

- `MetricSnapshotAssert`: Main AssertJ entry point (`assertThat(MetricSnapshot)`), DSL helpers (`labels(String...)`, `labelValues(String...)`), and type-narrowing methods (`hasTypeOfCounter()`, `hasTypeOfGauge()`, `hasTypeOfHistogram()`, `hasTypeOfSummary()`, `hasTypeOfInfo()`, `hasTypeOfStateSet()`, `hasTypeOfUnknown()`).
- `MetricSnapshotUtils`: Static helpers (`getMetricSnapshot(...)`) to look up a `MetricSnapshot` by name from `PrometheusRegistry.defaultRegistry`, a specific `PrometheusRegistry`, a `MultiCollector`, `MetricSnapshots`, or `Collection<MetricSnapshot>`. Throws `IllegalArgumentException` with closest metric name suggestions (via `StringUtils.similar(...)`).
- `StringUtils`: Levenshtein-based similarity helper used for error suggestions.

### Assertion Hierarchy

Follows the standard AssertJ self-typed abstract/concrete pair pattern so users can subclass assertions:

```text
AbstractMetricSnapshotAssert<SELF, ACTUAL>
├── MetricSnapshotAssert
├── AbstractInfoSnapshotAssert<SELF>         -> InfoSnapshotAssert
├── AbstractStateSetSnapshotAssert<SELF>     -> StateSetSnapshotAssert
├── AbstractValueSnapshotAssert<SELF, ACTUAL, DP>
│   ├── AbstractCounterSnapshotAssert<SELF>  -> CounterSnapshotAssert
│   ├── AbstractGaugeSnapshotAssert<SELF>    -> GaugeSnapshotAssert
│   └── AbstractUnknownSnapshotAssert<SELF>  -> UnknownSnapshotAssert
└── AbstractDistributionSnapshotAssert<SELF, ACTUAL, DP>
    ├── AbstractSummarySnapshotAssert<SELF>  -> SummarySnapshotAssert
    └── AbstractHistogramSnapshotAssert<SELF>-> HistogramSnapshotAssert
```

Each concrete `*SnapshotAssert` exposes a protected constructor and a static `assertThat(<Type>Snapshot)` factory method.

## Conventions & Design Patterns

### Assertion Overloads
Value-based assertions on data points consistently provide 6 overloads:
1. Unlabeled (`Labels.EMPTY`) — exact primitive (`double`/`long`) and `Consumer<? super DoubleAssert|LongAssert>`
2. `Labels` (order-independent, recommended) — exact primitive and `Consumer<...>`
3. Positional `List<String> labelValues` (ordered by alphabetically sorted label names) — exact primitive and `Consumer<...>`

Delegate exact-value overloads to the `Consumer` overload (e.g., `da -> da.isEqualTo(value)`), and use `assertDoubleValue(...)` / `assertLongValue(...)` from `AbstractMetricSnapshotAssert` so `AssertionError`s include metric name and label context.

### Prometheus Java Client 1.x Semantics
- **Metric names**: Match against both `MetricMetadata#getName()` and `MetricMetadata#getPrometheusName()` (e.g., an `Info` metric registered as `app_build_info` has metadata name `app_build`).
- **Data points**: Each `DataPointSnapshot` represents one unique label combination (unlike legacy `simpleclient` where `_sum`, `_count`, `_bucket`, and `_created` were separate samples).
- **Classic histogram buckets**: `ClassicHistogramBuckets` stores non-cumulative per-bucket counts; `AbstractHistogramSnapshotAssert#hasBucketCount` sums them to assert **cumulative** counts (`<= le`, using `Double.POSITIVE_INFINITY` for `+Inf`).

### Error Messages & Javadoc
- Use `failWithMessage(...)` with `metricName()`, `formatLabels(...)`, and `toPrettyString(...)` (or available bounds/quantiles) so test failures are immediately actionable.
- Keep Javadoc complete on all `public` and `protected` classes and methods (`@param`, `@return`, `@see`); the `release` profile attaches Javadocs.

### Testing
- Uses **JUnit 4** (`org.junit.Test`, `org.junit.Before`) — do not introduce JUnit 5 APIs.
- Always reset `PrometheusRegistry.defaultRegistry.clear()` in `@Before` when tests register metrics on the default registry, or use a local `new PrometheusRegistry()`.
- Test both positive assertions and failure paths (expecting `AssertionError` via `org.assertj.core.api.Assertions.assertThatExceptionOfType(AssertionError.class)`).
