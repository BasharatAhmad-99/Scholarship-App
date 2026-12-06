package model;

/** The student who applies. Only keeps the data needed for the eligibility check. */
public class Student {
    private final String rollNo;
    private final String name;
    private final double cgpa;
    private final double familyIncome;

    public Student(String rollNo, String name, double cgpa, double familyIncome) {
        this.rollNo = rollNo;
        this.name = name;
        this.cgpa = cgpa;
        this.familyIncome = familyIncome;
    }

    public String getRollNo()       { return rollNo; }
    public String getName()         { return name; }
    public double getCgpa()         { return cgpa; }
    public double getFamilyIncome() { return familyIncome; }
}
