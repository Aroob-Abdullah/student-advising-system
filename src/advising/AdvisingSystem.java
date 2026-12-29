package advising;

import advising.SchedulingException.Reason;

public class AdvisingSystem {

    private final Map<Integer, Student> students = new AVLMap<>();
    private final Map<Integer, Advisor> advisors = new AVLMap<>();
    private final Map<Integer, Location> locations = new AVLMap<>();
    private final Map<Integer, Event> events = new AVLMap<>();
    private int nextEventId = 1;

    // ---------- Adding and finding ----------

    public boolean addStudent(Student student) { return students.insert(student.getId(), student); }

    public boolean addAdvisor(Advisor advisor) { return advisors.insert(advisor.getId(), advisor); }

    public boolean addLocation(Location location) { return locations.insert(location.getId(), location); }

    public Student findStudent(int id) { return students.get(id); }

    public Advisor findAdvisor(int id) { return advisors.get(id); }

    public Location findLocation(int id) { return locations.get(id); }

    public Event findEvent(int id) { return events.get(id); }

    public LinkedList<Student> getStudents() { return students.getValues(); }

    public LinkedList<Advisor> getAdvisors() { return advisors.getValues(); }

    public LinkedList<Location> getLocations() { return locations.getValues(); }

    public LinkedList<Event> getEvents() { return events.getValues(); }

    /** Students whose name, email or major contains the text. The tree is sorted by ID, so this is O(n). */
    public LinkedList<Student> searchStudents(String text) {
        LinkedList<Student> result = new LinkedList<>();
        LinkedList<Student> all = students.getValues();
        String wanted = text.toLowerCase();
        all.findFirst();
        while (all.retrieve() != null) {
            Student student = all.retrieve();
            String fields = student.getName() + "\n" + student.getEmail() + "\n" + student.getMajor();
            if (fields.toLowerCase().contains(wanted))
                result.insert(student);
            all.findNext();
        }
        return result;
    }

    /** The events of a person in chronological order. */
    public LinkedList<Event> getEventsOf(Person person) {
        LinkedList<Event> result = new LinkedList<>();
        LinkedList<Integer> ids = person.getSchedule().getEventIds();
        ids.findFirst();
        while (ids.retrieve() != null) {
            result.insert(events.get(ids.retrieve()));
            ids.findNext();
        }
        return result;
    }

    // ---------- Checks ----------

    private Student availableStudent(int id, TimeSlot slot) throws SchedulingException {
        Student student = students.get(id);
        if (student == null)
            throw new SchedulingException(Reason.STUDENT_NOT_FOUND);
        if (student.getSchedule().conflicts(slot))
            throw new SchedulingException(Reason.CONFLICT_STUDENT);
        return student;
    }

    private Advisor availableAdvisor(int id, TimeSlot slot) throws SchedulingException {
        Advisor advisor = advisors.get(id);
        if (advisor == null)
            throw new SchedulingException(Reason.ADVISOR_NOT_FOUND);
        if (advisor.getSchedule().conflicts(slot))
            throw new SchedulingException(Reason.CONFLICT_ADVISOR);
        return advisor;
    }

    private Workshop findWorkshop(int id) throws SchedulingException {
        Event event = events.get(id);
        if (!(event instanceof Workshop))
            throw new SchedulingException(Reason.EVENT_NOT_FOUND);
        return (Workshop) event;
    }

    // ---------- Scheduling ----------

    public int scheduleMeeting(TimeSlot slot, int advisorId, int studentId) throws SchedulingException {
        Advisor advisor = availableAdvisor(advisorId, slot);
        Student student = availableStudent(studentId, slot);

        int id = nextEventId++;
        events.insert(id, new Meeting(id, slot, advisor, student));
        advisor.getSchedule().add(id, slot);
        student.getSchedule().add(id, slot);
        return id;
    }

    public int scheduleWorkshop(String title, TimeSlot slot, int locationId,
                                int[] advisorIds, int[] studentIds) throws SchedulingException {
        Location location = locations.get(locationId);
        if (location == null)
            throw new SchedulingException(Reason.LOCATION_NOT_FOUND);
        if (!location.acceptsWorkshops())
            throw new SchedulingException(Reason.LOCATION_NOT_RESERVABLE);
        if (location.isBusy(slot))
            throw new SchedulingException(Reason.CONFLICT_LOCATION);

        // collect everyone first, so a failed workshop changes nothing
        Workshop workshop = new Workshop(nextEventId, title, slot, location);
        for (int id : advisorIds)
            workshop.getAdvisors().insert(id, availableAdvisor(id, slot));
        for (int id : studentIds)
            workshop.getStudents().insert(id, availableStudent(id, slot));
        if (workshop.getParticipantCount() == 0)
            throw new SchedulingException(Reason.NO_PARTICIPANTS);
        if (!location.hasSpaceFor(workshop.getParticipantCount()))
            throw new SchedulingException(Reason.CAPACITY_EXCEEDED);

        int id = nextEventId++;
        events.insert(id, workshop);
        location.getSchedule().add(id, slot);
        for (int advisorId : advisorIds)
            advisors.get(advisorId).getSchedule().add(id, slot);
        for (int studentId : studentIds)
            students.get(studentId).getSchedule().add(id, slot);
        return id;
    }

    public void addStudentToWorkshop(int workshopId, int studentId) throws SchedulingException {
        Workshop workshop = findWorkshop(workshopId);
        if (workshop.getStudents().contains(studentId))
            return;
        Student student = availableStudent(studentId, workshop.getTimeSlot());
        if (workshop.isFull())
            throw new SchedulingException(Reason.CAPACITY_EXCEEDED);
        workshop.getStudents().insert(studentId, student);
        student.getSchedule().add(workshopId, workshop.getTimeSlot());
    }

    public void removeStudentFromWorkshop(int workshopId, int studentId) throws SchedulingException {
        Workshop workshop = findWorkshop(workshopId);
        Student student = workshop.getStudents().get(studentId);
        if (student == null)
            throw new SchedulingException(Reason.STUDENT_NOT_FOUND);
        workshop.getStudents().remove(studentId);
        student.getSchedule().remove(workshopId);
        if (workshop.getParticipantCount() == 0)
            cancelEvent(workshopId);
    }

    public void addAdvisorToWorkshop(int workshopId, int advisorId) throws SchedulingException {
        Workshop workshop = findWorkshop(workshopId);
        if (workshop.getAdvisors().contains(advisorId))
            return;
        Advisor advisor = availableAdvisor(advisorId, workshop.getTimeSlot());
        if (workshop.isFull())
            throw new SchedulingException(Reason.CAPACITY_EXCEEDED);
        workshop.getAdvisors().insert(advisorId, advisor);
        advisor.getSchedule().add(workshopId, workshop.getTimeSlot());
    }

    public void removeAdvisorFromWorkshop(int workshopId, int advisorId) throws SchedulingException {
        Workshop workshop = findWorkshop(workshopId);
        Advisor advisor = workshop.getAdvisors().get(advisorId);
        if (advisor == null)
            throw new SchedulingException(Reason.ADVISOR_NOT_FOUND);
        workshop.getAdvisors().remove(advisorId);
        advisor.getSchedule().remove(workshopId);
        if (workshop.getParticipantCount() == 0)
            cancelEvent(workshopId);
    }

    // ---------- Cancelling ----------

    public boolean cancelEvent(int eventId) {
        Event event = events.get(eventId);
        if (event == null)
            return false;

        if (event instanceof Meeting) {
            Meeting meeting = (Meeting) event;
            meeting.getAdvisor().getSchedule().remove(eventId);
            meeting.getStudent().getSchedule().remove(eventId);
        } else {
            Workshop workshop = (Workshop) event;
            removeFromSchedules(workshop.getAdvisors().getValues(), eventId);
            removeFromSchedules(workshop.getStudents().getValues(), eventId);
            workshop.getLocation().getSchedule().remove(eventId);
        }
        return events.remove(eventId);
    }

    private void removeFromSchedules(LinkedList<? extends Person> people, int eventId) {
        people.findFirst();
        while (people.retrieve() != null) {
            people.retrieve().getSchedule().remove(eventId);
            people.findNext();
        }
    }

    /** Cancels the student's meetings, leaves their workshops, then deletes the student. */
    public boolean deleteStudent(int studentId) {
        Student student = students.get(studentId);
        if (student == null)
            return false;

        LinkedList<Event> related = getEventsOf(student);
        related.findFirst();
        while (related.retrieve() != null) {
            Event event = related.retrieve();
            if (event instanceof Workshop)
                ((Workshop) event).getStudents().remove(studentId);
            if (event instanceof Meeting || ((Workshop) event).getParticipantCount() == 0)
                cancelEvent(event.getId());
            related.findNext();
        }
        return students.remove(studentId);
    }
}
