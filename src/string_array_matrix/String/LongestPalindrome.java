package string_array_matrix.String;

/**
 * Given a string s, return the longest palindromic substring in s. If there are multiple answers, return the one that appears first in the given string s.
 * <p>
 * Input: s = "forgeeksskeegfor"
 * Output: geeksskeeg
 * Explanation: There are several possible palindromic substrings like "kssk", "ss", "eeksskee" etc. But the substring "geeksskeeg" is the longest among all.
 * <p>
 * Input: s = "abacac"
 * Output: aba
 * Explanation: The palindromic substrings "aba", "aca" and "cac" all have the same length. Since "aba" appears first, it is the answer.
 *
 */

public class LongestPalindrome {

    public static void main(String[] args) {
        String data = "jggdhfe";
        System.out.println("Output - " + getLongestPal(data));
    }

    public static String getLongestPal(String s) {
        int length = s.length();
        boolean[][] dp = new boolean[length][length];

        // dp[i][j] if the substring  from [i to j]
        // is a palindrome or not

        int start = 0, maxLen = 1;

        // all substrings of length 1 are palindromes
        for (int i = 0; i < length; ++i) {
            dp[i][i] = true;
        }

        // check for substrings of length 2
        for (int i = 0; i < length - 1; ++i) {
            if (s.charAt(i) == s.charAt(i + 1)) {
                dp[i][i + 1] = true;

                if (maxLen == 1) {
                    start = i;
                    maxLen = 2;
                }
            }
        }

        // check for substrings of length 3 and more
        for (int len = 3; len <= length; ++len) {
            for (int i = 0; i <= length - len; ++i) {
                int j = i + len - 1;

                // if s[i] == s[j] then check for
                //  i [i+1  --- j-1] j
                if (s.charAt(i) == s.charAt(j) && dp[i + 1][j - 1]) {
                    dp[i][j] = true;

                    if (len > maxLen) {
                        start = i;
                        maxLen = len;
                    }
                }
            }
        }

        return s.substring(start, start + maxLen);
    }
}
