package advising;

public class StudentList implements IStudentList {

    private final LinkedList<IStudent> students = new LinkedList<>();

    @Override
    public boolean add(IStudent student) {
        if (student == null)
            return false;

        // stop at the first student whose ID is not smaller
        students.findFirst();
        while (students.retrieve() != null && students.retrieve().compareTo(student) < 0)
            students.findNext();

        IStudent next = students.retrieve();
        if (next != null && next.compareTo(student) == 0)
            return false;

        students.insertBefore(student);
        return true;
    }

    @Override
    public boolean deleteById(int studentId) {
        if (findById(studentId) == null)
            return false;
        students.remove();  // findById left the cursor on the student
        return true;
    }

    @Override
    public IStudent findById(int studentId) {
        students.findFirst();
        while (students.retrieve() != null) {
            if (students.retrieve().getStudentId() == studentId)
                return students.retrieve();
            students.findNext();
        }
        return null;
    }

    @Override
    public IStudent findByEmail(String email) {
        students.findFirst();
        while (students.retrieve() != null) {
            if (students.retrieve().getEmail().equalsIgnoreCase(email))
                return students.retrieve();
            students.findNext();
        }
        return null;
    }

    @Override
    public LinkedList<IStudent> findByName(String fullName) {
        LinkedList<IStudent> result = new LinkedList<>();
        students.findFirst();
        while (students.retrieve() != null) {
            if (students.retrieve().getName().equalsIgnoreCase(fullName))
                result.insert(students.retrieve());
            students.findNext();
        }
        return result;
    }

    @Override
    public LinkedList<IStudent> findByNameContains(String partialName) {
        LinkedList<IStudent> result = new LinkedList<>();
        String wanted = partialName.toLowerCase();
        students.findFirst();
        while (students.retrieve() != null) {
            if (students.retrieve().getName().toLowerCase().contains(wanted))
                result.insert(students.retrieve());
            students.findNext();
        }
        return result;
    }

    @Override
    public LinkedList<IStudent> findByMajor(String major) {
        LinkedList<IStudent> result = new LinkedList<>();
        students.findFirst();
        while (students.retrieve() != null) {
            if (students.retrieve().getMajor().equalsIgnoreCase(major))
                result.insert(students.retrieve());
            students.findNext();
        }
        return result;
    }

    @Override
    public LinkedList<IStudent> findByYearLevel(int yearLevel) {
        LinkedList<IStudent> result = new LinkedList<>();
        students.findFirst();
        while (students.retrieve() != null) {
            if (students.retrieve().getYearLevel() == yearLevel)
                result.insert(students.retrieve());
            students.findNext();
        }
        return result;
    }

    @Override
    public LinkedList<IStudent> getAll() {
        return students;
    }

    @Override
    public int size() {
        return students.getSize();
    }
}
