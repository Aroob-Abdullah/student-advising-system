package advising;

public class Student extends Person {

    private final String major;

    public Student(int id, String name, String email, String major) {
        super(id, name, email);
        this.major = major;
    }

    public String getMajor() { return major; }

    @Override
    public String toString() {
        return super.toString() + " | " + major;
    }
}
