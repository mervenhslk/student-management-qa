package org.example;
import java.util.ArrayList;
import java.util.List;

public class StudentManager {
    private List<Course> courses = new ArrayList<>();

    public void addCourse(Course c) {
        courses.add(c);
    }

    public Course findCourse(String name) {
        for (Course c : courses)
            if (c.getName().equalsIgnoreCase(name))
                return c;
        return null;
    }

    public boolean registerStudent(String courseName, Student s) {
        Course c = findCourse(courseName);
        if (c == null) throw new IllegalArgumentException("Course not found");
        return c.addStudent(s);
    }

    public double getOverallAverage() {
        double total = 0;
        int count = 0;
        for (Course c : courses) {
            total += c.getAverage();
            count++;
        }
        return count == 0 ? 0 : total / count;
    }

    // --- Yeni kısım: RegisterResult enum ve registerStudentAdvanced ---
    public enum RegisterResult {
        SUCCESS, COURSE_NOT_FOUND, COURSE_FULL, ALREADY_REGISTERED, STUDENT_NOT_ELIGIBLE
    }

    /**
     * Gelişmiş kayıt metodu: birden fazla karar içerir.
     * Adımlar: course var mı, student null mu, duplicate mi, student passed mı, add başarılı mı
     */
    public RegisterResult registerStudentAdvanced(String courseName, Student s) {
        Course c = findCourse(courseName);
        if (c == null) return RegisterResult.COURSE_NOT_FOUND;           // karar 1

        if (s == null) return RegisterResult.STUDENT_NOT_ELIGIBLE;       // karar 2

        if (c.containsStudent(s)) return RegisterResult.ALREADY_REGISTERED; // karar 3

        if (!s.hasPassed()) return RegisterResult.STUDENT_NOT_ELIGIBLE;  // karar 4

        boolean added = c.addStudent(s); // addStudent capacity kontrolü yapar
        if (!added) return RegisterResult.COURSE_FULL;                   // karar 5

        return RegisterResult.SUCCESS;
    }
}



