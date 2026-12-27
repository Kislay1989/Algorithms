package algoPatterns.slidingWindowPattern;

import java.util.HashMap;
import java.util.Map;

public class MinWindow {

    /**
     * Returns the smallest substring of s that contains every character of t,
     * including duplicates. Returns "" if there is no such substring. If several
     * are equally small, the leftmost one is returned.
     *
     * Time: O(n + m), where n is the length of s and m is the length of t.
     * Space: O(number of distinct characters in t).
     */
    public String minWindow(String s, String t) {
        if (s == null || t == null || t.isEmpty() || s.length() < t.length()) {
            return "";
        }

        // How many of each character the window still needs.
        // A negative value means the window has more than required.
        Map<Character, Integer> dataMap = new HashMap<>();
        for (char c : t.toCharArray()) {
            dataMap.merge(c, 1, Integer::sum);
        }

        int missing = t.length();
        int left = 0;
        int bestStart = 0;
        int minLength = Integer.MAX_VALUE;

        for (int right = 0; right < s.length(); right++) {
            char in = s.charAt(right);
            if (dataMap.containsKey(in)) {
                if (dataMap.get(in) > 0) {
                    missing--;
                }
                dataMap.merge(in, -1, Integer::sum);
            }

            // Shrink from the left while the window still has everything.
            while (missing == 0) {
                if (right - left + 1 < minLength) {
                    minLength = right - left + 1;
                    bestStart = left;
                }

                char out = s.charAt(left);
                if (dataMap.containsKey(out)) {
                    dataMap.merge(out, 1, Integer::sum);
                    if (dataMap.get(out) > 0) {
                        missing++;
                    }
                }
                left++;
            }
        }

        return minLength == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + minLength);
    }

    public static void main(String[] args) {
        MinWindow solution = new MinWindow();

        System.out.println(solution.minWindow("ADOBECODEBANC", "ABC")); // BANC
        System.out.println(solution.minWindow("a", "a"));               // a
        System.out.println(solution.minWindow("a", "aa"));              // (empty)
    }
}
