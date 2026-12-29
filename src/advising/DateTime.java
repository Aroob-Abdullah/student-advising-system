package advising;

/** Immutable date and time. Invalid values throw IllegalArgumentException. */
public class DateTime implements IDateTime {

    private final int year;
    private final int month;
    private final int day;
    private final int hour;
    private final int minute;

    public DateTime(int year, int month, int day, int hour, int minute) {
        if (year < 1)
            throw new IllegalArgumentException("Invalid year: " + year);
        if (month < 1 || month > 12)
            throw new IllegalArgumentException("Invalid month: " + month);
        if (day < 1 || day > daysInMonth(year, month))
            throw new IllegalArgumentException("Invalid day: " + day);
        if (hour < 0 || hour > 23)
            throw new IllegalArgumentException("Invalid hour: " + hour);
        if (minute < 0 || minute > 59)
            throw new IllegalArgumentException("Invalid minute: " + minute);

        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;
    }

    /** Reads text in the format MM/DD/YYYY HH:MM. */
    public static DateTime parse(String text) {
        String trimmed = text.trim();
        if (!trimmed.matches("\\d{1,2}/\\d{1,2}/\\d{4} +\\d{1,2}:\\d{2}"))
            throw new IllegalArgumentException("Expected MM/DD/YYYY HH:MM");

        String[] parts = trimmed.split("[/: ]+");
        int month = Integer.parseInt(parts[0]);
        int day = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
        int hour = Integer.parseInt(parts[3]);
        int minute = Integer.parseInt(parts[4]);
        return new DateTime(year, month, day, hour, minute);
    }

    private static int daysInMonth(int year, int month) {
        if (month == 2) {
            boolean leap = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0);
            return leap ? 29 : 28;
        }
        return month == 4 || month == 6 || month == 9 || month == 11 ? 30 : 31;
    }

    @Override
    public int getYear() { return year; }

    @Override
    public int getMonth() { return month; }

    @Override
    public int getDay() { return day; }

    @Override
    public int getHour() { return hour; }

    @Override
    public int getMinute() { return minute; }

    @Override
    public String format() {
        return String.format("%02d/%02d/%04d %02d:%02d", month, day, year, hour, minute);
    }

    @Override
    public int compareTo(IDateTime other) {
        if (year != other.getYear()) return year - other.getYear();
        if (month != other.getMonth()) return month - other.getMonth();
        if (day != other.getDay()) return day - other.getDay();
        if (hour != other.getHour()) return hour - other.getHour();
        return minute - other.getMinute();
    }

    @Override
    public String toString() {
        return format();
    }
}
