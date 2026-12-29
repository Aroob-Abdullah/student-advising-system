package advising;

/** An advisor's office, a room for workshops, or an online link. */
public class Location {

    public enum Type { OFFICE, ROOM, ONLINE }

    private final int id;
    private final String name;
    private final Type type;
    private final int capacity;
    private final Schedule schedule = new Schedule();

    public Location(int id, String name, Type type, int capacity) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public Type getType() { return type; }

    public Schedule getSchedule() { return schedule; }

    /** Workshops can take place in a room or online, but not in an office. */
    public boolean acceptsWorkshops() {
        return type != Type.OFFICE;
    }

    /** An online location has no limit. */
    public boolean hasSpaceFor(int people) {
        return type == Type.ONLINE || people <= capacity;
    }

    /** An online location can host several events at the same time. */
    public boolean isBusy(TimeSlot slot) {
        return type != Type.ONLINE && schedule.conflicts(slot);
    }

    @Override
    public String toString() {
        String text = id + " | " + name + " | " + type.name().toLowerCase();
        return type == Type.ROOM ? text + " for " + capacity : text;
    }
}
