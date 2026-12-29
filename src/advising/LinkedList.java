package advising;

/** Singly linked list with a cursor ("current"). After the last element the cursor is null. */
public class LinkedList<T> implements List<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T val) {
            data = val;
        }
    }

    private Node<T> head;
    private Node<T> current;
    private int size;

    @Override
    public boolean empty() {
        return head == null;
    }

    @Override
    public boolean last() {
        return current != null && current.next == null;
    }

    @Override
    public void findFirst() {
        current = head;
    }

    @Override
    public void findNext() {
        if (current != null)
            current = current.next;
    }

    /** Returns the current element, or null when the cursor has passed the last one. */
    @Override
    public T retrieve() {
        return current == null ? null : current.data;
    }

    @Override
    public void update(T val) {
        if (current != null)
            current.data = val;
    }

    /** Inserts after the current element, or at the end if there is no current element. */
    @Override
    public void insert(T val) {
        Node<T> node = new Node<>(val);
        if (empty()) {
            head = node;
        } else {
            if (current == null) {
                current = head;
                while (current.next != null)
                    current = current.next;
            }
            node.next = current.next;
            current.next = node;
        }
        current = node;
        size++;
    }

    /** Inserts before the current element, or at the end if there is no current element. */
    public void insertBefore(T val) {
        if (current == null) {
            insert(val);
            return;
        }
        Node<T> node = new Node<>(val);
        node.next = current;
        if (current == head)
            head = node;
        else
            previousOfCurrent().next = node;
        current = node;
        size++;
    }

    /** Removes the current element. The cursor moves to the element after it. */
    @Override
    public void remove() {
        if (current == null)
            return;
        if (current == head)
            head = head.next;
        else
            previousOfCurrent().next = current.next;
        current = current.next;
        size--;
    }

    private Node<T> previousOfCurrent() {
        Node<T> node = head;
        while (node.next != current)
            node = node.next;
        return node;
    }

    public int getSize() {
        return size;
    }

    public void printList() {
        for (Node<T> node = head; node != null; node = node.next)
            System.out.println(node.data);
    }
}
