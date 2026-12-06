package algoPatterns.dynamicProgramming;

/**
 * Given an array prices[] of non-negative integers, representing the prices of the stocks on different days.
 * The task is to find the maximum profit possible by buying and selling the stocks on different days when at most
 * one transaction is allowed. Here one transaction means 1 buy + 1 Sell. If it is not possible to make a profit
 * then return 0.
 * <p>
 * Note: Stock must be bought before being sold.
 */

public class StockMaxProfit {
    static void main(String[] args) {
        int[] stockPrices = {7, 1, 5, 3, 6, 4};
        System.out.println("Max Profit - " + maxProfit(stockPrices));
    }

    public static int maxProfit(int[] prices) {
        int minPrice = Integer.MAX_VALUE;
        int maxProfit = 0;
        for (int price : prices) {
            if (price < minPrice) {
                minPrice = price;                      // better day to buy
            } else {
                maxProfit = Math.max(maxProfit, price - minPrice);  // sell today
            }
        }
        return maxProfit;
    }
}
