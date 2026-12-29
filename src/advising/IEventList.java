package advising;

/** Events kept in alphabetical order of title. */
public interface IEventList {
    /** Returns false if an event with the same ID is already in the list. */
    boolean addEvent(IEvent event);
    boolean removeEventById(int eventId);

    IEvent findById(int eventId);
    LinkedList<IEvent> findByTitle(String title);
    LinkedList<IEvent> findByStudentName(String studentFullName);
    LinkedList<IEvent> findByStudentId(int studentId);

    LinkedList<IEvent> getAllAlphabetically();
    int size();
}
