package advising;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/** Fills an AdvisingSystem from the CSV files of a folder. Invalid rows are reported and skipped. */
public class CsvLoader {

    private final AdvisingSystem system;

    public CsvLoader(AdvisingSystem system) {
        this.system = system;
    }

    public void loadAll(String folder) {
        // the order matters: advisors need offices, and events need everything else
        loadFile(folder + "/locations.csv");
        loadFile(folder + "/advisors.csv");
        loadFile(folder + "/students.csv");
        loadFile(folder + "/meetings.csv");
        loadFile(folder + "/workshops.csv");
    }

    private void loadFile(String path) {
        try (Scanner reader = new Scanner(new File(path), "UTF-8")) {
            if (reader.hasNextLine())
                reader.nextLine();  // header
            while (reader.hasNextLine()) {
                String row = reader.nextLine().trim();
                if (row.isEmpty())
                    continue;
                try {
                    loadRow(path, row.split(" *, *"));
                } catch (SchedulingException | RuntimeException e) {
                    System.out.println("Skipped \"" + row + "\": " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + path);
        }
    }

    private void loadRow(String path, String[] f) throws SchedulingException {
        if (path.endsWith("locations.csv")) {          // id,name,type,capacity
            check(system.addLocation(new Location(number(f[0]), f[1],
                    Location.Type.valueOf(f[2].toUpperCase()), number(f[3]))));
        } else if (path.endsWith("advisors.csv")) {    // id,name,email,office_id
            Location office = system.findLocation(number(f[3]));
            if (office == null)
                throw new IllegalArgumentException("office not found");
            check(system.addAdvisor(new Advisor(number(f[0]), f[1], f[2], office)));
        } else if (path.endsWith("students.csv")) {    // id,name,email,major
            check(system.addStudent(new Student(number(f[0]), f[1], f[2], f[3])));
        } else if (path.endsWith("meetings.csv")) {    // advisor_id,student_id,start,end
            system.scheduleMeeting(slot(f[2], f[3]), number(f[0]), number(f[1]));
        } else {                                       // title,location_id,advisor_ids,student_ids,start,end
            system.scheduleWorkshop(f[0], slot(f[4], f[5]), number(f[1]), numbers(f[2]), numbers(f[3]));
        }
    }

    private void check(boolean added) {
        if (!added)
            throw new IllegalArgumentException("repeated ID");
    }

    private int number(String text) { return Integer.parseInt(text); }

    private TimeSlot slot(String start, String end) {
        return new TimeSlot(DateTime.parse(start), DateTime.parse(end));
    }

    /** Reads IDs separated by spaces, such as "1001 1003". */
    static int[] numbers(String text) {
        if (text.trim().isEmpty())
            return new int[0];
        String[] parts = text.trim().split(" +");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++)
            result[i] = Integer.parseInt(parts[i]);
        return result;
    }
}
