package de.m3y.prometheus.assertj;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

public class StringUtilsTest {
    @Test
    public void testSimilar() {
        String[] candidates = StringUtils.similar("foo",
                new String[]{"afoo", "foobar", "abcfooefg", "afooba", "afoob"},
                3);
        assertThat(candidates).containsExactly("afoo", "afoob", "foobar");

        // N larger than max values
        candidates = StringUtils.similar("foo",
                new String[]{"afoo", "foobar", "abcfooefg", "afooba", "afoob"},
                10);
        assertThat(candidates).containsExactly("afoo", "afoob", "foobar", "afooba", "abcfooefg");

        // N == 0 and empty options
        assertThat(StringUtils.similar("foo", new String[]{"afoo"}, 0)).isEmpty();
        assertThat(StringUtils.similar("foo", new String[0], 5)).isEmpty();
    }

    @Test
    public void testLevenshteinDistance() {
        assertThat(StringUtils.levenshteinDistance("", "")).isZero();
        assertThat(StringUtils.levenshteinDistance("", "abc")).isEqualTo(3);
        assertThat(StringUtils.levenshteinDistance("abc", "")).isEqualTo(3);
        assertThat(StringUtils.levenshteinDistance("abc", "abc")).isZero();
        assertThat(StringUtils.levenshteinDistance("kitten", "sitting")).isEqualTo(3);
    }

    @Test
    public void testSimilarValidation() {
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
