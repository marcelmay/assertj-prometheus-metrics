package de.m3y.prometheus.assertj;

import io.prometheus.metrics.model.snapshots.StateSetSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Base AssertJ assertion for {@link StateSetSnapshot.StateSetDataPointSnapshot}.
 *
 * @param <SELF>   the self type for fluent chaining.
 * @param <ACTUAL> the {@link StateSetSnapshot.StateSetDataPointSnapshot} type.
 * @see StateSetDataPointSnapshotAssert
 */
public abstract class AbstractStateSetDataPointSnapshotAssert<
        SELF extends AbstractStateSetDataPointSnapshotAssert<SELF, ACTUAL>,
        ACTUAL extends StateSetSnapshot.StateSetDataPointSnapshot>
        extends AbstractDataPointSnapshotAssert<SELF, ACTUAL> {

    /**
     * Creates a new assertion instance.
     *
     * @param actual   the state set data point snapshot.
     * @param selfType the concrete assertion class.
     */
    protected AbstractStateSetDataPointSnapshotAssert(
            @Nullable ACTUAL actual,
            Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Verifies the boolean value of {@code stateName}.
     *
     * @param stateName     the state name.
     * @param expectedValue the expected boolean state.
     * @return {@code this} assertion object.
     */
    public SELF hasState(String stateName, boolean expectedValue) {
        Objects.requireNonNull(stateName, "stateName must not be null");
        isNotNull();
        for (int i = 0; i < actual.size(); i++) {
            if (actual.getName(i).equals(stateName)) {
                boolean actualValue = actual.isTrue(i);
                if (actualValue != expectedValue) {
                    failWithMessage("Expected state <%s> for %s to be <%s> but was <%s>",
                            stateName, targetDescription(), expectedValue, actualValue);
                }
                return myself;
            }
        }
        failWithMessage("Expected state <%s> for %s, but state was not found in data point:\n%s",
                stateName, targetDescription(), PrometheusRepresentation.formatDataPoint(targetPrefix(), actual));
        return myself;
    }

    /**
     * Verifies that {@code stateName} is {@code true}.
     *
     * @param stateName the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateTrue(String stateName) {
        return hasState(stateName, true);
    }

    /**
     * Verifies that {@code stateName} is {@code false}.
     *
     * @param stateName the state name.
     * @return {@code this} assertion object.
     */
    public SELF hasStateFalse(String stateName) {
        return hasState(stateName, false);
    }

    /**
     * Verifies that this data point defines exactly the given state names (order-independent).
     *
     * @param expectedStates the expected state names.
     * @return {@code this} assertion object.
     */
    public SELF hasStates(String... expectedStates) {
        Objects.requireNonNull(expectedStates, "expectedStates must not be null");
        isNotNull();
        List<String> actualStates = new ArrayList<>(actual.size());
        for (int i = 0; i < actual.size(); i++) {
            actualStates.add(actual.getName(i));
        }
        try {
            org.assertj.core.api.Assertions.assertThat(actualStates)
                    .withRepresentation(info.representation())
                    .containsExactlyInAnyOrder(expectedStates);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected state names for %s: %s", targetDescription(), ae.getMessage());
        }
        return myself;
    }

    /**
     * Verifies that exactly the given states are {@code true} and all other states are {@code false}
     * (order-independent).
     *
     * @param expectedTrueStates the expected {@code true} state names (empty to assert all states are {@code false}).
     * @return {@code this} assertion object.
     */
    public SELF hasOnlyTrueStates(String... expectedTrueStates) {
        Objects.requireNonNull(expectedTrueStates, "expectedTrueStates must not be null");
        isNotNull();
        List<String> actualTrueStates = new ArrayList<>();
        for (int i = 0; i < actual.size(); i++) {
            if (actual.isTrue(i)) {
                actualTrueStates.add(actual.getName(i));
            }
        }
        try {
            org.assertj.core.api.Assertions.assertThat(actualTrueStates)
                    .withRepresentation(info.representation())
                    .containsExactlyInAnyOrder(expectedTrueStates);
        } catch (AssertionError ae) {
            failWithMessage("Unexpected true states for %s: %s", targetDescription(), ae.getMessage());
        }
        return myself;
    }
}
