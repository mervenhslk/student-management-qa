package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CourseManagerDecisionTableTest {

    // ----------------------------
    // Decision Table Based Tests
    // ----------------------------

    // Rule 1: s == null → should return false
    @Test
    void rule1_studentIsNull() {
        Course c = new Course("Math", 2);
        assertFalse(c.addStudentValidated(null), "Null student should return false");
    }

    // Rule 2: Capacity full → should return false
    @Test
    void rule2_capacityFull() {
        Course c = new Course("Physics", 1); // capacity = 1
        Student s1 = new Student(1, "Ali", 90);
        c.addStudentValidated(s1);
        assertFalse(c.addStudentValidated(new Student(2, "Veli", 85)),
                "Adding student when capacity full should return false");
    }

    // Rule 3: Student already exists → should return false
    @Test
    void rule3_studentAlreadyExists() {
        Course c = new Course("Chemistry", 2);
        Student s1 = new Student(1, "Ali", 90);
        c.addStudentValidated(s1);
        assertFalse(c.addStudentValidated(s1), "Adding duplicate student should return false");
    }

    // Rule 4: Student ID negative → should return false
    @Test
    void rule4_negativeId() {
        Course c = new Course("Biology", 2);
        Student s1 = new Student(-1, "Zeynep", 85);
        assertFalse(c.addStudentValidated(s1), "Adding student with negative id should return false");
    }

    // Rule 5: All conditions valid → should return true (successful add)
    @Test
    void rule5_validStudentAdded() {
        Course c = new Course("History", 3);
        Student s1 = new Student(1, "Ayşe", 95);
        Student s2 = new Student(2, "Mehmet", 80);
        // Yeni öğrenci: s3 (Kapasiteyi dolduracak)
        Student s3 = new Student(3, "Fatma", 85);
        // Yeni öğrenci: s4 (Kapasiteyi aşacak)
        Student s4 = new Student(4, "Ahmet", 70);

        assertTrue(c.addStudentValidated(s1), "First valid student added successfully"); // Size: 1
        assertTrue(c.addStudentValidated(s2), "Second valid student added successfully"); // Size: 2

        // YENİ EK: Kapasiteyi dolduran 3. öğrenci
        assertTrue(c.addStudentValidated(s3), "Third student added, capacity is now full (Size: 3)");

        // Hata kontrolü: Kapasiteyi aşan 4. öğrenci eklenmeye çalışılıyor.
        assertFalse(c.addStudentValidated(s4),
                "Adding student beyond capacity should return false"); // Size 3 iken, 4. öğrenci eklenemez.
    }
}