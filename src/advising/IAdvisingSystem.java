package advising;

/** The operations offered to the user interface. */
public interface IAdvisingSystem {
    /** Both return false if the file can't be read. Invalid rows are reported and skipped. */
    boolean loadStudentsFromCSV(String path);
    boolean loadEventsFromCSV(String path);

    /** Returns false if the ID is already used. */
    boolean addStudent(IStudent student);
    IStudent searchStudentById(int studentId);
    IStudent searchStudentByEmail(String email);
    LinkedList<IStudent> searchStudentsByName(String fullName);

    /**
     * Deletes a student with all their meetings, and removes them from their workshops.
     * A workshop with no students left is deleted too.
     */
    boolean deleteStudent(int studentId);

    /** Both return false, and change nothing, if a rule is broken. */
    boolean scheduleMeeting(String title, IDateTime start, IDateTime end,
                            String location, int studentId);
    boolean scheduleWorkshop(String title, IDateTime start, IDateTime end,
                             String location, int[] studentIds);

    void printStudentsByName(String fullName);
    void printStudentsByPartialName(String partialName);
    void printStudentsByMajor(String major);
    void printStudentsByYearLevel(int yearLevel);
    void printEventDetailsByTitle(String title);
    void printEventDetailsByStudentName(String studentName);
    void printAllEventsAlphabetically();
}
