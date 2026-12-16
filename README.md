# AssertJ support for Prometheus Metrics

[![Maven Central](https://img.shields.io/maven-central/v/de.m3y.prometheus.assertj/assertj-prometheus.svg?style=flat-square)](https://central.sonatype.com/artifact/de.m3y.prometheus.assertj/assertj-prometheus) [![javadoc](https://javadoc.io/badge2/de.m3y.prometheus.assertj/assertj-prometheus/javadoc.svg)](https://javadoc.io/doc/de.m3y.prometheus.assertj/assertj-prometheus)

This library provides AssertJ support for [Prometheus Java Client 1.x](https://github.com/prometheus/client_java) metrics (`io.prometheus:prometheus-metrics-model`),
which simplifies testing your own (Java) exporters or applications natively exposing Prometheus metrics.

> **Note:** Version `1.x` targets Prometheus Java Client `1.x` (`MetricSnapshot` / `PrometheusRegistry`). For legacy `simpleclient` (`0.16.x`), use version `0.7`.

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

## Examples

A basic example for [JvmRuntimeInfoMetric](https://github.com/prometheus/client_java/blob/main/prometheus-metrics-instrumentation-jvm/src/main/java/io/prometheus/metrics/instrumentation/jvm/JvmRuntimeInfoMetric.java):
```java
PrometheusRegistry registry = new PrometheusRegistry();
JvmRuntimeInfoMetric.builder().register(registry);

// Verify jvm_runtime_info (metadata name is "jvm_runtime")
MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot(registry, "jvm_runtime");
assertThat(snapshot)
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

// From a specific registry
snapshot = MetricSnapshotUtils.getMetricSnapshot(registry, "my_metric");

// From a MultiCollector or MetricSnapshots
snapshot = MetricSnapshotUtils.getMetricSnapshot(multiCollector, "my_metric");
snapshot = MetricSnapshotUtils.getMetricSnapshot(registry.scrape(), "my_metric");
```

### Labels vs. Positional Label Values
Assertions support both Prometheus `Labels` (recommended, order-independent) via `MetricSnapshotAssert.labels("k1", "v1", ...)` and positional `labelValues("v1", ...)` (ordered by alphabetically sorted label names):
```java
assertThat(snapshot)
        .hasTypeOfCounter()
        .hasValue(labels("app_name", "web", "status", "200"), 10d)
        .hasValue(labelValues("web", "200"), 10d);
```

### Info
Example for `Info`:
```java
Info info = Info.builder().name("app_build_info").help("Build info")
        .labelNames("version", "vendor")
        .register();
info.setLabelValues("1.2.3", "Acme");

MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("app_build");
assertThat(snapshot)
        .hasType(MetricType.INFO)
        .hasTypeOfInfo()
        .hasDataPointSize(1)
        .hasLabels(labels("version", "1.2.3", "vendor", "Acme"));
```

### Counter or Gauge
Example for a `Counter` or `Gauge`:
```java
MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_metric");
assertThat(snapshot)
        .hasTypeOfGauge() // For a Counter: .hasTypeOfCounter()
        .hasLabelNames("job_type", "app_name", "status")
        .hasValue(
                labels("job_type", "A", "app_name", "B", "status", "C"),
                10d
        )
        .hasValue(
                labels("job_type", "X", "app_name", "Y", "status", "Z"),
                da -> da.isCloseTo(10.0, withinPercentage(10d)) // AssertJ double asserts with 10% tolerance
        );
```

### Summary
Example for a `Summary` with sum, count and quantiles:
```java
MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_summary");
assertThat(snapshot)
        .hasDataPointSize(1)
        .hasLabelNames("label_a")
        .hasTypeOfSummary() // Required for summary-specific asserts
        .hasCount(labels("label_a", "value_a"), 2)
        .hasSum(labels("label_a", "value_a"), 40)
        .hasQuantile(labels("label_a", "value_a"), 0.5, 10)
        .hasQuantile(labels("label_a", "value_a"), 0.9, 20);
```

### Histogram
Example for a `Histogram` with sum, count and cumulative classic buckets:
```java
MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("my_histogram");
assertThat(snapshot)
        .hasDataPointSize(2)
        .hasLabelNames("label_a")
        .hasTypeOfHistogram() // Required for histogram-specific asserts
        .hasCount(labels("label_a", "value_a"), 2)
        .hasSum(labels("label_a", "value_a"), 40)
        .hasBucketCount(labels("label_a", "value_a"), 10, 1)
        .hasBucketCount(labels("label_a", "value_a"), Double.POSITIVE_INFINITY, 2);
```

### StateSet
Example for a `StateSet`:
```java
MetricSnapshot snapshot = MetricSnapshotUtils.getMetricSnapshot("feature_flags");
assertThat(snapshot)
        .hasTypeOfStateSet()
        .hasStateTrue(labels("env", "prod"), "dark_mode")
        .hasStateFalse(labels("env", "prod"), "beta");
```

## Building
```bash
./mvnw clean verify
```

## Requirements

* JDK 21+

## License and Copyright

Licensed under [Apache 2.0 License](LICENSE)

Copyright 2018-2026 Marcel May and project contributors.
