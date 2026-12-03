package string_array_matrix.String;

/**
 * Given a string s, the task is to find the minimum number of characters to be inserted to convert it to a palindrome.
 * <p>
 * Examples:
 * <p>
 * Input: s = "geeks"
 * Output: 3
 * Explanation: "skgeegks" is a palindromic string, which requires 3 insertions.
 * <p>
 * Input: s= "abcd"
 * Output: 3
 * Explanation: "abcdcba" is a palindromic string.
 * <p>
 * Input: s= "aba"
 * Output: 0
 * Explanation: Given string is already a palindrome hence no insertions are required.
 */

public class MinInsertionsForPalindrome {

    public static void main(String[] args) {
        String data = "geeks";
        System.out.println(findMinInsertions(data));
    }

    static int findMinInsertions(String data) {
        int length = data.length();
        int[][] dp = new int[length][length];

        for (int len = 2; len <= length; len++) {
            for (int i = 0; i <= length - len; i++) {
                int j = i + len - 1;

                if (data.charAt(i) == data.charAt(j)) {
                    dp[i][j] = dp[i + 1][j - 1];
                } else {
                    // Insert at the beginning or at the end
                    dp[i][j] = Math.min(dp[i + 1][j], dp[i][j - 1]) + 1;
                }
            }
        }

        return dp[0][length - 1];
    }
}
