/*
 * 245150201111047 Edgar Jason Husin
 * 245150201111049 Muhammad Fakhri Aldiansyah
 * 245150219111001 Taqiyuddin Umar
 * 245150207111100 Muhammad Alif Hisyam
 */

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class T2_ASD_TIF_E_EdgarJasonHusin {

    static class Attribute {
        String key;
        String value;

        Attribute(String key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    static class TreeNode {
        String tag;
        String id;
        List<Attribute> atribut;
        List<TreeNode> children;
        TreeNode parent;
        boolean isText;
        String textContent;

        TreeNode(String tag, String id) {
            this.tag = tag;
            this.id = id;
            this.atribut = new ArrayList<>();
            this.children = new ArrayList<>();
            this.parent = null;
            this.isText = false;
            this.textContent = null;
            if (id != null) {
                this.atribut.add(new Attribute("id", id));
            }
        }

        TreeNode(String textContent, boolean isText) {
            this.isText = true;
            this.textContent = textContent;
            this.children = new ArrayList<>();
            this.atribut = new ArrayList<>();
        }
    }

    static TreeNode root;

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        root = new TreeNode("html", "html");

        String line;
        while((line = br.readLine()) != null) {
            processCommand(line.trim());
        }
    }

    static TreeNode cariNodeId(String id) {
        return cariNodeIdHelper(root, id);
    }

    static TreeNode cariNodeIdHelper(TreeNode node, String id) {
        if(node == null || node.isText) return null;
        if(node.id != null && node.id.equals(id)) return node;

        for(TreeNode child : node.children) {
            TreeNode found = cariNodeIdHelper(child, id);
            if(found != null) return found;
        }
        return null;
    }

    static boolean idExists(String id) {
        return cariNodeId(id) != null;
    }

    static void processCommand(String command) {
        String[] parts = command.split(";");
        String operation = parts[0];

        if (operation.equals("ADD")) {
            if(parts.length >= 3 && parts[1].equals("TEXT")) {
                tambahText(parts[2], parts[3]);
            } else {
                tambahElemen(parts[1], parts[2], parts[3]);
            }
        } else if(operation.equals("DELETE")) {
            hapusElement(parts[1]);
        } else if(operation.equals("PRINT")) {
            printElement(parts[1], Integer.parseInt(parts[2]));
        } else if(operation.equals("SEARCH")) {
            cariElement(parts[1]);
        } else if(operation.equals("CHILDREN_COUNT")) {
            childrenCount(parts[1]);
        }
    }

    static List<TreeNode> selectElements(String selector) {
        List<TreeNode> result = new ArrayList<>();
        if(selector.startsWith("#")) {
            String id = selector.substring(1);
            TreeNode node = cariNodeId(id);
            if(node != null) {
                result.add(node);
            }
        } else {
            findByTag(root, selector, result);
        }
        return result;
    }

    static void findByTag(TreeNode node, String tag, List<TreeNode> result) {
        if(node.isText) return;
        if(node.tag.equals(tag)) {
            result.add(node);
        }
        for(TreeNode child : node.children) {
            findByTag(child, tag, result);
        }
    }

    static void tambahElemen(String selector, String childTag, String childId) {
        List<TreeNode> parents = selectElements(selector);

        if(parents.isEmpty()) {
            System.out.println("tidak ditemukan " + selector);
            return;
        }

        if(parents.size() == 1) {
            TreeNode parent = parents.get(0);
            if(idExists(childId)) {
                System.out.println(childId + " sudah ada");
            } else {
                TreeNode child = new TreeNode(childTag, childId);
                child.parent = parent;
                parent.children.add(child);
                System.out.println("tambah <" + childTag + " id=\"" + childId + "\"> pada " + parent.id);
            }
        } else {
            List<TreeNode> sortedParents = new ArrayList<>(parents);
            sortedParents.sort(Comparator.comparing(n -> n.id));

            int counter = 1;
            for(TreeNode parent : sortedParents) {
                String newId = childId + counter;
                if(idExists(newId)) {
                    System.out.println(newId + " sudah ada");
                } else {
                    TreeNode child = new TreeNode(childTag, newId);
                    child.parent = parent;
                    parent.children.add(child);
                    System.out.println("tambah <" + childTag + " id=\"" + newId + "\"> pada " + parent.id);
                }
                counter++;
            }
        }
    }

    static void tambahText(String selector, String text) {
        List<TreeNode> parents = selectElements(selector);

        if(parents.isEmpty()) {
            System.out.println("tidak ditemukan " + selector);
            return;
        }

        List<TreeNode> sortedParents = new ArrayList<>(parents);
        sortedParents.sort(Comparator.comparing(n -> n.id));

        for(TreeNode parent : sortedParents) {
            TreeNode textNode = new TreeNode(text, true);
            textNode.parent = parent;
            parent.children.add(textNode);
            System.out.println("tambah teks \"" + text + "\" pada " + parent.id);
        }
    }

    static void hapusElement(String selector) {
        List<TreeNode> elements = selectElements(selector);

        if(elements.isEmpty()) {
            System.out.println("tidak ditemukan " + selector);
            return;
        }

        for(TreeNode node : elements) {
            if (node == root) continue;
            deletePostOrder(node);
        }
    }

    static void deletePostOrder(TreeNode node) {
        for(TreeNode child : new ArrayList<>(node.children)) {
            deletePostOrder(child);
        }

        if(!node.isText) {
            System.out.println("hapus " + node.id);
        }

        if(node.parent != null) {
            node.parent.children.remove(node);
        }
    }

    static void printElement(String selector, int maxDepth) {
        List<TreeNode> elements = selectElements(selector);

        if(elements.isEmpty()) {
            System.out.println("tidak ditemukan " + selector);
            return;
        }

        List<TreeNode> sortedElements = new ArrayList<>(elements);
        sortedElements.sort(Comparator.comparing(n -> n.id));

        for(TreeNode node : sortedElements) {
            printNode(node, 0, maxDepth);
        }
    }

    static void printNode(TreeNode node, int depth, int maxDepth) {
        if(node.isText) {
            printIndent(depth);
            System.out.println(node.textContent);
            return;
        }

        printIndent(depth);
        System.out.print("<" + node.tag);
        for(Attribute attr : node.atribut) {
            System.out.print(" " + attr.key + "=\"" + attr.value + "\"");
        }

        boolean hasOnlyOneTextChild = node.children.size() == 1 && node.children.get(0).isText;

        if(hasOnlyOneTextChild) {
            System.out.print(">");
            System.out.print(node.children.get(0).textContent);
            System.out.println("</" + node.tag + ">");
        } else {
            System.out.println(">");

            if(depth >= maxDepth) {
                printIndent(depth);
                System.out.println("</" + node.tag + ">");
                return;
            }

            if(node.children.isEmpty()) {
                printIndent(depth);
                System.out.println("</" + node.tag + ">");
            } else {
                for(TreeNode child : node.children) {
                    printNode(child, depth + 1, maxDepth);
                }
                printIndent(depth);
                System.out.println("</" + node.tag + ">");
            }
        }
    }

    static void printIndent(int depth) {
        for(int i = 0; i < depth; i++) {
            System.out.print("---");
        }
    }

    static void cariElement(String selector) {
        List<TreeNode> elements = selectElements(selector);

        if(elements.isEmpty()) {
            System.out.println("tidak ditemukan " + selector);
            return;
        }

        for(TreeNode node : elements) {
            List<TreeNode> path = new ArrayList<>();
            TreeNode current = node;
            while(current != null) {
                path.add(0, current);
                current = current.parent;
            }

            printPath(path, 0);
        }
    }

    static void printPath(List<TreeNode> path, int index) {
        if(index >= path.size()) return;

        TreeNode node = path.get(index);
        printIndent(index);
        System.out.print("<" + node.tag);
        for(Attribute attr : node.atribut) {
            System.out.print(" " + attr.key + "=\"" + attr.value + "\"");
        }
        System.out.println(">");

        if(index < path.size() - 1) {
            printPath(path, index + 1);
        }

        printIndent(index);
        System.out.println("</" + node.tag + ">");
    }

    static void childrenCount(String selector) {
        List<TreeNode> elements = selectElements(selector);

        if(elements.isEmpty()) {
            System.out.println("tidak ditemukan " + selector);
            return;
        }

        for(TreeNode node : elements) {
            int count = countChildren(node);
            System.out.println(count);
        }
    }

    static int countChildren(TreeNode node) {
        if(node.isText) return 0;

        int count = 0;
        for(TreeNode child : node.children) {
            if (!child.isText) {
                count++;
                count += countChildren(child);
            }
        }
        return count;
    }
}
