package com.scc.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {

        String[] tables = {
                """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'PENDING'
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS students (
                student_id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_name TEXT NOT NULL,
                course TEXT,
                year INTEGER,
                level TEXT,
                section TEXT,
                contact_number TEXT
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS teachers (
                teacher_id INTEGER PRIMARY KEY AUTOINCREMENT,
                teacher_name TEXT,
                email TEXT,
                subject TEXT,
                section TEXT
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS subjects (
                subject_id INTEGER PRIMARY KEY AUTOINCREMENT,
                subject_code TEXT,
                subject_name TEXT
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS attendance (
                attendance_id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id INTEGER,
                date TEXT,
                time TEXT,
                status TEXT,
                FOREIGN KEY (student_id)
                    REFERENCES students(student_id) ON DELETE CASCADE
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS grades (
                grade_id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id INTEGER,
                subject_id INTEGER,
                grade_value REAL,
                term TEXT,
                FOREIGN KEY (student_id)
                    REFERENCES students(student_id) ON DELETE CASCADE,
                FOREIGN KEY (subject_id)
                    REFERENCES subjects(subject_id) ON DELETE CASCADE
            )
            """,

                """
            CREATE TABLE IF NOT EXISTS activity_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                action_type TEXT,
                description TEXT,
                timestamp TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id)
                    REFERENCES users(user_id) ON DELETE SET NULL
            )
            """
        };

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            for (String sql : tables) {
                stmt.execute(sql);
            }

            addStudentUserIdColumn(stmt);

            System.out.println("Database initialized successfully!");

        } catch (SQLException e) {
            System.out.println("Database initialization error: " + e.getMessage());
        }
    }

    private static void addStudentUserIdColumn(Statement stmt)
            throws SQLException {

        boolean hasUserId = false;

        try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(students)")) {
            while (rs.next()) {
                if ("user_id".equalsIgnoreCase(rs.getString("name"))) {
                    hasUserId = true;
                    break;
                }
            }
        }

        if (!hasUserId) {
            stmt.executeUpdate("""
                ALTER TABLE students
                ADD COLUMN user_id INTEGER
                REFERENCES users(user_id) ON DELETE SET NULL
            """);
        }
    }
}