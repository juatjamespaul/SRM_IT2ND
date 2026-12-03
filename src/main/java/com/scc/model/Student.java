package com.scc.model;

public record Student(
        int studentId,
        int userId,
        String studentName,
        String course,
        int year,
        String level,
        String section,
        String contactNumber
) {}