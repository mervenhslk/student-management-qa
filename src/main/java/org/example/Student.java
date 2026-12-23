package org.example;

public class Student {

    private int id;
    private String name;
    private double grade;

    public Student(int id, String name, double grade) {
        this.id = id;
        this.name = name;
        this.grade = grade;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getGrade() { return grade; }

    public void setGrade(double grade) {
        if (grade < 0 || grade > 100)
            throw new IllegalArgumentException("Invalid grade");
        this.grade = grade;
    }

    public boolean hasPassed() {
        return grade >= 60;
    }
}

