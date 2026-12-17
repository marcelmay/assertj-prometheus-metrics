package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.Exemplar;
import org.jspecify.annotations.Nullable;

/**
 * AssertJ support for Prometheus {@link Exemplar}.
 *
 * @see PrometheusAssertions#assertThat(Exemplar)
 */
public class ExemplarAssert extends AbstractExemplarAssert<ExemplarAssert, Exemplar> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual the exemplar.
     */
    public ExemplarAssert(@Nullable Exemplar actual) {
        super(actual, ExemplarAssert.class);
    }

    /**
     * Creates a new assertion for the given {@link Exemplar}.
     *
     * @param actual the exemplar.
     * @return new assertion instance.
     */
    public static ExemplarAssert assertThat(@Nullable Exemplar actual) {
        return new ExemplarAssert(actual);
    }
}
