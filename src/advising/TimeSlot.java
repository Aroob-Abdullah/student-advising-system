package advising;

/** A half-open period of time: [start, end). */
public class TimeSlot implements Comparable<TimeSlot> {

    private final IDateTime start;
    private final IDateTime end;

    public TimeSlot(IDateTime start, IDateTime end) {
        if (start.compareTo(end) >= 0)
            throw new IllegalArgumentException("The end must be after the start");
        this.start = start;
        this.end = end;
    }

    public IDateTime getStart() { return start; }

    public IDateTime getEnd() { return end; }

    /** Returns 0 if the two slots overlap, so a tree of slots finds conflicts by itself. */
    @Override
    public int compareTo(TimeSlot other) {
        if (end.compareTo(other.start) <= 0)
            return -1;
        if (start.compareTo(other.end) >= 0)
            return 1;
        return 0;
    }

    @Override
    public String toString() {
        return start.format() + " - " + end.format();
    }
}
