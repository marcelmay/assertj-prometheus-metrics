package de.m3y.prometheus.assertj;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

/**
 * String helper such as for finding similar/the closest matching strings.
 */
final class StringUtils {
    private static final Comparator<ScoredOption> BY_DISTANCE_THEN_CONTENT =
            Comparator.comparingInt(ScoredOption::distance).thenComparing(ScoredOption::content);

    private StringUtils() {
        // No instantiation
    }

    private record ScoredOption(String content, int distance) {
    }

    /**
     * Finds the top N similar options for a given reference.
     *
     * @param reference the reference value.
     * @param options   the available options.
     * @param n         limit the result to at most n option values (must be {@code >= 0}).
     * @return the top n closest matching options.
     */
    static String[] similar(String reference, String[] options, int n) {
        Objects.requireNonNull(reference, "reference must not be null");
        Objects.requireNonNull(options, "options must not be null");
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative: " + n);
        }
        ScoredOption[] values = new ScoredOption[options.length];
        for (int i = 0; i < values.length; i++) {
            String option = Objects.requireNonNull(options[i], "options must not contain null elements");
            values[i] = new ScoredOption(option, levenshteinDistance(reference, option));
        }
        Arrays.sort(values, BY_DISTANCE_THEN_CONTENT);
        String[] candidates = new String[Math.min(options.length, n)];
        for (int i = 0; i < candidates.length; i++) {
            candidates[i] = values[i].content();
        }
        return candidates;
    }

    static int levenshteinDistance(String left, String right) {
        if (left.length() < right.length()) {
            String tmp = left;
            left = right;
            right = tmp;
        }
        int n = left.length();
        int m = right.length();
        if (m == 0) {
            return n;
        }
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        for (int j = 0; j <= m; j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            char c1 = left.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = (c1 == right.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[m];
    }
}
