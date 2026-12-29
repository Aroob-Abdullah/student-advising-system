package advising;

/** Events that do not overlap, reachable by time slot or by event ID. */
public class Schedule {

    private final Map<TimeSlot, Integer> idBySlot = new AVLMap<>();
    private final Map<Integer, TimeSlot> slotById = new AVLMap<>();

    public boolean conflicts(TimeSlot slot) {
        return idBySlot.contains(slot);
    }

    public boolean add(int eventId, TimeSlot slot) {
        if (slotById.contains(eventId) || conflicts(slot))
            return false;
        idBySlot.insert(slot, eventId);
        slotById.insert(eventId, slot);
        return true;
    }

    public boolean remove(int eventId) {
        TimeSlot slot = slotById.get(eventId);
        if (slot == null)
            return false;
        idBySlot.remove(slot);
        slotById.remove(eventId);
        return true;
    }

    /** Event IDs in chronological order. */
    public LinkedList<Integer> getEventIds() {
        return idBySlot.getValues();
    }
}
