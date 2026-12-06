package algoPatterns.slidingWindowPattern;

import java.util.*;

/**
 * Given an array arr[] of integers and an integer k, your task is to find the maximum value for each contiguous subarray of size k.
 * The output should be an array of maximum values corresponding to each contiguous subarray.
 */

public class MaxOfSubArrays {

    static void main() {

    }

    static class Pair implements Comparable<Pair> {
        public int data;
        public int index;

        public Pair(int data, int index) {
            this.data = data;
            this.index = index;
        }

        @Override
        public int compareTo(Pair o) {
            return Integer.compare(o.index, this.index);
        }
    }

    public List<Integer> maxOfSubArrays(int[] arr, int k) {
        List<Integer> res = new ArrayList<>();
        if (arr == null || arr.length == 0 || k > arr.length) {
            return res;
        }


        PriorityQueue<Pair> queue = new PriorityQueue<>();
        for (int i = 0; i < k; i++) {
            Pair pair = new Pair(arr[i], i);
            queue.add(pair);
        }

        res.add(queue.peek().data);

        for (int i = k; i < arr.length; i++) {
            Pair pair = new Pair(arr[i], i);
            queue.add(pair);
            while (queue.peek().index <= i - k) {
                queue.poll();
            }

            res.add(queue.peek().data);
        }

        return res;
    }

    /**
     * The key logic here is use of Dequeue. The ith element will be inserted at end so that elements in the dequeue are in decreasing order form first.
     * This ensures that for any given array the first element will always be the largest.
     */
    public List<Integer> maxOfSubArrays2(int[] arr, int k) {
        List<Integer> res = new ArrayList<>();
        if (arr == null || arr.length == 0 || k > arr.length) {
            return res;
        }

        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < k; i++) {
            while (!dq.isEmpty() && arr[i] >= arr[dq.peekLast()]) {
                dq.pollLast();
            }
            dq.addLast(i);
        }

        for (int i = k; i < arr.length; i++) {
            res.add(arr[dq.peekFirst()]);
            while (!dq.isEmpty() && dq.peekFirst() <= i - k) {
                dq.pollFirst();
            }
            while (!dq.isEmpty() && arr[i] >= arr[dq.peekLast()]) {
                dq.pollLast();
            }
            dq.addLast(i);
        }

        res.add(arr[dq.peekFirst()]);

        return res;
    }


}
