package com.calculator.model.exam;

import com.calculator.model.Student;

public class Score {
    private final Student student;
    private final Double value;

    public Score(Student student, Double value) {
        this.student = student;
        this.value = value;
    }

    public Student getStudent() {
        return student;
    }

    public Double getValue() {
        return value;
    }
}