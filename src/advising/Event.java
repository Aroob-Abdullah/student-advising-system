package advising;

public abstract class Event {

    private final int id;
    private final String title;
    private final TimeSlot timeSlot;
    private final Location location;

    protected Event(int id, String title, TimeSlot timeSlot, Location location) {
        this.id = id;
        this.title = title;
        this.timeSlot = timeSlot;
        this.location = location;
    }

    public int getId() { return id; }

    public String getTitle() { return title; }

    public TimeSlot getTimeSlot() { return timeSlot; }

    public Location getLocation() { return location; }

    @Override
    public String toString() {
        return id + " | " + title + " | " + timeSlot + " | " + location.getName();
    }
}
