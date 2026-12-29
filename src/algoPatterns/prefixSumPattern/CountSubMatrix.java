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
            for (int leftCol = 0; leftCol <= colLen - size; leftCol++) {
                int rightCol = leftCol + size - 1;
                int sum = 0;

                for (int row = 0; row < size - 1; row++) {
                    sum += rowPrefix[row][rightCol] - (leftCol > 0 ? rowPrefix[row][leftCol - 1] : 0);
                }

                // This loop is for sliding the square down the rows
                for (int bottomRow = size - 1; bottomRow < rowLen; bottomRow++) {
                    sum += rowPrefix[bottomRow][rightCol] - (leftCol > 0 ? rowPrefix[bottomRow][leftCol - 1] : 0);

                    if (sum == x) {
                        res++;
                    }

                    int topRow = bottomRow - size + 1;
                    sum -= rowPrefix[topRow][rightCol] - (leftCol > 0 ? rowPrefix[topRow][leftCol - 1] : 0);
                }
            }
        }

        return res;
    }
}
