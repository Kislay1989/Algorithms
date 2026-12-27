package algoPatterns.twoPointersPattern;

import java.util.Arrays;

/**
 * Given an array of integers and a target integer, count the number of pairs of integers in the array that have an absolute difference equal to the target.
 * Buffer Space - O(1)
 */

public class PairsWithDifference {

    public int countPairs(int[] arr, int k) {
        int n = arr.length;
        int cnt = 0;

        Arrays.sort(arr);
        int i = 0, j = 0;

        while (j < n) {
            if (arr[j] - arr[i] < k)
                j++;
            else if (arr[j] - arr[i] > k)
                i++;
            else {
                int ele1 = arr[i], ele2 = arr[j];
                int cnt1 = 0, cnt2 = 0;
                // Count frequency of first element of the pair
                while (j < n && arr[j] == ele2) {
                    j++;
                    cnt2++;
                }
                // Count frequency of second element of the pair
                while (i < n && arr[i] == ele1) {
                    i++;
                    cnt1++;
                }
                // If both the elements are same, then count of pairs = the number of ways to choose 2 elements among cnt1 elements
                if (ele1 == ele2)
                    cnt += (cnt1 * (cnt1 - 1)) / 2;
                    // If the elements are different, then count of pairs = product of the count of both elements
                else
                    cnt += (cnt1 * cnt2);
            }
        }
        return cnt;
    }

}
