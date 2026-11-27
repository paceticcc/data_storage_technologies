public class TreeNode {
    public String name;
    public int weight;
    public TreeNode right;
    public TreeNode left;

    public TreeNode(String name, int weight, TreeNode left, TreeNode right) {
        this.name = name;
        this.weight = weight;
        this.left = left;
        this.right = right;
    }

    public TreeNode(String name, int weight) {
        this.name = name;
        this.weight = weight;
        this.left = null;
        this.right = null;
    }
}
