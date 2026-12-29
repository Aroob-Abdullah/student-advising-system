package advising;

/** A map kept in a self-balancing binary search tree (AVL), so its height stays O(log n). */
public class AVLMap<K extends Comparable<? super K>, T> implements Map<K, T> {

    private static class Node<K, T> {
        K key;
        T data;
        Node<K, T> left, right;
        int height = 1;

        Node(K key, T data) {
            this.key = key;
            this.data = data;
        }
    }

    private Node<K, T> root;
    private int size;

    @Override
    public int size() { return size; }

    @Override
    public boolean empty() { return root == null; }

    // ---------- Search ----------

    private Node<K, T> find(K key) {
        Node<K, T> node = root;
        while (node != null) {
            int result = key.compareTo(node.key);
            if (result == 0)
                return node;
            node = result < 0 ? node.left : node.right;
        }
        return null;
    }

    @Override
    public boolean contains(K key) { return find(key) != null; }

    @Override
    public T get(K key) {
        Node<K, T> node = find(key);
        return node == null ? null : node.data;
    }

    // ---------- Insert and remove ----------

    @Override
    public boolean insert(K key, T data) {
        if (contains(key))
            return false;
        root = insert(root, key, data);
        size++;
        return true;
    }

    private Node<K, T> insert(Node<K, T> node, K key, T data) {
        if (node == null)
            return new Node<>(key, data);
        if (key.compareTo(node.key) < 0)
            node.left = insert(node.left, key, data);
        else
            node.right = insert(node.right, key, data);
        return balance(node);
    }

    @Override
    public boolean remove(K key) {
        if (!contains(key))
            return false;
        root = remove(root, key);
        size--;
        return true;
    }

    private Node<K, T> remove(Node<K, T> node, K key) {
        int result = key.compareTo(node.key);
        if (result < 0) {
            node.left = remove(node.left, key);
        } else if (result > 0) {
            node.right = remove(node.right, key);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            // two children: take the smallest key of the right subtree
            Node<K, T> min = node.right;
            while (min.left != null)
                min = min.left;
            node.key = min.key;
            node.data = min.data;
            node.right = remove(node.right, min.key);
        }
        return balance(node);
    }

    // ---------- Balancing ----------

    private int height(Node<K, T> node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(Node<K, T> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(Node<K, T> node) {
        return height(node.left) - height(node.right);
    }

    private Node<K, T> balance(Node<K, T> node) {
        updateHeight(node);

        if (balanceFactor(node) > 1) {
            if (balanceFactor(node.left) < 0)          // left-right case
                node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balanceFactor(node) < -1) {
            if (balanceFactor(node.right) > 0)         // right-left case
                node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node<K, T> rotateLeft(Node<K, T> x) {
        Node<K, T> y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node<K, T> rotateRight(Node<K, T> x) {
        Node<K, T> y = x.left;
        x.left = y.right;
        y.right = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // ---------- Traversal ----------

    @Override
    public LinkedList<K> getKeys() {
        LinkedList<K> keys = new LinkedList<>();
        addKeys(root, keys);
        return keys;
    }

    private void addKeys(Node<K, T> node, LinkedList<K> keys) {
        if (node == null)
            return;
        addKeys(node.left, keys);
        keys.insert(node.key);
        addKeys(node.right, keys);
    }

    @Override
    public LinkedList<T> getValues() {
        LinkedList<T> values = new LinkedList<>();
        addValues(root, values);
        return values;
    }

    private void addValues(Node<K, T> node, LinkedList<T> values) {
        if (node == null)
            return;
        addValues(node.left, values);
        values.insert(node.data);
        addValues(node.right, values);
    }
}
