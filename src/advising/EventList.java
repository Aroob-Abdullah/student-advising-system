package advising;

public class EventList implements IEventList {

    private final LinkedList<IEvent> events = new LinkedList<>();

    @Override
    public boolean addEvent(IEvent event) {
        if (event == null || findById(event.getEventId()) != null)
            return false;

        // stop at the first title that comes after the new one
        events.findFirst();
        while (events.retrieve() != null && events.retrieve().compareTo(event) <= 0)
            events.findNext();
        events.insertBefore(event);
        return true;
    }

    @Override
    public boolean removeEventById(int eventId) {
        if (findById(eventId) == null)
            return false;
        events.remove();  // findById left the cursor on the event
        return true;
    }

    @Override
    public IEvent findById(int eventId) {
        events.findFirst();
        while (events.retrieve() != null) {
            if (events.retrieve().getEventId() == eventId)
                return events.retrieve();
            events.findNext();
        }
        return null;
    }

    @Override
    public LinkedList<IEvent> findByTitle(String title) {
        LinkedList<IEvent> result = new LinkedList<>();
        events.findFirst();
        while (events.retrieve() != null) {
            if (events.retrieve().getTitle().equalsIgnoreCase(title))
                result.insert(events.retrieve());
            events.findNext();
        }
        return result;
    }

    @Override
    public LinkedList<IEvent> findByStudentName(String studentFullName) {
        LinkedList<IEvent> result = new LinkedList<>();
        events.findFirst();
        while (events.retrieve() != null) {
            if (hasStudentNamed(events.retrieve(), studentFullName))
                result.insert(events.retrieve());
            events.findNext();
        }
        return result;
    }

    @Override
    public LinkedList<IEvent> findByStudentId(int studentId) {
        LinkedList<IEvent> result = new LinkedList<>();
        events.findFirst();
        while (events.retrieve() != null) {
            if (events.retrieve().hasStudent(studentId))
                result.insert(events.retrieve());
            events.findNext();
        }
        return result;
    }

    private boolean hasStudentNamed(IEvent event, String fullName) {
        if (event instanceof IMeeting)
            return ((IMeeting) event).getStudent().getName().equalsIgnoreCase(fullName);

        LinkedList<IStudent> participants = ((IWorkshop) event).getParticipants();
        participants.findFirst();
        while (participants.retrieve() != null) {
            if (participants.retrieve().getName().equalsIgnoreCase(fullName))
                return true;
            participants.findNext();
        }
        return false;
    }

    @Override
    public LinkedList<IEvent> getAllAlphabetically() {
        return events;
    }

    @Override
    public int size() {
        return events.getSize();
    }
}
