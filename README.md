# AssertJ support for Prometheus Metrics

[![Maven Central](https://img.shields.io/maven-central/v/de.m3y.prometheus.assertj/assertj-prometheus.svg?style=flat-square)](https://central.sonatype.com/artifact/de.m3y.prometheus.assertj/assertj-prometheus) [![javadoc](https://javadoc.io/badge2/de.m3y.prometheus.assertj/assertj-prometheus/javadoc.svg)](https://javadoc.io/doc/de.m3y.prometheus.assertj/assertj-prometheus)

This library provides AssertJ support for [Prometheus Java Client 1.x](https://github.com/prometheus/client_java) metrics (`io.prometheus:prometheus-metrics-model`),
which simplifies testing your own (Java) exporters or applications natively exposing Prometheus metrics.

> **Note:** Version `1.x` targets Prometheus Java Client `1.x` (`MetricSnapshot` / `MetricSnapshots` / `PrometheusRegistry`). For legacy `simpleclient` (`0.16.x`), use version `0.7`.

## Download
Available on [Maven Central](https://repo1.maven.org/maven2/de.m3y/prometheus/assertj/assertj-prometheus/)
(GAV: `de.m3y.prometheus.assertj:assertj-prometheus:VERSION`):
```xml
<dependency>
    <groupId>de.m3y.prometheus.assertj</groupId>
    <artifactId>assertj-prometheus</artifactId>
    <version>VERSION</version>
    <scope>test</scope>
</dependency>
```

## Entry Points

- **`PrometheusAssertions.assertThat(...)`** — Unified standalone entry point for `PrometheusRegistry`, `MetricSnapshots`, `MultiCollector`, `Collector`, all `MetricSnapshot` types, all `DataPointSnapshot` types, and `Exemplar`.
- **`BDDPrometheusAssertions.then(...)`** — BDD-style mirror of `PrometheusAssertions`.
- **`PrometheusSoftAssertions`** — Soft assertions (`assertSoftly(...)` and try-with-resources) collecting all failures across registry, snapshot, data-point, and exemplar chains.
- **`PrometheusAssertFactories`** — `InstanceOfAssertFactory` constants for use with standard `org.assertj.core.api.Assertions.assertThat(...).asInstanceOf(...)`.
- **`PrometheusRepresentation`** — Custom AssertJ `Representation` for readable Prometheus formatting.

## Examples

### Registry & Multi-Metric Assertions
```java
PrometheusRegistry registry = new PrometheusRegistry();
JvmRuntimeInfoMetric.builder().register(registry);

// Verify jvm_runtime_info (metadata name is "jvm_runtime") directly from a registry
PrometheusAssertions.assertThat(registry)
        .containsMetric("jvm_runtime")
        .doesNotContainMetric("unexpected_metric")
        .metric("jvm_runtime")
        .hasTypeOfInfo()
        .hasLabelNames("vendor", "runtime", "version")
        .hasLabels(labels(
                "runtime", System.getProperty("java.runtime.name", "unknown"),
                "vendor", System.getProperty("java.vm.vendor", "unknown"),
                "version", System.getProperty("java.runtime.version", "unknown")
        ));
```

For further examples, have a look at the [tests](src/test/java/de/m3y/prometheus/assertj/).

### Helpers
Helpers for fetching a single `MetricSnapshot`:
```java
MetricSnapshot snapshot;

// From default registry PrometheusRegistry.defaultRegistry
snapshot = MetricSnapshotUtils.getMetricSnapshot("my_metric");

// From a specific registry, MultiCollector, or MetricSnapshots
snapshot = MetricSnapshotUtils.getMetricSnapshot(registry, "my_metric");
snapshot = MetricSnapshotUtils.getMetricSnapshot(multiCollector, "my_metric");
snapshot = MetricSnapshotUtils.getMetricSnapshot(registry.scrape(), "my_metric");
```

### Labels, Partial Matching & Scoped Data-Point Assertions
Assertions support both Prometheus `Labels` (recommended, order-independent) via `labels("k1", "v1", ...)` and positional `labelValues("v1", ...)` (ordered by alphabetically sorted label names):
```java
assertThat(snapshot)
        .hasTypeOfCounter()
        .hasLabels(labels("app_name", "web", "status", "200"))
        .doesNotHaveLabels(labels("app_name", "web", "status", "500"))
        .hasAnyDataPointWithLabels(labels("app_name", "web"))
        .hasValue(labels("app_name", "web", "status", "200"), 10d)
        .hasValue(labelValues("web", "200"), 10d);
```

When asserting multiple attributes on the same labeled series, use callback-scoped `forLabels(...)` or navigational `dataPoint(...)`:
```java
assertThat(histogram.collect())
        .forLabels(labels("route", "/api"), dp -> dp
                .hasBucketBounds(0.1, 0.5, 1.0, Double.POSITIVE_INFINITY)
                .hasBucketCount(0.5, 3)
                .hasNonCumulativeBucketCount(0.5, 2)
                .hasCount(4)
                .hasSum(1.8)
                .hasLatestExemplar(e -> e.hasTraceId("trace-123")))
        .dataPoint(labels("route", "/health"))
        .hasCount(10);
```

### Counter or Gauge
```java
assertThat(snapshot)
        .hasTypeOfGauge() // For a Counter: .hasTypeOfCounter()
        .hasLabelNames("job_type", "app_name", "status")
        .hasValue(
                labels("job_type", "A", "app_name", "B", "status", "C"),
                10d
        )
        .hasValue(
                labels("job_type", "X", "app_name", "Y", "status", "Z"),
                da -> da.isCloseTo(10.0, withinPercentage(10d))
        );
```

### Summary
```java
assertThat(snapshot)
        .hasDataPointSize(1)
        .hasLabelNames("label_a")
        .hasTypeOfSummary()
        .hasQuantiles(labels("label_a", "value_a"), 0.5, 0.9)
        .hasCount(labels("label_a", "value_a"), 2)
        .hasSum(labels("label_a", "value_a"), 40)
        .hasQuantile(labels("label_a", "value_a"), 0.5, 10)
        .hasQuantile(labels("label_a", "value_a"), 0.9, 20);
```

### Classic & Native Histograms
```java
// Classic histogram
assertThat(classicSnapshot)
        .hasTypeOfHistogram()
        .hasBucketCount(labels("label_a", "value_a"), 10, 1)
        .hasBucketCount(labels("label_a", "value_a"), Double.POSITIVE_INFINITY, 2)
        .hasCount(labels("label_a", "value_a"), 2)
        .hasSum(labels("label_a", "value_a"), 40);

// Native histogram
assertThat(nativeSnapshot)
        .hasTypeOfHistogram()
        .forLabels(labels("service", "billing"), dp -> dp
                .hasNativeHistogramData()
                .hasNativeSchema(3)
                .hasNativeZeroCount(7)
                .hasNativeZeroThreshold(0.001)
                .hasNativePositiveBucketCount(2, 4));
```

### Exemplars & Timestamps
```java
assertThat(counterSnapshot)
        .hasCreatedTimestamp(labels("env", "prod"), ts -> ts.isPositive())
        .hasScrapeTimestamp(labels("env", "prod"), 1_700_000_000_000L)
        .hasExemplar(labels("env", "prod"), e -> e
                .hasValue(1.0)
                .hasTraceId("trace-123")
                .hasSpanId("span-456")
                .hasTimestamp());
```

### StateSet
```java
assertThat(snapshot)
        .hasTypeOfStateSet()
        .hasStates(labels("env", "prod"), "dark_mode", "beta")
        .hasOnlyTrueStates(labels("env", "prod"), "dark_mode")
        .hasStateTrue(labels("env", "prod"), "dark_mode")
        .hasStateFalse(labels("env", "prod"), "beta");
```

### Soft Assertions & `InstanceOfAssertFactory`
```java
// Collect all failures together
PrometheusSoftAssertions.assertSoftly(softly -> {
    softly.assertThat(registry)
            .hasSize(2)
            .metric("http_requests")
            .hasTypeOfCounter()
            .hasValue(labels("status", "200"), 42);
    softly.assertThat(gauge.collect()).hasValue(10);
});

// Narrow from standard AssertJ Assertions without import collisions
org.assertj.core.api.Assertions.assertThat(snapshot)
        .asInstanceOf(PrometheusAssertFactories.COUNTER_SNAPSHOT)
        .hasValue(42);
```

## Building
```bash
./mvnw clean verify javadoc:javadoc
```

## Requirements

* JDK 21+

## License and Copyright

Licensed under [Apache 2.0 License](LICENSE)

Copyright 2018-2026 Marcel May and project contributors.
