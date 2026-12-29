package advising;

import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static final AdvisingSystem system = new AdvisingSystem();

    public static void main(String[] args) {
        System.out.println("Welcome to the Student Advising System!");
        if (system.loadStudentsFromCSV("data/students.csv"))
            system.loadEventsFromCSV("data/events.csv");

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ", 1, 8);
            switch (choice) {
                case 1: addStudent(); break;
                case 2: searchStudents(); break;
                case 3: deleteStudent(); break;
                case 4: scheduleEvent(); break;
                case 5: printEventDetails(); break;
                case 6: system.printStudentsByPartialName(readText("Enter all or part of the name: ")); break;
                case 7: system.printAllEventsAlphabetically(); break;
                case 8: System.out.println("Goodbye!"); break;
            }
        } while (choice != 8);
    }

    private static void printMenu() {
        System.out.println("\nPlease choose an option:");
        System.out.println("1. Add a student");
        System.out.println("2. Search for a student");
        System.out.println("3. Delete a student");
        System.out.println("4. Schedule a meeting/workshop");
        System.out.println("5. Print meeting/workshop details");
        System.out.println("6. Print students by name");
        System.out.println("7. Print all meetings/workshops alphabetically");
        System.out.println("8. Exit");
    }

    // ---------- Menu options ----------

    private static void addStudent() {
        String name = readText("Enter the student's name: ");
        int id = readInt("Enter the student's ID: ", 1, Integer.MAX_VALUE);
        if (system.searchStudentById(id) != null) {
            System.out.println("This ID is already used.");
            return;
        }
        String email = readText("Enter the student's email address: ");
        String major = readText("Enter the student's major: ");
        int yearLevel = readInt("Enter the student's year level: ", 1, 10);
        String notes = readLine("Enter any notes for the student: ");

        system.addStudent(new Student(id, name, email, major, yearLevel, notes));
        System.out.println("Student added successfully!");
    }

    private static void searchStudents() {
        System.out.println("Search by:");
        System.out.println("1. Name");
        System.out.println("2. Student ID");
        System.out.println("3. Email");
        System.out.println("4. Major");
        System.out.println("5. Year level");
        switch (readInt("Enter your choice: ", 1, 5)) {
            case 1: system.printStudentsByName(readText("Enter the student's name: ")); break;
            case 2: printStudent(system.searchStudentById(readId())); break;
            case 3: printStudent(system.searchStudentByEmail(readText("Enter the student's email: "))); break;
            case 4: system.printStudentsByMajor(readText("Enter the major: ")); break;
            case 5: system.printStudentsByYearLevel(readInt("Enter the year level: ", 1, 10)); break;
        }
    }

    private static void printStudent(IStudent student) {
        System.out.println(student == null ? "No students found." : student);
    }

    private static void deleteStudent() {
        if (system.deleteStudent(readId()))
            System.out.println("Student deleted successfully!");
        else
            System.out.println("Student not found.");
    }

    private static void scheduleEvent() {
        System.out.println("Enter type:");
        System.out.println("1. Workshop");
        System.out.println("2. Meeting");
        boolean isWorkshop = readInt("Enter your choice: ", 1, 2) == 1;

        String title = readText("Enter the title: ");
        String[] names = isWorkshop
                ? readText("Enter student names separated by a comma: ").split(",")
                : new String[] { readText("Enter the student's name: ") };

        int[] ids = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            IStudent student = chooseStudent(names[i].trim());
            if (student == null)
                return;
            ids[i] = student.getStudentId();
        }

        IDateTime start = readDateTime("Enter the start (MM/DD/YYYY HH:MM): ");
        IDateTime end = readDateTime("Enter the end (MM/DD/YYYY HH:MM): ");
        String location = readText("Enter the location: ");

        boolean scheduled = isWorkshop
                ? system.scheduleWorkshop(title, start, end, location, ids)
                : system.scheduleMeeting(title, start, end, location, ids[0]);
        if (scheduled)
            System.out.println((isWorkshop ? "Workshop" : "Meeting") + " scheduled successfully!");
        else
            System.out.println("Nothing was scheduled.");
    }

    /** Finds a student by name, and asks for the ID when several students share the name. */
    private static IStudent chooseStudent(String name) {
        LinkedList<IStudent> matches = system.searchStudentsByName(name);
        if (matches.empty()) {
            System.out.println("Student not found: " + name);
            return null;
        }
        matches.findFirst();
        if (matches.getSize() == 1)
            return matches.retrieve();

        System.out.println("Several students are named " + name + ":");
        while (matches.retrieve() != null) {
            IStudent student = matches.retrieve();
            System.out.println("  " + student.getStudentId() + " - " + student.getMajor()
                    + ", year " + student.getYearLevel());
            matches.findNext();
        }
        int id = readId();
        matches.findFirst();
        while (matches.retrieve() != null) {
            if (matches.retrieve().getStudentId() == id)
                return matches.retrieve();
            matches.findNext();
        }
        System.out.println("This ID is not in the list.");
        return null;
    }

    private static void printEventDetails() {
        System.out.println("Search by:");
        System.out.println("1. Student name");
        System.out.println("2. Workshop/Meeting title");
        if (readInt("Enter your choice: ", 1, 2) == 1)
            system.printEventDetailsByStudentName(readText("Enter the student's name: "));
        else
            system.printEventDetailsByTitle(readText("Enter the title: "));
    }

    // ---------- Reading input ----------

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
            text = readLine("This can't be empty. " + prompt);
        return text;
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt));
                if (value >= min && value <= max)
                    return value;
            } catch (NumberFormatException e) {
                // not a number, ask again below
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    private static int readId() {
        return readInt("Enter the student's ID: ", 1, Integer.MAX_VALUE);
    }

    private static IDateTime readDateTime(String prompt) {
        while (true) {
            try {
                return DateTime.parse(readLine(prompt));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + ". Please try again.");
            }
        }
    }
}
