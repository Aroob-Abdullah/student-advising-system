package advising;

/** Students kept in increasing order of ID. */
public interface IStudentList {
    /** Returns false if a student with the same ID is already in the list. */
    boolean add(IStudent student);
    boolean deleteById(int studentId);

    IStudent findById(int studentId);
    IStudent findByEmail(String email);
    LinkedList<IStudent> findByName(String fullName);
    LinkedList<IStudent> findByNameContains(String partialName);
    LinkedList<IStudent> findByMajor(String major);
    LinkedList<IStudent> findByYearLevel(int yearLevel);

    LinkedList<IStudent> getAll();
    int size();
}
