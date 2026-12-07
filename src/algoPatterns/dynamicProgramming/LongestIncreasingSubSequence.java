package algoPatterns.dynamicProgramming;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *  A subsequence does not have to be continuous (contiguous). 
 * You can skip elements as long as the remaining items stay in their original relative order.
 */

public class LongestIncreasingSubSequence {

    public static void main(String[] args) {
        int[] arr = {10, 6, 3, 7, 8, 12};
        //System.out.println(longestIncreasingSubSequenceBottomUp(arr));
        System.out.println(lengthOfLIS(arr));

        //int[] arr2 = {3, 10, 2, 1, 20};
        //System.out.println(longestIncreasingSubSequenceBottomUp(arr2));

        //int[] arr3 = {10, 46, 42, 34, 36, 9, 41};
        //System.out.println(longestIncreasingSubSequenceBottomUp(arr3));


    }

    /*public static int longestIncreasingSubSequenceTopDown(int[] arr) {
        int max = 1;
        int length = arr.length;
        if (length == 0) {
            return 0;
        }

        for (int i = 1; i < length; i++) {
            max = Math.max(max, lisSubSequenceTopDown(arr, i));
        }

        return max;
    }

    private static int lisSubSequenceTopDown(int[] arr, int index) {
        // base condition
        if (index == 0) {
            return 1;
        }

        for (int prev = 0; prev < index; prev++) {
            if (arr[index] > arr[prev]) {
                return 1 + lisSubSequenceTopDown(arr, prev);
            }
        }
    }*/


    public static int longestIncreasingSubSequenceBottomUp(int[] arr) {
        int max = 1;
        int length = arr.length;
        if (length == 0)
            return 0;

        int[] lis = new int[length];

        Arrays.fill(lis, 1);

        for (int i = 1; i < length; i++) {
            for (int prev = 0; prev < i; prev++) {
                // The key logic is that if the current element (arr[i]) is greater than the element on the left (arr[prev]),
                // then it is a case of increasing subsequence. Here as part of Dynamic Programming, we are relying on the previous state (list[prev]).
                // So State[curr] = state[prev] + 1.
                if (arr[i] > arr[prev]) {
                    lis[i] = Math.max(lis[i], lis[prev] + 1);
                    max = Math.max(max, lis[i]);
                }
            }
        }

        return max;
    }

    public static int lengthOfLIS(int[] arr) {
        List<Integer> tails = new ArrayList<>();

        for (int x : arr) {
            int idx = Collections.binarySearch(tails, x);
            if (idx < 0) {
                // To recover insertionPoint when idx < 0
                idx = -(idx + 1); // Insertion point where tails.get(idx) > x
            }

            //
            // Note: if idx >= 0 (duplicate x), replacing at idx keeps strictly increasing order
            if (idx == tails.size()) {
                tails.add(x);
            } else {
                tails.set(idx, x);
            }
        }

        return tails.size();
    }
}
