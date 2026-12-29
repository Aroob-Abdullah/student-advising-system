package advising;

/** Advisors and students are kept apart, because an advisor and a student can share an ID. */
public class Workshop extends Event {

    private final Map<Integer, Advisor> advisors = new AVLMap<>();
    private final Map<Integer, Student> students = new AVLMap<>();

    public Workshop(int id, String title, TimeSlot timeSlot, Location location) {
        super(id, title, timeSlot, location);
    }

    public Map<Integer, Advisor> getAdvisors() { return advisors; }

    public Map<Integer, Student> getStudents() { return students; }

    public int getParticipantCount() {
        return advisors.size() + students.size();
    }

    public boolean isFull() {
        return !getLocation().hasSpaceFor(getParticipantCount() + 1);
    }

    @Override
    public String toString() {
        return super.toString() + " | " + advisors.size() + " advisor(s), "
                + students.size() + " student(s)";
    }
}
