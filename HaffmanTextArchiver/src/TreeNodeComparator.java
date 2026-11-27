import java.util.Comparator;

public class TreeNodeComparator implements Comparator<TreeNode> {
    public int compare(TreeNode a, TreeNode b) {
        return Integer.compare(a.weight, b.weight);
    }
}
