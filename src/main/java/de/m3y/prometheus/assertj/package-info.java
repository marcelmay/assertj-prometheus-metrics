/**
 * AssertJ assertions for Prometheus Java Client 1.x ({@code io.prometheus:prometheus-metrics-model}).
 * <p>
 * Main entry points:
 * <ul>
 *     <li>{@link de.m3y.prometheus.assertj.PrometheusAssertions} — unified fluent assertions</li>
 *     <li>{@link de.m3y.prometheus.assertj.BDDPrometheusAssertions} — BDD-style {@code then(...)} assertions</li>
 *     <li>{@link de.m3y.prometheus.assertj.PrometheusSoftAssertions} — soft assertions collecting all failures</li>
 *     <li>{@link de.m3y.prometheus.assertj.PrometheusAssertFactories} — {@code InstanceOfAssertFactory} constants</li>
 *     <li>{@link de.m3y.prometheus.assertj.MetricSnapshotAssert} — direct {@code MetricSnapshot} entry point</li>
 * </ul>
 */
@NullMarked
package de.m3y.prometheus.assertj;

import org.jspecify.annotations.NullMarked;
