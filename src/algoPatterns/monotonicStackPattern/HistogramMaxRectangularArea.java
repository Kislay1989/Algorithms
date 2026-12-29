package algoPatterns.monotonicStackPattern;

/**
 * You are given a histogram represented by an array arr[ ], where each element of the array denotes the height of the bars in the histogram. All bars have the same width of 1 unit.
 * Your task is to find the largest rectangular area possible in the given histogram, where the rectangle can be formed using a number of contiguous bars.
 * Input: arr[] = [60, 20, 50, 40, 10, 50, 60]
 * Output: 100
 * Explanation: We get the maximum area by picking bars 50 and 60. The area is computed (smallest height) * (no. of the picked bars) = 50 * 2 = 100.
 * <p>
 * The key ideas here are -
 * 1.) Use a stack and stores indices of bars in increasing height order.
 * 2.) Whenever we find a smaller bar, it means bars taller than this cannot extend further right, so we stop to calculate this area
 * <p>
 * This algorithm is based on the concept of a monotonic stack, which is a stack that maintains its elements in a specific order - increasing .
 * In this case, we will use a monotonic increasing stack to keep track of the indices of the histogram bars.
 * This is similar to next smaller element approach except that here we are iterating from left to right.
 * The iteration from left to right will continue it the height is in increasing order (and data pushed in stack), once the condition is violated,
 * indicating that for that ith element, that is the right boundary.
 */

import java.util.*;


public class HistogramMaxRectangularArea {

    public static int largestRectangleArea(int[] arr) {
        if (arr == null || arr.length == 0) {
            return 0;
        }

        Stack<Integer> stack = new Stack<>();
        int maxArea = 0;
        int n = arr.length;

        for (int currIndex = 0; currIndex <= n; currIndex++) {
            // The logic - (currIndex == n) is done so that the last index(or bar) also gets processed.
            int currentHeight = (currIndex == n) ? 0 : arr[currIndex];
            /**
             * Here, the stack is maintained in increasing order.
             * when heights[i] <= heights[stack.peek()], the bar on top can't extend to i, so its rectangle ends at i - 1, which becomes the right index
             * Now for this right index there can be multiple left indices, so we will iterate through left not via the array but via stack,
             * till we reach the scenario where either stack is empty or stack top element is smaller than the rightmost one.
             */
            while (!stack.isEmpty() && arr[stack.peek()] >= currentHeight) {
                int height = arr[stack.pop()];
                // When the stack is empty, there is no shorter bar to the left of the popped bar, all bars to left of popped bar are greater.
                // That means its rectangle can extend all the way back to index 0. For that scenario, left is set as -1.
                int left = stack.isEmpty() ? -1 : stack.peek();
                int width = currIndex - left - 1;
                int area = height * width;
                maxArea = Math.max(maxArea, area);
            }
            // It can be assumed that every bar to the left that is greater the current one has had its area calculated.
            // Those rectangles can't extend any further right, so they are finished.
            stack.push(currIndex);
        }

        return maxArea;
    }

    public static void main(String[] args) {
        //int[] arr = {60, 20, 50, 40, 10, 50, 60};
        int[] arr = {1, 2, 3, 4, 5};
        //int[] arr = {5,4,3,2,1};

        System.out.println(largestRectangleArea(arr));

        //int[] arr2 = {5, 8, 11, 14, 9};
        //System.out.println(largestRectangleArea(arr2));
    }

}
