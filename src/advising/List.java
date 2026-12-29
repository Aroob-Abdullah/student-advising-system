package advising;

public interface List<T> {
    boolean empty();
    boolean last();
    void findFirst();
    void findNext();
    T retrieve();
    void update(T val);
    void insert(T val);
    void remove();
}
