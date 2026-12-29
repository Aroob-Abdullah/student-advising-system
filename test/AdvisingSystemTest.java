import advising.*;
import advising.SchedulingException.Reason;

/** Small checks that need no library. Run with: java -cp bin AdvisingSystemTest */
public class AdvisingSystemTest {

    private static int passed = 0;

    private static void check(String name, boolean condition) {
        if (!condition)
            throw new AssertionError("Failed: " + name);
        passed++;
    }

    private static TimeSlot slot(int day, int from, int to) {
        return new TimeSlot(new DateTime(2027, 1, day, from, 0), new DateTime(2027, 1, day, to, 0));
    }

    private static AdvisingSystem sampleSystem() {
        AdvisingSystem system = new AdvisingSystem();
        Location office = new Location(1, "Office", Location.Type.OFFICE, 1);
        system.addLocation(office);
        system.addLocation(new Location(2, "Room", Location.Type.ROOM, 3));
        system.addLocation(new Location(3, "Online", Location.Type.ONLINE, 0));
        system.addAdvisor(new Advisor(5, "Advisor", "a@example.com", office));
        for (int id = 5; id <= 9; id++)
            system.addStudent(new Student(id, "Student " + id, id + "@example.com", "CS"));
        return system;
    }

    private static void testTree() {
        AVLMap<Integer, String> map = new AVLMap<>();
        for (int i = 1; i <= 1000; i++)
            check("insert", map.insert(i, "v" + i));
        check("repeated key", !map.insert(500, "x"));
        check("get", map.get(777).equals("v777"));
        for (int i = 2; i <= 1000; i += 2)
            check("remove", map.remove(i));
        check("size", map.size() == 500);
        LinkedList<Integer> keys = map.getKeys();
        keys.findFirst();
        for (int i = 1; i <= 999; i += 2) {
            check("sorted keys", keys.retrieve() == i);
            keys.findNext();
        }
    }

    private static void testConflicts() throws SchedulingException {
        AdvisingSystem system = sampleSystem();
        system.scheduleMeeting(slot(1, 10, 11), 5, 6);
        system.scheduleMeeting(slot(1, 11, 12), 5, 6);  // back to back is allowed
        try {
            system.scheduleMeeting(slot(1, 10, 12), 5, 7);
            check("overlap", false);
        } catch (SchedulingException e) {
            check("overlap", e.getReason() == Reason.CONFLICT_ADVISOR);
        }
    }

    private static void testWorkshop() throws SchedulingException {
        AdvisingSystem system = sampleSystem();
        int id = system.scheduleWorkshop("W", slot(2, 10, 11), 2, new int[] {5}, new int[] {5, 6, 6});
        Workshop workshop = (Workshop) system.findEvent(id);
        check("same ID counted twice", workshop.getParticipantCount() == 3);
        try {
            system.addStudentToWorkshop(id, 7);
            check("capacity", false);
        } catch (SchedulingException e) {
            check("capacity", e.getReason() == Reason.CAPACITY_EXCEEDED);
        }
        system.deleteStudent(5);
        check("advisor stays", workshop.getAdvisors().contains(5) && workshop.getStudents().size() == 1);
    }

    private static void testOnline() throws SchedulingException {
        AdvisingSystem system = sampleSystem();
        system.scheduleWorkshop("A", slot(4, 10, 11), 3, new int[] {5}, new int[] {5, 6, 7});
        int id = system.scheduleWorkshop("B", slot(4, 10, 11), 3, new int[0], new int[] {8});
        check("no limit, same time", system.getEvents().getSize() == 2);
        system.addStudentToWorkshop(id, 9);
        check("add online", ((Workshop) system.findEvent(id)).getParticipantCount() == 2);
    }

    private static void testWorkshopAdvisor() throws SchedulingException {
        AdvisingSystem system = sampleSystem();
        int id = system.scheduleWorkshop("W", slot(5, 10, 11), 2, new int[0], new int[] {6});
        system.addAdvisorToWorkshop(id, 5);
        check("advisor is busy", system.findAdvisor(5).getSchedule().conflicts(slot(5, 10, 11)));
        system.removeStudentFromWorkshop(id, 6);
        check("workshop stays with its advisor", system.findEvent(id) != null);
        system.removeAdvisorFromWorkshop(id, 5);
        check("empty workshop is cancelled", system.findEvent(id) == null);
        check("advisor is free again", !system.findAdvisor(5).getSchedule().conflicts(slot(5, 10, 11)));
    }

    private static void testCancel() throws SchedulingException {
        AdvisingSystem system = sampleSystem();
        system.scheduleMeeting(slot(3, 10, 11), 5, 6);
        system.scheduleWorkshop("W", slot(3, 12, 13), 2, new int[0], new int[] {6});
        check("delete", system.deleteStudent(6));
        check("events removed", system.getEvents().empty());
        check("advisor is free", !system.findAdvisor(5).getSchedule().conflicts(slot(3, 10, 11)));
        check("room is free", !system.findLocation(2).getSchedule().conflicts(slot(3, 12, 13)));
    }

    public static void main(String[] args) throws SchedulingException {
        testTree();
        testConflicts();
        testWorkshop();
        testOnline();
        testWorkshopAdvisor();
        testCancel();
        System.out.println("All " + passed + " checks passed.");
    }
}
