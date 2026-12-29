package advising;

public class Meeting extends Event implements IMeeting {

    private IStudent student;

    public Meeting(int eventId, String title, IDateTime start, IDateTime end,
                   String location, IStudent student) {
        super(eventId, title, start, end, location);
        this.student = student;
    }

    @Override
    public IStudent getStudent() { return student; }

    @Override
    public void setStudent(IStudent student) { this.student = student; }

    @Override
    public boolean hasStudent(int studentId) {
        return student.getStudentId() == studentId;
    }

    @Override
    public String toString() {
        return super.toString() +
               "\nType: Meeting" +
               "\nStudent: " + student.getName() + " (" + student.getStudentId() + ")";
    }
}
