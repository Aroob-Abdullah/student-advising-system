package advising;

/** A student in the advising system. Students are compared by ID. */
public interface IStudent extends Comparable<IStudent> {
    int getStudentId();

    String getName();
    void setName(String name);

    /** The part of the name before the first space. */
    String getFirstName();

    String getEmail();
    void setEmail(String email);

    String getMajor();
    void setMajor(String major);

    int getYearLevel();
    void setYearLevel(int yearLevel);

    String getNotes();
    void setNotes(String notes);

    /** The events this student takes part in. */
    LinkedList<IEvent> getSchedule();
}
