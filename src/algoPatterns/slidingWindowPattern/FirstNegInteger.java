package algoPatterns.slidingWindowPattern;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Given an array arr[] and a positive integer k, find the first negative integer for each window(contiguous subarray) of size k.
 * If a window does not contain a negative, then print 0 for that window.
 */

public class FirstNegInteger {

    static List<Integer> firstNegativeInt(int[] arr, int k) {
        int n = arr.length;
        Deque<Integer> neg = new ArrayDeque<>();   // indices of negatives in the window
        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (arr[i] < 0) {
                neg.addLast(i);
            }
            // front index has slid out of the window [i-k+1, i]
            if (!neg.isEmpty() && neg.peekFirst() <= i - k) {
                neg.pollFirst();
            }
            // a full window ends at i
            if (i >= k - 1) {
                result.add(neg.isEmpty() ? 0 : arr[neg.peekFirst()]);
            }
        }
        return result;
    }

    public static List<Integer> firstNegInt(int[] arr,
                                            int k) {
        Deque<Integer> dq = new ArrayDeque<>();
        List<Integer> res = new ArrayList<>();
        int n = arr.length;

        // Process the first window of size k
        for (int i = 0; i < k; i++) {
            if (arr[i] < 0) {
                dq.addLast(i);
            }
        }

        // Process rest of the elements, i.e.,
        // from arr[k] to arr[n-1]
        for (int i = k; i < n; i++) {
            if (!dq.isEmpty()) {
                res.add(arr[dq.peekFirst()]);
            } else {
                res.add(0);
            }
            // Remove the elements which are out of
            // this window
            while (!dq.isEmpty()
                    && dq.peekFirst() <= i - k) {
                dq.removeFirst();
            }
            // Add the current element if it is negative
            if (arr[i] < 0) {
                dq.addLast(i);
            }
        }

        // For the last window, process it separately
        if (!dq.isEmpty()) {
            res.add(arr[dq.peekFirst()]);
        } else {
            res.add(0);
        }

        return res;
    }

}
