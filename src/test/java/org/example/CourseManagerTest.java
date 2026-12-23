package org.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class CourseManagerTest {

    @Test
    void testAddStudentToCourse() {
        Course c = new Course("Math", 2);
        Student s = new Student(1, "Ali", 90);
        assertTrue(c.addStudent(s));
        assertEquals(1, c.getStudentCount());
        assertEquals("Math", c.getName());
    }


    @Test
    void testAddMultipleStudentsCount() {
        Course c = new Course("Many", 5);
        c.addStudent(new Student(1,"A",70));
        c.addStudent(new Student(2,"B",80));
        c.addStudent(new Student(3,"C",90));
        assertEquals(3, c.getStudentCount());
    }

    @Test
    void testAddStudentWhenFull() {
        Course c = new Course("Science", 1);
        Student s1 = new Student(1, "Ali", 80);
        Student s2 = new Student(2, "Veli", 70);
        c.addStudent(s1);
        assertFalse(c.addStudent(s2));
    }

    @Test
    void testRemoveStudent() {
        Course c = new Course("Physics", 3);
        Student s = new Student(3, "Ayşe", 85);
        c.addStudent(s);
        assertTrue(c.removeStudent(s));
        assertEquals(0, c.getStudentCount());
    }

    @Test
    void testRemoveStudentNotPresent() {
        Course c = new Course("C", 2);
        assertFalse(c.removeStudent(new Student(99, "Ghost", 0)));
    }

    @Test
    void testGetStudentCountAfterRemove() {
        Course c = new Course("R", 3);
        Student s1 = new Student(1,"A",60);
        Student s2 = new Student(2,"B",70);
        c.addStudent(s1);
        c.addStudent(s2);
        c.removeStudent(s1);
        assertEquals(1, c.getStudentCount());
    }


    @Test
    void testGetAverage() {
        Course c = new Course("History", 3);
        c.addStudent(new Student(1, "Ali", 80));
        c.addStudent(new Student(2, "Ayşe", 100));
        assertEquals(90.0, c.getAverage(), 0.001);
    }

    @Test
    void testGetAverageEmpty() {
        Course c = new Course("EmptyCourse", 2);
        assertEquals(0.0, c.getAverage());
    }

    @Test
    void testGetAveragePrecision() {
        Course c = new Course("Prec", 3);
        c.addStudent(new Student(1,"A",80));
        c.addStudent(new Student(2,"B",81));
        c.addStudent(new Student(3,"C",84));
        assertEquals((80+81+84)/3.0, c.getAverage(), 0.001);
    }


    // --- StudentManager test part ---

    @Test
    void testAddAndFindCourse() {
        StudentManager sm = new StudentManager();
        Course c = new Course("Math", 2);
        sm.addCourse(c);
        assertNotNull(sm.findCourse("Math"));
        assertNull(sm.findCourse("History"));
    }

    @Test
    void testFindCourseCaseInsensitive() {
        StudentManager sm = new StudentManager();
        Course c = new Course("Math", 2);
        sm.addCourse(c);
        assertNotNull(sm.findCourse("math"));
        assertNotNull(sm.findCourse("MATH"));
    }


    @Test
    void testRegisterStudentSuccessfully() {
        StudentManager sm = new StudentManager();
        Course c = new Course("Programming", 2);
        sm.addCourse(c);
        Student s = new Student(1, "Ali", 90);
        assertTrue(sm.registerStudent("Programming", s));
    }

    @Test
    void testRegisterStudentCourseFull() {
        StudentManager sm = new StudentManager();
        Course c = new Course("Limited", 1);
        sm.addCourse(c);
        assertTrue(sm.registerStudent("Limited", new Student(1,"A",90)));
        assertFalse(sm.registerStudent("Limited", new Student(2,"B",80)));
    }


    @Test
    void testRegisterStudentCourseNotFound() {
        StudentManager sm = new StudentManager();
        Student s = new Student(2, "Veli", 80);
        assertThrows(IllegalArgumentException.class,
                () -> sm.registerStudent("Nonexistent", s));
    }

    @Test
    void testOverallAverageSingleCourse() {
        StudentManager sm = new StudentManager();
        Course c = new Course("Only", 2);
        c.addStudent(new Student(1,"A",75));
        sm.addCourse(c);
        assertEquals(75.0, sm.getOverallAverage(), 0.001);
    }


    @Test
    void testOverallAverageMultipleCourses() {
        StudentManager sm = new StudentManager();

        Course c1 = new Course("Math", 2);
        c1.addStudent(new Student(1, "Ali", 80));
        c1.addStudent(new Student(2, "Veli", 100));

        Course c2 = new Course("Science", 2);
        c2.addStudent(new Student(3, "Ayşe", 60));
        c2.addStudent(new Student(4, "Can", 70));

        sm.addCourse(c1);
        sm.addCourse(c2);

        assertEquals(77.5, sm.getOverallAverage(), 0.001);
    }

    @Test
    void testOverallAverageNoCourses() {
        StudentManager sm = new StudentManager();
        assertEquals(0.0, sm.getOverallAverage());
    }

    @Test
    void testCourseEmptyStudentCountZero() {
        Course c = new Course("Empty", 2);
        assertEquals(0, c.getStudentCount());
    }

    @Test
    void testStudentGettersSimple() {
        Student s = new Student(99, "Zeynep", 88.5);
        assertEquals(99, s.getId());
        assertEquals("Zeynep", s.getName());
        assertEquals(88.5, s.getGrade(), 0.001);
    }


}
