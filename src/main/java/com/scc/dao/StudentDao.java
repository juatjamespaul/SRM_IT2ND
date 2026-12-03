
package com.scc.dao;

import com.scc.model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {

    // ADD STUDENT
    public boolean addStudent(int userId, String studentName,
                              String course, int year, String level,
                              String section, String contactNumber) {

        String sql = """
            INSERT INTO students
            (user_id, student_name, course, year, level, section, contact_number)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (userId <= 0) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, userId);
            }

            ps.setString(2, studentName);
            ps.setString(3, course);
            ps.setInt(4, year);
            ps.setString(5, level);
            ps.setString(6, section);
            ps.setString(7, contactNumber);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    // VIEW ALL STUDENTS
    public List<Student> getAllStudents() {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapStudent(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error viewing students: " + e.getMessage());
        }

        return students;
    }

    // FIND STUDENT BY ID
    public Student getStudentById(int studentId) {

        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding student: " + e.getMessage());
        }

        return null;
    }

    // FIND STUDENT PROFILE USING ACCOUNT ID
    public Student getStudentByUserId(int userId) {

        String sql = "SELECT * FROM students WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding student profile: " + e.getMessage());
        }

        return null;
    }

    // UPDATE STUDENT RECORD
    public boolean updateStudent(int studentId, String studentName,
                                 String course, int year, String level,
                                 String section, String contactNumber) {

        String sql = """
            UPDATE students
            SET student_name = ?, course = ?, year = ?,
                level = ?, section = ?, contact_number = ?
            WHERE student_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentName);
            ps.setString(2, course);
            ps.setInt(3, year);
            ps.setString(4, level);
            ps.setString(5, section);
            ps.setString(6, contactNumber);
            ps.setInt(7, studentId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    // UPDATE OWN PROFILE
    public boolean updateOwnProfile(int userId, String studentName,
                                    String course, int year, String level,
                                    String section, String contactNumber) {

        String sql = """
            UPDATE students
            SET student_name = ?, course = ?, year = ?,
                level = ?, section = ?, contact_number = ?
            WHERE user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentName);
            ps.setString(2, course);
            ps.setInt(3, year);
            ps.setString(4, level);
            ps.setString(5, section);
            ps.setString(6, contactNumber);
            ps.setInt(7, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating profile: " + e.getMessage());
            return false;
        }
    }

    // DELETE STUDENT RECORD
    public boolean deleteStudent(int studentId) {

        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting student: " + e.getMessage());
            return false;
        }
    }

    // DELETE OWN PROFILE
    public boolean deleteOwnProfile(int userId) {

        String sql = "DELETE FROM students WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting profile: " + e.getMessage());
            return false;
        }
    }

    // CONVERT DATABASE RECORD INTO STUDENT OBJECT
    private Student mapStudent(ResultSet rs) throws SQLException {

        return new Student(
                rs.getInt("student_id"),
                rs.getInt("user_id"),
                rs.getString("student_name"),
                rs.getString("course"),
                rs.getInt("year"),
                rs.getString("level"),
                rs.getString("section"),
                rs.getString("contact_number")
        );
    }
}
