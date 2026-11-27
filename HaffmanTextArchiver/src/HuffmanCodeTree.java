import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HuffmanCodeTree {
    TreeNode root;

    public void build(SymbolsFreqMap symbolsFreqMap) {
        ArrayList<TreeNode> nodesArray = createNodesArray(symbolsFreqMap);
        while (nodesArray.size() > 1) {
            nodesArray.sort(new TreeNodeComparator());
            TreeNode left = nodesArray.get(0);
            TreeNode right = nodesArray.get(1);
            TreeNode newNode = new TreeNode(left.name + right.name, left.weight + right.weight, left, right);
            nodesArray.remove(0);
            nodesArray.remove(0);
            nodesArray.add(newNode);
        }
        this.root = nodesArray.get(0);
    }

    public HashMap<Character, String> getCodesTable() {
        HashMap<Character, String> codesTable = new HashMap<>();
        buildCodesTable(this.root, codesTable, "");
        return codesTable;
    }

    private void buildCodesTable(TreeNode node, HashMap<Character, String> codesTable, String code) {
        if (node == null) {
            return;
        }

        if (node.left == null && node.right == null) {
            codesTable.put(node.name.charAt(0), code);
            return;
        }

        buildCodesTable(node.left, codesTable, code + "0");
        buildCodesTable(node.right, codesTable, code + "1");
    }

    private ArrayList<TreeNode> createNodesArray(SymbolsFreqMap symbolsFreqMap) {
        ArrayList<TreeNode> result = new ArrayList<>();
        for (Map.Entry<Character, Integer> symbol : symbolsFreqMap.entrySet()) {
            TreeNode node = new TreeNode("" + symbol.getKey(), symbol.getValue());
            result.add(node);
        }

        return result;
    }
}