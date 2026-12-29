package advising;

public abstract class Person {

    private final int id;
    private final String name;
    private final String email;
    private final Schedule schedule = new Schedule();

    protected Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public String getEmail() { return email; }

    public Schedule getSchedule() { return schedule; }

    @Override
    public String toString() {
        return id + " | " + name + " | " + email;
    }
}
