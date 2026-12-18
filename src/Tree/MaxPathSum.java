package Tree;

public class MaxPathSum {

    /**
     * The maximum path sum in a binary tree is the largest sum of values along any path in the tree.
     * A path can start and end at any node in the tree, and it must contain at least one node. The path does not need to go through the root, and it can go in any direction (up or down).
     */
    public static void main(String[] args) {

        // Representation of input binary tree:
        //            10
        //           /  \
        //          2    10
        //         / \    \
        //        20  1    -25
        //                 /  \
        //                3    4

        BSTNode root = new BSTNode(10);
        root.left = new BSTNode(2);
        root.right = new BSTNode(10);
        root.left.left = new BSTNode(20);
        root.left.right = new BSTNode(1);
        root.right.right = new BSTNode(-25);
        root.right.right.left = new BSTNode(3);
        root.right.right.right = new BSTNode(4);

        System.out.println(findMaxSum(root));
    }

    // Returns the maximum sum from root to any descendant.
    public static int maxDown(BSTNode root)
    {
        if (root == null)
            return 0;

        int left = Math.max(0, maxDown(root.left));
        int right = Math.max(0, maxDown(root.right));

        return root.data + Math.max(left, right);
    }

    public static int findMaxSum(BSTNode root)
    {
        if (root == null)
            return Integer.MIN_VALUE;

        int left = Math.max(0, maxDown(root.left));
        int right = Math.max(0, maxDown(root.right));

        int throughRoot = root.data + left + right;

        return Math.max(throughRoot,
                Math.max(findMaxSum(root.left), // The sum for root node was found, now the same logic is being checked for left and right subtree
                        findMaxSum(root.right))); // and check the max path
    }

}
