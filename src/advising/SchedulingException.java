package advising;

/** Thrown when an event breaks one of the scheduling rules. */
public class SchedulingException extends Exception {

    private static final long serialVersionUID = 1L;

    public enum Reason {
        STUDENT_NOT_FOUND, ADVISOR_NOT_FOUND, LOCATION_NOT_FOUND, EVENT_NOT_FOUND,
        LOCATION_NOT_RESERVABLE, CAPACITY_EXCEEDED, NO_PARTICIPANTS,
        CONFLICT_STUDENT, CONFLICT_ADVISOR, CONFLICT_LOCATION
    }

    private final Reason reason;

    public SchedulingException(Reason reason) {
        super(reason.name().toLowerCase().replace('_', ' '));
        this.reason = reason;
    }

    public Reason getReason() { return reason; }
}
