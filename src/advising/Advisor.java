package advising;

public class Advisor extends Person {

    private final Location office;

    public Advisor(int id, String name, String email, Location office) {
        super(id, name, email);
        this.office = office;
    }

    public Location getOffice() { return office; }

    @Override
    public String toString() {
        return super.toString() + " | Office: " + office.getName();
    }
}
