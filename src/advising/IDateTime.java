package advising;

/** A date and time, compared chronologically. */
public interface IDateTime extends Comparable<IDateTime> {
    int getYear();
    int getMonth();
    int getDay();
    int getHour();
    int getMinute();

    /** Formats as MM/DD/YYYY HH:MM. */
    String format();
}
