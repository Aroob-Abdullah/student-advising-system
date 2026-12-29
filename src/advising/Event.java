package advising;

public abstract class Event implements IEvent {

    private final int eventId;
    private String title;
    private final IDateTime startDateTime;
    private final IDateTime endDateTime;
    private String location;

    protected Event(int eventId, String title, IDateTime startDateTime,
                    IDateTime endDateTime, String location) {
        this.eventId = eventId;
        this.title = title;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.location = location;
    }

    @Override
    public int getEventId() { return eventId; }

    @Override
    public String getTitle() { return title; }

    @Override
    public void setTitle(String title) { this.title = title; }

    @Override
    public IDateTime getStartDateTime() { return startDateTime; }

    @Override
    public IDateTime getEndDateTime() { return endDateTime; }

    @Override
    public String getLocation() { return location; }

    @Override
    public void setLocation(String location) { this.location = location; }

    @Override
    public boolean overlaps(IDateTime start, IDateTime end) {
        return start.compareTo(endDateTime) < 0 && end.compareTo(startDateTime) > 0;
    }

    @Override
    public int compareTo(IEvent other) {
        return title.compareToIgnoreCase(other.getTitle());
    }

    @Override
    public String toString() {
        return "\nTitle: " + title +
               "\nEvent ID: " + eventId +
               "\nStart: " + startDateTime.format() +
               "\nEnd: " + endDateTime.format() +
               "\nLocation: " + location;
    }
}
