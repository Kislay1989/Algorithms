package algoPatterns.twoPointersPattern;

import java.util.Arrays;

/**
 * Given an array of integers and a target integer, count the number of pairs of integers in the array that have an absolute difference equal to the target.
 * Buffer Space - O(1)
 */

public class PairsWithDifference {

    public static long countPairs(int[] input, int k) {
        if (k < 0) return 0;

        int[] arr = input.clone(); // leave the caller's array unchanged
        Arrays.sort(arr);
        int n = arr.length;
        long count = 0;

        if (k == 0) {
            // every group of c equal values gives c*(c-1)/2 pairs
            long run = 0;
            for (int i = 0; i < n; i++) {
                run = (i > 0 && arr[i] == arr[i - 1]) ? run + 1 : 0;
                count += run;
            }
            return count;
        }

        int i = 0, j = 0;
        while (j < n) {
            long diff = (long) arr[j] - arr[i];
            if (diff < k) {
                j++;
            } else if (diff > k) {
                i++;
            } else {
                int a = arr[i], b = arr[j];
                long countA = 0, countB = 0;
                while (i < n && arr[i] == a) {
                    i++;
                    countA++;
                }
                while (j < n && arr[j] == b) {
                    j++;
                    countB++;
                }
                count += countA * countB;
            }
        }
        return count;
    }

}
