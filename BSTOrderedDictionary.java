import java.util.ArrayList;

public class BSTOrderedDictionary implements BSTOrderedDictionaryADT {

    private BSTNode root;
    private int numInternalNodes;

    public BSTOrderedDictionary() {
        // start with a single leaf as the root
        root = new BSTNode();
        numInternalNodes = 0;
    }

    public BSTNode getRoot() {
        return root;
    }

    public int getNumInternalNodes() {
        return numInternalNodes;
    }

    // make keys case-insensitive
    private String normKey(String key) {
        if (key == null) return null;
        return key.toLowerCase();
    }

    // search for a node with the given key (internal node only)
    private BSTNode find(BSTNode r, String key) {
        key = normKey(key);
        BSTNode current = r;

        while (current != null && !current.isLeaf()) {
            int cmp = key.compareTo(current.getData().getName());
            if (cmp == 0) {
                return current;
            } else if (cmp < 0) {
                current = current.getLeftChild();
            } else {
                current = current.getRightChild();
            }
        }
        return null;
    }

    // leftmost internal node in subtree
    private BSTNode leftmost(BSTNode r) {
        if (r == null || r.isLeaf()) return null;
        BSTNode current = r;
        while (!current.getLeftChild().isLeaf()) {
            current = current.getLeftChild();
        }
        return current;
    }

    // rightmost internal node in subtree
    private BSTNode rightmost(BSTNode r) {
        if (r == null || r.isLeaf()) return null;
        BSTNode current = r;
        while (!current.getRightChild().isLeaf()) {
            current = current.getRightChild();
        }
        return current;
    }

    // delete node p from the tree (only structure; counter handled outside)
    private void deleteNode(BSTNode p) {
        if (p == null || p.isLeaf()) return;

        BSTNode left = p.getLeftChild();
        BSTNode right = p.getRightChild();

        boolean leftInternal = (left != null && !left.isLeaf());
        boolean rightInternal = (right != null && !right.isLeaf());

        // case: two internal children -> copy successor data then delete successor
        if (leftInternal && rightInternal) {
            BSTNode succ = leftmost(right);
            Data succData = succ.getData();
            p.setData(succData);
            deleteNodeSingleOrLeaf(succ);
        } else {
            // otherwise, at most one internal child
            deleteNodeSingleOrLeaf(p);
        }
    }

    // node has 0 or 1 internal child
    private void deleteNodeSingleOrLeaf(BSTNode p) {
        BSTNode parent = p.getParent();
        BSTNode left = p.getLeftChild();
        BSTNode right = p.getRightChild();

        boolean leftInternal = (left != null && !left.isLeaf());
        boolean rightInternal = (right != null && !right.isLeaf());

        // only one internal node in the tree
        if (p == root && !leftInternal && !rightInternal) {
            root.setData(null);
            root.setLeftChild(null);
            root.setRightChild(null);
            root.setParent(null);
            return;
        }

        // one internal child -> link child to parent
        if (leftInternal ^ rightInternal) {
            BSTNode child = leftInternal ? left : right;
            if (p == root) {
                root = child;
                root.setParent(null);
            } else {
                if (parent.getLeftChild() == p) {
                    parent.setLeftChild(child);
                } else {
                    parent.setRightChild(child);
                }
                child.setParent(parent);
            }
            return;
        }

        // no internal children -> replace p with one of its leaf children
        if (parent != null) {
            BSTNode leaf = left; // both are leaves; choose left
            leaf.setParent(parent);
            if (parent.getLeftChild() == p) {
                parent.setLeftChild(leaf);
            } else {
                parent.setRightChild(leaf);
            }
        }
    }

    // --------------- public ADT methods ----------------

    public ArrayList<MultimediaItem> get(BSTNode r, String key) {
        BSTNode node = find(r, key);
        if (node == null) return null;
        return node.getData().getMedia();
    }

    public void put(BSTNode r, String key, String content, int type) {
        key = normKey(key);
        MultimediaItem item = new MultimediaItem(content, type);

        // empty tree: root is a leaf
        if (numInternalNodes == 0 && root.isLeaf()) {
            Data data = new Data(key);
            data.add(item);
            root.setData(data);

            BSTNode leftLeaf = new BSTNode(root, null, null, null);
            BSTNode rightLeaf = new BSTNode(root, null, null, null);
            root.setLeftChild(leftLeaf);
            root.setRightChild(rightLeaf);

            numInternalNodes++;
            return;
        }

        // walk down until we hit a leaf
        BSTNode current = r;
        while (!current.isLeaf()) {
            int cmp = key.compareTo(current.getData().getName());
            if (cmp == 0) {
                // key already exists -> just append item
                current.getData().add(item);
                return;
            } else if (cmp < 0) {
                current = current.getLeftChild();
            } else {
                current = current.getRightChild();
            }
        }

        // current is the leaf where this key should go
        Data data = new Data(key);
        data.add(item);
        current.setData(data);

        BSTNode leftLeaf = new BSTNode(current, null, null, null);
        BSTNode rightLeaf = new BSTNode(current, null, null, null);
        current.setLeftChild(leftLeaf);
        current.setRightChild(rightLeaf);

        numInternalNodes++;
    }

    public void remove(BSTNode r, String key) throws DictionaryException {
        key = normKey(key);
        BSTNode node = find(r, key);
        if (node == null) {
            throw new DictionaryException("No record with key " + key);
        }
        deleteNode(node);
        numInternalNodes--;
    }

    public void remove(BSTNode r, String key, int type) throws DictionaryException {
        key = normKey(key);
        BSTNode node = find(r, key);
        if (node == null) {
            throw new DictionaryException("No record with key " + key);
        }

        ArrayList<MultimediaItem> list = node.getData().getMedia();
        if (list != null && !list.isEmpty()) {
            // remove all items with the given type
            for (int i = list.size() - 1; i >= 0; i--) {
                if (list.get(i).getType() == type) {
                    list.remove(i);
                }
            }
        }

        // if no media left, remove the node
        if (list.isEmpty()) {
            deleteNode(node);
            numInternalNodes--;
        }
    }

    public Data smallest(BSTNode r) {
        BSTNode node = leftmost(r);
        if (node == null) return null;
        return node.getData();
    }

    public Data largest(BSTNode r) {
        BSTNode node = rightmost(r);
        if (node == null) return null;
        return node.getData();
    }

    public Data successor(BSTNode r, String key) {
        key = normKey(key);
        BSTNode current = r;
        BSTNode succ = null;

        // regular BST search, tracking the last "bigger" node
        while (!current.isLeaf()) {
            int cmp = key.compareTo(current.getData().getName());
            if (cmp < 0) {
                succ = current;
                current = current.getLeftChild();
            } else if (cmp > 0) {
                current = current.getRightChild();
            } else {
                // key found: successor is min of right subtree if it exists
                if (!current.getRightChild().isLeaf()) {
                    BSTNode t = current.getRightChild();
                    while (!t.getLeftChild().isLeaf()) {
                        t = t.getLeftChild();
                    }
                    return t.getData();
                } else {
                    return (succ == null) ? null : succ.getData();
                }
            }
        }
        // key not in tree: succ is first larger ancestor
        return (succ == null) ? null : succ.getData();
    }

    public Data predecessor(BSTNode r, String key) {
        key = normKey(key);
        BSTNode current = r;
        BSTNode pred = null;

        while (!current.isLeaf()) {
            int cmp = key.compareTo(current.getData().getName());
            if (cmp > 0) {
                pred = current;
                current = current.getRightChild();
            } else if (cmp < 0) {
                current = current.getLeftChild();
            } else {
                if (!current.getLeftChild().isLeaf()) {
                    BSTNode t = current.getLeftChild();
                    while (!t.getRightChild().isLeaf()) {
                        t = t.getRightChild();
                    }
                    return t.getData();
                } else {
                    return (pred == null) ? null : pred.getData();
                }
            }
        }
        return (pred == null) ? null : pred.getData();
    }

    // extra helper if you ever need the node itself
    public BSTNode getNode(BSTNode r, String key) {
        return find(r, key);
    }
}
