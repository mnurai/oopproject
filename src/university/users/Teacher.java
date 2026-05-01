package university.users;

import university.academic.Course;
import university.academic.Enrollment;
import university.academic.Mark;
import university.exceptions.InvalidInputException;
import university.validation.InputValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Teacher extends Employee {
    private static final long serialVersionUID = 1L;

    private TeacherTitle title;
    private List<Course> courses;

    public Teacher(String id, String username, String password, 
    		String email, String position, university.academic.Department department, 
    		TeacherTitle title) {
        super(id, username, password, email, position, department);
        this.title = title;
        this.courses = new ArrayList<>();
    }

    public void assignCourse(Course c) {
        if (!courses.contains(c)) courses.add(c);
    }

    public TeacherTitle getTitle() { return title; }
    public List<Course> getCourses() { return courses; }

    @Override
    public void executeMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n--- Teacher Menu ---");
            System.out.println("1. View My Courses");
            System.out.println("2. Put Marks");
            System.out.println("3. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 3);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }
            if (choice.equals("3")) break;

            try {
                if (choice.equals("1")) {
                    for (Course c : courses) {
                        System.out.println(c.getCourseCode() + " - " + c.getCourseName());
                    }
                } else if (choice.equals("2")) {
                    String code = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    Course c = courses.stream().filter(crs -> crs.getCourseCode().equals(code)).findFirst().orElse(null);
                    if (c != null) {
                        String sId = InputValidator.readIdentifier(scanner, "Enter Student ID: ", "Student ID");
                        Student s = c.getRegisteredStudents().stream().filter(st -> st.getId().equals(sId)).findFirst().orElse(null);
                        if (s != null) {
                            double att1 = InputValidator.readDoubleInRange(scanner,
                                    "Enter Attestation 1 (0-30): ", "Attestation 1", 0, 30);
                            double att2 = InputValidator.readDoubleInRange(scanner,
                                    "Enter Attestation 2 (0-30): ", "Attestation 2", 0, 30);
                            double fe = InputValidator.readDoubleInRange(scanner,
                                    "Enter Final Exam (0-40): ", "Final exam", 0, 40);
                            
                            Enrollment targetEnrollment = null;
                            for (Enrollment e : s.getTranscript().getRecords()) {
                                if (e.getCourse().equals(c)) {
                                    targetEnrollment = e;
                                    break;
                                }
                            }
                            
                            if (targetEnrollment != null) {
                                Mark m = targetEnrollment.getMark();
                                if (m == null) {
                                    m = new Mark(att1, att2, fe);
                                    targetEnrollment.setMark(m);
                                } else {
                                    m.setAttestation1(att1);
                                    m.setAttestation2(att2);
                                    m.setFinalExam(fe);
                                }
                                if (!m.isPassed()) {
                                    s.addFail();
                                }
                                System.out.println("Mark updated.");
                            } else {
                                System.out.println("Student has no active enrollment record for this course.");
                            }
                        } else {
                            System.out.println("Student not found in this course.");
                        }
                    } else {
                        System.out.println("You are not teaching this course.");
                    }
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }
}
