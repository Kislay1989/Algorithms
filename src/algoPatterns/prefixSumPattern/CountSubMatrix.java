package algoPatterns.prefixSumPattern;

/**
 * Given a matrix of integers and an integer x, count the number of square sub-matrices that have a sum equals to x.
 */

public class CountSubMatrix {

    public static void main(String[] args) {
        int x = 10;
        int[][] matrix = {
                {2, 4, 7, 8, 10},
                {3, 1, 1, 1, 1},
                {9, 11, 1, 2, 1},
                {12, -17, 1, 1, 1}
        };

        System.out.println(countSquare(matrix, x));

        //System.out.println(countSquaresWithSumX(matrix, x)); // Output: 3
    }

     public static int countSquares(int[][] matrix, long x) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
            return 0;
        }
        int n = matrix.length;
        int m = matrix[0].length;

        /* Build prefix sums with a padding row/column of zeros.
        For each prefix[i, j] = store the sum of the one rectangle from the top-left corner down to matrix[i-1][j-1].
        Here , the operation, - prefix[i - 1][j - 1] is done as the top-left block gets added twice, 
        so one copy has to be removed. This is inclusion–exclusion.
        */
        long[][] prefix = new long[n + 1][m + 1];
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                prefix[i][j] = matrix[i - 1][j - 1]
                        + prefix[i - 1][j]
                        + prefix[i][j - 1]
                        - prefix[i - 1][j - 1];
            }
        }

        int count = 0;
        /* (i, j) is the bottom-right corner in prefix coordinates.
        Here in the operation, we add prefix[i - k][j - k] to prefix[i][j] as after -prefix[i - k][j] and -prefix[i][j - k],
        the top-left block gets removed twice.
        */
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                int maxSize = Math.min(i, j);
                for (int k = 1; k <= maxSize; k++) {
                    long sum = prefix[i][j]
                            - prefix[i - k][j]
                            - prefix[i][j - k]
                            + prefix[i - k][j - k];
                    if (sum == x) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static int countSquaresWithSumX(int[][] matrix, int x) {
        int rows = matrix.length;
        int cols = matrix[0].length;

        // Step 1: Build 2D prefix sum
        int[][] prefix = new int[rows + 1][cols + 1];

        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= cols; j++) {
                prefix[i][j] = matrix[i - 1][j - 1]
                        + prefix[i - 1][j]
                        + prefix[i][j - 1]
                        - prefix[i - 1][j - 1];
            }
        }

        int count = 0;

        // Step 2: Try all square sizes
        int maxSize = Math.min(rows, cols);

        for (int size = 1; size <= maxSize; size++) {
            for (int i = 0; i + size <= rows; i++) {
                for (int j = 0; j + size <= cols; j++) {
                    int r1 = i;
                    int c1 = j;
                    int r2 = i + size - 1;
                    int c2 = j + size - 1;

                    int sum = getSquareSum(prefix, r1, c1, r2, c2);

                    if (sum == x) {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    private static int getSquareSum(int[][] prefix, int r1, int c1, int r2, int c2) {
        return prefix[r2 + 1][c2 + 1]
                - prefix[r1][c2 + 1]
                - prefix[r2 + 1][c1]
                + prefix[r1][c1];
    }

    public static int countSquare(int[][] mat, int x) {
        int res = 0;
        int rowLen = mat.length;
        int colLen = mat[0].length;

        // Compute row-wise prefix sum
        int[][] rowPrefix = new int[rowLen][colLen];
        for (int i = 0; i < rowLen; i++) {
            rowPrefix[i][0] = mat[i][0];
            for (int j = 1; j < colLen; j++) {
                rowPrefix[i][j] = rowPrefix[i][j - 1] + mat[i][j];
            }
        }

        int maxSize = Math.min(rowLen, colLen);

        // Try each possible square size
        for (int size = 1; size <= maxSize; size++) {
            for (int rowIndex = 0; rowIndex <= colLen - size; rowIndex++) {
                int colIndex = rowIndex + size - 1;
                int sum = 0;

                for (int row = 0; row < size - 1; row++) {
                    sum += rowPrefix[row][colIndex] - (rowIndex > 0 ? rowPrefix[row][rowIndex - 1] : 0);
                }

                // This loop is for sliding the square down the rows
                for (int row = size - 1; row < rowLen; row++) {
                    sum += rowPrefix[row][colIndex] - (rowIndex > 0 ? rowPrefix[row][rowIndex - 1] : 0);

                    if (sum == x) {
                        res++;
                    }

                    sum -= rowPrefix[row - size + 1][colIndex] - (rowIndex > 0 ? rowPrefix[row - size + 1][rowIndex - 1] : 0);
                }
            }
        }

        return res;
    }
}
