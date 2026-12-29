package advising;

import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static final AdvisingSystem system = new AdvisingSystem();

    public static void main(String[] args) {
        System.out.println("Welcome to the Student Advising System!");
        new CsvLoader(system).loadAll("data");

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ", 1, 14);
            try {
                run(choice);
            } catch (SchedulingException e) {
                System.out.println("Not scheduled: " + e.getMessage() + ".");
            }
        } while (choice != 14);
    }

    private static void printMenu() {
        System.out.println("\n1. Add a student");
        System.out.println("2. Search for students");
        System.out.println("3. Delete a student");
        System.out.println("4. Show a student's schedule");
        System.out.println("5. Schedule a meeting");
        System.out.println("6. Schedule a workshop");
        System.out.println("7. Add a student to a workshop");
        System.out.println("8. Remove a student from a workshop");
        System.out.println("9. Add an advisor to a workshop");
        System.out.println("10. Remove an advisor from a workshop");
        System.out.println("11. Cancel an event");
        System.out.println("12. List all events");
        System.out.println("13. List advisors and locations");
        System.out.println("14. Exit");
    }

    private static void run(int choice) throws SchedulingException {
        switch (choice) {
            case 1: addStudent(); break;
            case 2: print(system.searchStudents(readText("Name, email or major: "))); break;
            case 3: report(system.deleteStudent(readId("Student ID: ")), "Student deleted."); break;
            case 4: showSchedule(); break;
            case 5: scheduleMeeting(); break;
            case 6: scheduleWorkshop(); break;
            case 7:
                system.addStudentToWorkshop(readId("Workshop ID: "), readId("Student ID: "));
                System.out.println("Student added to the workshop.");
                break;
            case 8:
                system.removeStudentFromWorkshop(readId("Workshop ID: "), readId("Student ID: "));
                System.out.println("Student removed from the workshop.");
                break;
            case 9:
                system.addAdvisorToWorkshop(readId("Workshop ID: "), readId("Advisor ID: "));
                System.out.println("Advisor added to the workshop.");
                break;
            case 10:
                system.removeAdvisorFromWorkshop(readId("Workshop ID: "), readId("Advisor ID: "));
                System.out.println("Advisor removed from the workshop.");
                break;
            case 11: report(system.cancelEvent(readId("Event ID: ")), "Event cancelled."); break;
            case 12: print(system.getEvents()); break;
            case 13: print(system.getAdvisors()); print(system.getLocations()); break;
            case 14: System.out.println("Goodbye!"); break;
        }
    }

    private static void addStudent() {
        int id = readId("Student ID: ");
        if (system.findStudent(id) != null) {
            System.out.println("This ID is already used.");
            return;
        }
        system.addStudent(new Student(id, readText("Name: "), readText("Email: "), readText("Major: ")));
        System.out.println("Student added.");
    }

    private static void showSchedule() {
        Student student = system.findStudent(readId("Student ID: "));
        if (student == null)
            System.out.println("Not found.");
        else
            print(system.getEventsOf(student));
    }

    private static void scheduleMeeting() throws SchedulingException {
        int advisorId = readId("Advisor ID: ");
        int studentId = readId("Student ID: ");
        int id = system.scheduleMeeting(readTimeSlot(), advisorId, studentId);
        System.out.println("Meeting scheduled with ID " + id + ".");
    }

    private static void scheduleWorkshop() throws SchedulingException {
        String title = readText("Title: ");
        int locationId = readId("Location ID: ");
        int[] advisorIds = readIds("Advisor IDs separated by spaces: ");
        int[] studentIds = readIds("Student IDs separated by spaces: ");
        int id = system.scheduleWorkshop(title, readTimeSlot(), locationId, advisorIds, studentIds);
        System.out.println("Workshop scheduled with ID " + id + ".");
    }

    private static void print(LinkedList<?> list) {
        if (list.empty())
            System.out.println("Nothing found.");
        else
            list.printList();
    }

    private static void report(boolean done, String message) {
        System.out.println(done ? message : "Not found.");
    }

    // ---------- Reading input: every method asks again until the input is valid ----------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {  // the input was closed
            System.out.println("\nGoodbye!");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    private static String readText(String prompt) {
        String text = readLine(prompt);
        while (text.isEmpty())
            text = readLine(prompt);
        return text;
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt));
                if (value >= min && value <= max)
                    return value;
            } catch (NumberFormatException e) {
                // not a number: ask again below
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    private static int readId(String prompt) {
        return readInt(prompt, 1, Integer.MAX_VALUE);
    }

    private static int[] readIds(String prompt) {
        while (true) {
            try {
                return CsvLoader.numbers(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter numbers separated by spaces.");
            }
        }
    }

    private static TimeSlot readTimeSlot() {
        while (true) {
            try {
                IDateTime start = DateTime.parse(readLine("Start (MM/DD/YYYY HH:MM): "));
                IDateTime end = DateTime.parse(readLine("End (MM/DD/YYYY HH:MM): "));
                return new TimeSlot(start, end);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + ". Please try again.");
            }
        }
    }
}
