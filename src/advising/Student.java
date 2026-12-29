package advising;

public class Student implements IStudent {

    private final int studentId;
    private String name;
    private String email;
    private String major;
    private int yearLevel;
    private String notes;
    private final LinkedList<IEvent> schedule = new LinkedList<>();

    public Student(int studentId, String name, String email,
                   String major, int yearLevel, String notes) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.major = major;
        this.yearLevel = yearLevel;
        this.notes = notes;
    }

    @Override
    public int getStudentId() { return studentId; }

    @Override
    public String getName() { return name; }

    @Override
    public void setName(String name) { this.name = name; }

    @Override
    public String getFirstName() {
        int space = name.indexOf(' ');
        return space == -1 ? name : name.substring(0, space);
    }

    @Override
    public String getEmail() { return email; }

    @Override
    public void setEmail(String email) { this.email = email; }

    @Override
    public String getMajor() { return major; }

    @Override
    public void setMajor(String major) { this.major = major; }

    @Override
    public int getYearLevel() { return yearLevel; }

    @Override
    public void setYearLevel(int yearLevel) { this.yearLevel = yearLevel; }

    @Override
    public String getNotes() { return notes; }

    @Override
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public LinkedList<IEvent> getSchedule() { return schedule; }

    @Override
    public int compareTo(IStudent other) {
        return Integer.compare(studentId, other.getStudentId());
    }

    @Override
    public String toString() {
        return "\nName: " + name +
               "\nStudent ID: " + studentId +
               "\nEmail Address: " + email +
               "\nMajor: " + major +
               "\nYear Level: " + yearLevel +
               "\nNotes: " + notes;
    }
}
