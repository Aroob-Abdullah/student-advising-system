package advising;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class AdvisingSystem implements IAdvisingSystem {

    private final IStudentList students = new StudentList();
    private final IEventList events = new EventList();
    private int nextEventId = 1;

    // ---------- Loading ----------

    @Override
    public boolean loadStudentsFromCSV(String path) {
        try (Scanner reader = new Scanner(new File(path), "UTF-8")) {
            if (reader.hasNextLine())
                reader.nextLine();  // header
            while (reader.hasNextLine()) {
                String row = reader.nextLine();
                if (!row.trim().isEmpty())
                    loadStudentRow(row);
            }
            return true;
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + path);
            return false;
        }
    }

    // student_id,name,email,major,year_level,notes
    private void loadStudentRow(String row) {
        String[] fields = row.split(",", 6);
        if (fields.length < 6) {
            System.out.println("Skipped invalid student row: " + row);
            return;
        }
        try {
            IStudent student = new Student(Integer.parseInt(fields[0].trim()), fields[1].trim(),
                    fields[2].trim(), fields[3].trim(), Integer.parseInt(fields[4].trim()),
                    fields[5].trim());
            if (!addStudent(student))
                System.out.println("Skipped repeated student ID: " + student.getStudentId());
        } catch (NumberFormatException e) {
            System.out.println("Skipped invalid student row: " + row);
        }
    }

    @Override
    public boolean loadEventsFromCSV(String path) {
        try (Scanner reader = new Scanner(new File(path), "UTF-8")) {
            if (reader.hasNextLine())
                reader.nextLine();  // header
            while (reader.hasNextLine()) {
                String row = reader.nextLine();
                if (!row.trim().isEmpty())
                    loadEventRow(row);
            }
            return true;
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + path);
            return false;
        }
    }

    // event_id,title,type,student_id,start,end,location
    // A workshop has one row for each student, all with the same event ID.
    private void loadEventRow(String row) {
        String[] fields = row.split(",", 7);
        if (fields.length < 7) {
            System.out.println("Skipped invalid event row: " + row);
            return;
        }
        try {
            int eventId = Integer.parseInt(fields[0].trim());
            String title = fields[1].trim();
            boolean isWorkshop = fields[2].trim().equalsIgnoreCase("Workshop");
            int studentId = Integer.parseInt(fields[3].trim());
            IDateTime start = DateTime.parse(fields[4]);
            IDateTime end = DateTime.parse(fields[5]);
            String location = fields[6].trim();

            IStudent student = students.findById(studentId);
            if (student == null) {
                System.out.println("Skipped event " + eventId + ": no student " + studentId);
                return;
            }

            IEvent event = events.findById(eventId);
            if (event != null && !(isWorkshop && event instanceof IWorkshop)) {
                System.out.println("Skipped repeated event ID: " + eventId);
                return;
            }
            if (event != null && event.hasStudent(studentId))
                return;

            // later rows of a workshop follow the time of its first row
            if (event != null) {
                start = event.getStartDateTime();
                end = event.getEndDateTime();
            }
            if (!isValidPeriod(start, end) || hasConflict(student, start, end)) {
                System.out.println("Skipped event " + eventId + " for " + student.getName()
                        + ": invalid time or conflict");
                return;
            }

            if (event == null) {
                event = isWorkshop
                        ? new Workshop(eventId, title, start, end, location)
                        : new Meeting(eventId, title, start, end, location, student);
                events.addEvent(event);
                if (eventId >= nextEventId)
                    nextEventId = eventId + 1;
            }
            if (isWorkshop)
                ((IWorkshop) event).addParticipant(student);
            student.getSchedule().insert(event);
        } catch (IllegalArgumentException e) {
            System.out.println("Skipped invalid event row: " + row);
        }
    }

    // ---------- Students ----------

    @Override
    public boolean addStudent(IStudent student) {
        return students.add(student);
    }

    @Override
    public IStudent searchStudentById(int studentId) {
        return students.findById(studentId);
    }

    @Override
    public IStudent searchStudentByEmail(String email) {
        return students.findByEmail(email);
    }

    @Override
    public LinkedList<IStudent> searchStudentsByName(String fullName) {
        return students.findByName(fullName);
    }

    @Override
    public boolean deleteStudent(int studentId) {
        // search by ID, because different students can have the same name
        LinkedList<IEvent> related = events.findByStudentId(studentId);
        if (!students.deleteById(studentId))
            return false;

        related.findFirst();
        while (related.retrieve() != null) {
            IEvent event = related.retrieve();
            if (event instanceof IWorkshop)
                ((IWorkshop) event).removeParticipantById(studentId);
            if (event instanceof IMeeting || ((IWorkshop) event).isEmpty())
                events.removeEventById(event.getEventId());
            related.findNext();
        }
        return true;
    }

    // ---------- Scheduling ----------

    private boolean isValidPeriod(IDateTime start, IDateTime end) {
        return start.compareTo(end) < 0;
    }

    private boolean hasConflict(IStudent student, IDateTime start, IDateTime end) {
        LinkedList<IEvent> schedule = student.getSchedule();
        schedule.findFirst();
        while (schedule.retrieve() != null) {
            if (schedule.retrieve().overlaps(start, end))
                return true;
            schedule.findNext();
        }
        return false;
    }

    /** Returns the student if they exist and are free, otherwise prints the reason. */
    private IStudent findAvailableStudent(int studentId, IDateTime start, IDateTime end) {
        IStudent student = students.findById(studentId);
        if (student == null) {
            System.out.println("Student " + studentId + " was not found.");
            return null;
        }
        if (hasConflict(student, start, end)) {
            System.out.println(student.getName() + " has another event at that time.");
            return null;
        }
        return student;
    }

    @Override
    public boolean scheduleMeeting(String title, IDateTime start, IDateTime end,
                                   String location, int studentId) {
        if (!isValidPeriod(start, end)) {
            System.out.println("The end must be after the start.");
            return false;
        }
        IStudent student = findAvailableStudent(studentId, start, end);
        if (student == null)
            return false;

        IEvent meeting = new Meeting(nextEventId++, title, start, end, location, student);
        events.addEvent(meeting);
        student.getSchedule().insert(meeting);
        return true;
    }

    @Override
    public boolean scheduleWorkshop(String title, IDateTime start, IDateTime end,
                                    String location, int[] studentIds) {
        if (!isValidPeriod(start, end)) {
            System.out.println("The end must be after the start.");
            return false;
        }
        if (studentIds.length == 0) {
            System.out.println("A workshop needs at least one student.");
            return false;
        }

        // Check every student before saving, so a failed workshop leaves nothing behind.
        IWorkshop workshop = new Workshop(nextEventId, title, start, end, location);
        for (int id : studentIds) {
            IStudent student = findAvailableStudent(id, start, end);
            if (student == null)
                return false;
            workshop.addParticipant(student);
        }

        nextEventId++;
        events.addEvent(workshop);
        LinkedList<IStudent> participants = workshop.getParticipants();
        participants.findFirst();
        while (participants.retrieve() != null) {
            participants.retrieve().getSchedule().insert(workshop);
            participants.findNext();
        }
        return true;
    }

    // ---------- Printing ----------

    private <T> void print(LinkedList<T> list, String emptyMessage) {
        if (list.empty())
            System.out.println(emptyMessage);
        else
            list.printList();
    }

    @Override
    public void printStudentsByName(String fullName) {
        print(students.findByName(fullName), "No students found.");
    }

    @Override
    public void printStudentsByPartialName(String partialName) {
        print(students.findByNameContains(partialName), "No students found.");
    }

    @Override
    public void printStudentsByMajor(String major) {
        print(students.findByMajor(major), "No students found.");
    }

    @Override
    public void printStudentsByYearLevel(int yearLevel) {
        print(students.findByYearLevel(yearLevel), "No students found.");
    }

    @Override
    public void printEventDetailsByTitle(String title) {
        print(events.findByTitle(title), "No events found.");
    }

    @Override
    public void printEventDetailsByStudentName(String studentName) {
        print(events.findByStudentName(studentName), "No events found.");
    }

    @Override
    public void printAllEventsAlphabetically() {
        LinkedList<IEvent> all = events.getAllAlphabetically();
        if (all.empty()) {
            System.out.println("No events found.");
            return;
        }
        all.findFirst();
        while (all.retrieve() != null) {
            IEvent event = all.retrieve();
            System.out.println(event.getTitle() + " | " + event.getStartDateTime().format()
                    + " | ID " + event.getEventId());
            all.findNext();
        }
    }
}
