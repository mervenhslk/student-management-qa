package org.example;  //white-box registrStudentAdvancet method

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AdvancedRegistrationTest {

    // P1: COURSE_NOT_FOUND (c == null)
    @Test
    void registerCourseNotFound() {
        StudentManager sm = new StudentManager();
        Student s = new Student(1,"Ali", 90);
        assertEquals(StudentManager.RegisterResult.COURSE_NOT_FOUND,
                sm.registerStudentAdvanced("NoSuch", s));
    }

    // P2: STUDENT_NOT_ELIGIBLE (s == null)
    @Test
    void registerStudentNull() {
        StudentManager sm = new StudentManager();
        Course c = new Course("C1", 2);
        sm.addCourse(c);
        assertEquals(StudentManager.RegisterResult.STUDENT_NOT_ELIGIBLE,
                sm.registerStudentAdvanced("C1", null));
    }

    // P3: ALREADY_REGISTERED (c.containsStudent(s) == true)
    @Test
    void registerAlreadyRegistered() {
        StudentManager sm = new StudentManager();
        Course c = new Course("C1", 2);
        sm.addCourse(c);
        Student s = new Student(1,"A", 90);
        c.addStudent(s);
        assertEquals(StudentManager.RegisterResult.ALREADY_REGISTERED,
                sm.registerStudentAdvanced("C1", s));
    }


    // P4: STUDENT_NOT_ELIGIBLE (hasPassed == false)
    @Test
    void registerStudentNotPassed() {
        StudentManager sm = new StudentManager();
        Course c = new Course("C1", 2);
        sm.addCourse(c);
        Student s = new Student(1,"A", 50); // not passed
        assertEquals(StudentManager.RegisterResult.STUDENT_NOT_ELIGIBLE,
                sm.registerStudentAdvanced("C1", s));
    }


    // P5: COURSE_FULL (addStudent(s) returns false)
    @Test
    void registerCourseFull() {
        StudentManager sm = new StudentManager();
        Course c = new Course("C1", 1);
        sm.addCourse(c);
        c.addStudent(new Student(2,"B",90)); // fills
        Student s = new Student(1,"A", 90);
        assertEquals(StudentManager.RegisterResult.COURSE_FULL,
                sm.registerStudentAdvanced("C1", s));
    }

    // P6: SUCCESS (all false → addStudent true)
    @Test
    void registerSuccess() {
        StudentManager sm = new StudentManager();
        Course c = new Course("C1", 2);
        sm.addCourse(c);
        Student s = new Student(1,"A", 90);
        assertEquals(StudentManager.RegisterResult.SUCCESS,
                sm.registerStudentAdvanced("C1", s));
        assertEquals(1, c.getStudentCount());
    }
}