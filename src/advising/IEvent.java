package advising;

/** An advising event. Events are compared alphabetically by title. */
public interface IEvent extends Comparable<IEvent> {
    int getEventId();

    String getTitle();
    void setTitle(String title);

    IDateTime getStartDateTime();
    IDateTime getEndDateTime();

    String getLocation();
    void setLocation(String location);

    boolean hasStudent(int studentId);

    /** Two events overlap if they share any time. Touching at the edges is allowed. */
    boolean overlaps(IDateTime start, IDateTime end);
}
