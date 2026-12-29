package advising;

/** An event with exactly one student. */
public interface IMeeting extends IEvent {
    IStudent getStudent();
    void setStudent(IStudent student);
}
