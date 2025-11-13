public class BSTNode {

    private BSTNode parent;
    private BSTNode leftChild;
    private BSTNode rightChild;
    // if data is null, this node is treated as a leaf
    private Data data;

    // leaf constructor
    public BSTNode() {
        parent = null;
        leftChild = null;
        rightChild = null;
        data = null;
    }

    // internal node constructor
    public BSTNode(BSTNode newParent, BSTNode newLeftChild,
                   BSTNode newRightChild, Data newData) {
        parent = newParent;
        leftChild = newLeftChild;
        rightChild = newRightChild;
        data = newData;
    }

    public BSTNode getParent() {
        return parent;
    }

    public BSTNode getLeftChild() {
        return leftChild;
    }

    public BSTNode getRightChild() {
        return rightChild;
    }

    public Data getData() {
        return data;
    }

    public void setParent(BSTNode newParent) {
        parent = newParent;
    }

    public void setLeftChild(BSTNode newLeftChild) {
        leftChild = newLeftChild;
    }

    public void setRightChild(BSTNode newRightChild) {
        rightChild = newRightChild;
    }

    public void setData(Data newData) {
        data = newData;
    }

    public boolean isLeaf() {
        return data == null;
    }
}
