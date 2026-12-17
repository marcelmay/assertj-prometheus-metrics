package de.m3y.prometheus.assertj;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class StringUtilsTest {
    @Test
    void testSimilar() {
        String[] candidates = StringUtils.similar("foo",
                new String[]{"afoo", "foobar", "abcfooefg", "afooba", "afoob"},
                3);
        // Distance 1: afoo; Distance 2: afoob; Distance 3 (tie broken alphabetically): afooba before foobar
        assertThat(candidates).containsExactly("afoo", "afoob", "afooba");

        // N larger than max values
        candidates = StringUtils.similar("foo",
                new String[]{"afoo", "foobar", "abcfooefg", "afooba", "afoob"},
                10);
        assertThat(candidates).containsExactly("afoo", "afoob", "afooba", "foobar", "abcfooefg");

        // Deterministic alphabetical tie-breaking on equal distance
        candidates = StringUtils.similar("cat",
                new String[]{"hat", "bat", "mat"},
                3);
        assertThat(candidates).containsExactly("bat", "hat", "mat");

        // N == 0 and empty options
        assertThat(StringUtils.similar("foo", new String[]{"afoo"}, 0)).isEmpty();
        assertThat(StringUtils.similar("foo", new String[0], 5)).isEmpty();
    }

    @Test
    void testLevenshteinDistance() {
        assertThat(StringUtils.levenshteinDistance("", "")).isZero();
        assertThat(StringUtils.levenshteinDistance("", "abc")).isEqualTo(3);
        assertThat(StringUtils.levenshteinDistance("abc", "")).isEqualTo(3);
        assertThat(StringUtils.levenshteinDistance("abc", "abc")).isZero();
        assertThat(StringUtils.levenshteinDistance("kitten", "sitting")).isEqualTo(3);
        assertThat(StringUtils.levenshteinDistance("sitting", "kitten")).isEqualTo(3);
    }

    @Test
    void testSimilarValidation() {
        assertThatNullPointerException()
                .isThrownBy(() -> StringUtils.similar(null, new String[]{"a"}, 1));
        assertThatNullPointerException()
                .isThrownBy(() -> StringUtils.similar("a", null, 1));
        assertThatNullPointerException()
                .isThrownBy(() -> StringUtils.similar("a", new String[]{null}, 1));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> StringUtils.similar("a", new String[]{"b"}, -1));
    }
}
