package org.example;  //white-box test addStudentValidated

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CourseValidatedTest {

    @Test
    void addNullStudentReturnsFalse() {
        Course c = new Course("C", 2);
        assertFalse(c.addStudentValidated(null));
    }

    @Test
    void addStudentWhenFullReturnsFalse() {
        Course c = new Course("C", 1);
        c.addStudentValidated(new Student(1,"A", 90));
        assertFalse(c.addStudentValidated(new Student(2,"B", 80)));
    }

    @Test
    void addDuplicateStudentReturnsFalse() {
        Course c = new Course("C", 3);
        Student s = new Student(1,"A", 90);
        c.addStudentValidated(s);
        assertFalse(c.addStudentValidated(new Student(1,"A-clone", 90)));
    }

    @Test
    void addStudentInvalidGradeStillReturnsTrue() {
        Course c = new Course("Math", 2);

        // Geçersiz notlu öğrenci ama method grade'e bakmaz
        Student s = new Student(1, "Ali", -10);

        // Beklenen: true (çünkü grade kontrol edilmiyor)
        assertTrue(c.addStudentValidated(s));
    }


    @Test
    void addStudentSuccess() {
        Course c = new Course("C", 3);
        Student s = new Student(3,"C", 60);
        assertTrue(c.addStudentValidated(s));
    }
}