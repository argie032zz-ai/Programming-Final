public class Subject {
    private final String name;
    private final double units;
    private final double grade;

    public Subject(String name, double units, double grade) {
        this.name = name;
        this.units = units;
        this.grade = grade;
    }

    public String getName()  { return name; }
    public double getUnits() { return units; }
    public double getGrade() { return grade; }

    public double getWeightedGrade() { return grade * units; }
}
