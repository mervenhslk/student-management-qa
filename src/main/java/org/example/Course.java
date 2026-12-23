package org.example;
import java.util.ArrayList;
import java.util.List;

public class Course {
    private String name;
    private int capacity;
    private List<Student> students;

    public Course(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
        this.students = new ArrayList<>();
    }

    public String getName() { return name; }

    /**
     * Düzeltilmiş addStudent metodu: Kapasite ve Mükerrer Kayıt kontrolü eklendi.
     * Bu, rule5 testinin beklentilerini karşılamak için gereklidir.
     */
    public boolean addStudent(Student s) {
        if (s == null) {
            return false;
        }

        // 1. Mükerrer Kayıt Kontrolü (containsStudent metodu ID'ye göre kontrol yapar)
        if (containsStudent(s)) {
            return false;
        }

        // 2. Kapasite Kontrolü (Kurs doluysa FALSE dönmeli)
        if (students.size() >= capacity) {
            return false;
        }

        return students.add(s);
    }

    public int getCapacity() {
        return capacity;
    }


    public boolean removeStudent(Student s) {
        return students.remove(s);
    }

    public double getAverage() {
        if (students.isEmpty()) return 0;
        double sum = 0;
        for (Student s : students) sum += s.getGrade();
        return sum / students.size();
    }

    public int getStudentCount() {
        return students.size();
    }

    // --- Yardımcı metotlar ---

    public boolean containsStudent(Student s) {
        if (s == null) return false;
        for (Student existing : students) {
            if (existing.getId() == s.getId()) return true;
        }
        return false;
    }

    /**
     * Validated add: Birden fazla karar içerir (orijinal hali korunuyor)
     */
    public boolean addStudentValidated(Student s) {
        if (s == null) return false;                        // karar 1
        if (students.size() >= capacity) return false;      // karar 2
        if (containsStudent(s)) return false;               // karar 3
        if (s.getId() < 0) return false;                 // karar 4 (örnek ek kural)
        return students.add(s);
    }
}