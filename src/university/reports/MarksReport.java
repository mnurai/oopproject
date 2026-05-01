package university.reports;

import java.io.*;
import java.util.*;

import university.academic.Course;
import university.academic.Enrollment;

/**
 * 
 */
public class MarksReport extends Report {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor
     */
    public MarksReport() {
        super();
        this.title = "Marks Report";
        this.enrollments = new ArrayList<>();
    }

    /**
     * 
     */
    private List<Enrollment> enrollments;


    /**
     * @param course 
     * @return
     */
    public double calculateAverage(Course course) {
        List<Double> marks = getMarks(course);
        if (marks.isEmpty()) return 0.0d;
        return marks.stream().mapToDouble(Double::doubleValue).average().orElse(0.0d);
    }

    /**
     * @param course 
     * @return
     */
    public double calculateMedian(Course course) {
        List<Double> marks = getMarks(course);
        if (marks.isEmpty()) return 0.0d;
        Collections.sort(marks);
        int middle = marks.size() / 2;
        if (marks.size() % 2 == 1) return marks.get(middle);
        return (marks.get(middle - 1) + marks.get(middle)) / 2.0;
    }

    /**
     * @param course 
     * @return
     */
    public int countPassed(Course course) {
        return (int) course.getApprovedEnrollments().stream()
                .filter(enrollment -> enrollment.getMark() != null)
                .filter(enrollment -> enrollment.getMark().isPassed())
                .count();
    }

    /**
     * @param course 
     * @return
     */
    public int countFailed(Course course) {
        return (int) course.getApprovedEnrollments().stream()
                .filter(enrollment -> enrollment.getMark() != null)
                .filter(enrollment -> !enrollment.getMark().isPassed())
                .count();
    }

    public String generateFor(Course course) {
        content = "Course: " + course + "\n" +
                "Average: " + calculateAverage(course) + "\n" +
                "Median: " + calculateMedian(course) + "\n" +
                "Passed: " + countPassed(course) + "\n" +
                "Failed: " + countFailed(course);
        return content;
    }

    private List<Double> getMarks(Course course) {
        return course.getApprovedEnrollments().stream()
                .filter(enrollment -> enrollment.getMark() != null)
                .map(enrollment -> enrollment.getMark().getTotal())
                .collect(java.util.stream.Collectors.toList());
    }

}
