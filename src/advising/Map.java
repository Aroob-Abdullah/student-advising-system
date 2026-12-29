package advising;

/** Unique keys, each with a value. */
public interface Map<K extends Comparable<? super K>, T> {
    int size();
    boolean empty();
    boolean contains(K key);

    /** Returns the value of the key, or null if the key does not exist. */
    T get(K key);

    /** Returns false if the key already exists. */
    boolean insert(K key, T data);

    /** Returns false if the key does not exist. */
    boolean remove(K key);

    /** All keys in increasing order. */
    LinkedList<K> getKeys();

    /** All values, in increasing order of their keys. */
    LinkedList<T> getValues();
}
