
package org.example;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class StudentTest {

    @Test
    void testSetGradeValid() {
        Student s = new Student(1, "Ali", 0);
        s.setGrade(85.5);
        assertEquals(85.5, s.getGrade(), 0.001);
    }

    @Test
    void testSetGradeInvalidLow() {
        Student s = new Student(2, "Ayşe", 70);
        assertThrows(IllegalArgumentException.class, () -> s.setGrade(-5));
    }

    @Test
    void testSetGradeInvalidHigh() {
        Student s = new Student(3, "Can", 80);
        assertThrows(IllegalArgumentException.class, () -> s.setGrade(150));
    }

    @Test
    void testSetGradeBoundaryZero() {
        Student s = new Student(10, "S", 50);
        s.setGrade(0);
        assertEquals(0.0, s.getGrade(), 0.001);
    }

    @Test
    void testSetGradeBoundary100() {
        Student s = new Student(11, "T", 50);
        s.setGrade(100);
        assertEquals(100.0, s.getGrade(), 0.001);
    }

    @Test
    void testSetGradeThrowsKeepsOld() {
        Student s = new Student(12, "U", 50);
        assertThrows(IllegalArgumentException.class, () -> s.setGrade(200));
        assertEquals(50, s.getGrade(), 0.001);
    }


    @ParameterizedTest
    @ValueSource(doubles = {59.9, 60.0, 75.0, 100.0})
    void testHasPassed(double grade) {
        Student s = new Student(4, "Deniz", grade);
        boolean expected = grade >= 60.0;
        assertEquals(expected, s.hasPassed());
    }

    @Test
    void testHasPassedEdgeCase() {
        Student s = new Student(7, "Selin", 59.99);
        assertFalse(s.hasPassed(), "The grade of 59.99 must be below the passing limit.");
    }


    @Test
    void testMultipleAssertions() {
        Student s = new Student(5, "Efe", 90);
        assertAll("student properties",
                () -> assertEquals(5, s.getId()),
                () -> assertEquals("Efe", s.getName()),
                () -> assertEquals(90, s.getGrade())
        );
    }
}