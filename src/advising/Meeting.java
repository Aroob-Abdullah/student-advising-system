package advising;

/** One advisor and one student, in the advisor's office. */
public class Meeting extends Event {

    private final Advisor advisor;
    private final Student student;

    public Meeting(int id, TimeSlot timeSlot, Advisor advisor, Student student) {
        super(id, "Meeting", timeSlot, advisor.getOffice());
        this.advisor = advisor;
        this.student = student;
    }

    public Advisor getAdvisor() { return advisor; }

    public Student getStudent() { return student; }

    @Override
    public String toString() {
        return super.toString() + " | " + advisor.getName() + " with " + student.getName();
    }
}
