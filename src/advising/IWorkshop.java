package advising;

/** An event with one or more students. */
public interface IWorkshop extends IEvent {
    LinkedList<IStudent> getParticipants();

    /** Returns false if the student is already registered. */
    boolean addParticipant(IStudent student);
    boolean removeParticipantById(int studentId);
    boolean isEmpty();
}
