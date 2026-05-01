package university.academic;

import university.users.Student;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Transcript implements Serializable {
    private static final long serialVersionUID = 1L;

    private Student student;
    private List<Enrollment> records;
    private double gpa;
    private int totalCredits;

    public Transcript(Student student) {
        this.student = student;
        this.records = new ArrayList<>();
        this.gpa = 0.0;
        this.totalCredits = 0;
    }

    public List<Enrollment> getRecords() { return records; }
    public double getGpa() { return gpa; }
    public int getTotalCredits() { return totalCredits; }

    public void addRecord(Enrollment enrollment) {
        if (!records.contains(enrollment)) records.add(enrollment);
        calculateGPA();
    }

    public double calculateGPA() {
        double totalPoints = 0;
        int credits = 0;
        for (Enrollment e : records) {
            if (e.getMark() != null) {
                double points = e.getMark().getTotal();
                // Simple 4.0 conversion logic based on points out of 100
                double gpaPoints = (points >= 50) ? (points / 25.0) : 0.0; 
                totalPoints += gpaPoints * e.getCourse().getCredits();
                credits += e.getCourse().getCredits();
            }
        }
        this.totalCredits = credits;
        this.gpa = credits > 0 ? totalPoints / credits : 0.0;
        return gpa;
    }

    @Override
    public String toString() {
        return "Transcript{" +
                "student=" + student.getName() +
                ", gpa=" + calculateGPA() +
                ", records=" + records.size() +
                '}';
    }
}
