package advising;

public class Workshop extends Event implements IWorkshop {

    private final IStudentList participants = new StudentList();

    public Workshop(int eventId, String title, IDateTime start, IDateTime end, String location) {
        super(eventId, title, start, end, location);
    }

    @Override
    public LinkedList<IStudent> getParticipants() {
        return participants.getAll();
    }

    @Override
    public boolean addParticipant(IStudent student) {
        return participants.add(student);
    }

    @Override
    public boolean removeParticipantById(int studentId) {
        return participants.deleteById(studentId);
    }

    @Override
    public boolean isEmpty() {
        return participants.size() == 0;
    }

    @Override
    public boolean hasStudent(int studentId) {
        return participants.findById(studentId) != null;
    }

    @Override
    public String toString() {
        String text = super.toString() + "\nType: Workshop\nStudents:";
        LinkedList<IStudent> list = participants.getAll();
        list.findFirst();
        while (list.retrieve() != null) {
            IStudent student = list.retrieve();
            text += "\n  - " + student.getName() + " (" + student.getStudentId() + ")";
            list.findNext();
        }
        return text;
    }
}
