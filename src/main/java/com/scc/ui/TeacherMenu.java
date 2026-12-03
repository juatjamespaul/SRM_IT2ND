
package com.scc.ui;

import com.scc.dao.StudentDao;
import com.scc.dao.UserDao;
import com.scc.dao.ActivityLogDao;
import com.scc.model.Student;

import java.util.List;
import java.util.Scanner;

public class TeacherMenu {

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final StudentDao studentDao;
    private final Scanner sc;
    private final String username;

    public TeacherMenu(UserDao userDao, ActivityLogDao activityLogDao,
                       Scanner sc, String username) {

        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.sc = sc;
        this.username = username;
        this.studentDao = new StudentDao();
    }

    public void show() {

        while (true) {

            System.out.println("\n===== TEACHER DASHBOARD =====");
            System.out.println("1. Add Student Record");
            System.out.println("2. View Student Records");
            System.out.println("3. Update Student Record");
            System.out.println("4. Delete Student Record");
            System.out.println("0. Logout");
            System.out.print("Enter choice: ");

            int choice = readNumber();

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    updateStudent();
                    break;

                case 4:
                    deleteStudent();
                    break;

                case 0:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void addStudent() {

        System.out.println("\n===== ADD STUDENT RECORD =====");

        System.out.print("Student Name: ");
        String name = sc.nextLine();

        System.out.print("Course: ");
        String course = sc.nextLine();

        System.out.print("Year: ");
        int year = readNumber();

        System.out.print("Level: ");
        String level = sc.nextLine();

        System.out.print("Section: ");
        String section = sc.nextLine();

        System.out.print("Contact Number: ");
        String contact = sc.nextLine();

        if (!validProfile(name, course, year, level, section, contact)) {
            System.out.println("Please enter valid student information.");
            return;
        }

        // -1 means this record was created by a teacher,
        // so it is not linked to a student login account.
        if (studentDao.addStudent(-1, name, course, year,
                level, section, contact)) {

            System.out.println("Student record added successfully!");
            logAction("ADD STUDENT", "Added student: " + name);

        } else {
            System.out.println("Failed to add student record.");
        }
    }

    private void viewStudents() {

        List<Student> students = studentDao.getAllStudents();

        System.out.println("\n===== STUDENT RECORDS =====");

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        for (Student student : students) {
            displayStudent(student);
        }

        System.out.println("Total Student Records: " + students.size());
    }

    private void updateStudent() {

        System.out.println("\n===== UPDATE STUDENT RECORD =====");

        System.out.print("Enter Student ID: ");
        int studentId = readNumber();

        Student student = studentDao.getStudentById(studentId);

        if (student == null) {
            System.out.println("Student record not found!");
            return;
        }

        System.out.println("Updating: " + student.studentName());

        System.out.print("New Student Name: ");
        String name = sc.nextLine();

        System.out.print("New Course: ");
        String course = sc.nextLine();

        System.out.print("New Year: ");
        int year = readNumber();

        System.out.print("New Level: ");
        String level = sc.nextLine();

        System.out.print("New Section: ");
        String section = sc.nextLine();

        System.out.print("New Contact Number: ");
        String contact = sc.nextLine();

        if (!validProfile(name, course, year, level, section, contact)) {
            System.out.println("Please enter valid student information.");
            return;
        }

        if (studentDao.updateStudent(studentId, name, course, year,
                level, section, contact)) {

            System.out.println("Student record updated successfully!");
            logAction("UPDATE STUDENT",
                    "Updated student ID: " + studentId);

        } else {
            System.out.println("Failed to update student record.");
        }
    }

    private void deleteStudent() {

        System.out.println("\n===== DELETE STUDENT RECORD =====");

        System.out.print("Enter Student ID: ");
        int studentId = readNumber();

        Student student = studentDao.getStudentById(studentId);

        if (student == null) {
            System.out.println("Student record not found!");
            return;
        }

        System.out.println("Student Name: " + student.studentName());

        System.out.print("Are you sure you want to delete this record? (Y/N): ");
        String answer = sc.nextLine();

        if (answer.equalsIgnoreCase("Y")) {

            if (studentDao.deleteStudent(studentId)) {
                System.out.println("Student record deleted successfully!");
                logAction("DELETE STUDENT",
                        "Deleted student ID: " + studentId);
            } else {
                System.out.println("Failed to delete student record.");
            }

        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void displayStudent(Student student) {

        System.out.println("\n------------------------------");
        System.out.println("Student ID: " + student.studentId());
        System.out.println("Student Name: " + student.studentName());
        System.out.println("Course: " + student.course());
        System.out.println("Year: " + student.year());
        System.out.println("Level: " + student.level());
        System.out.println("Section: " + student.section());
        System.out.println("Contact Number: " + student.contactNumber());
        System.out.println("------------------------------");
    }

    private boolean validProfile(String name, String course, int year,
                                 String level, String section, String contact) {

        return name != null && !name.isBlank()
                && course != null && !course.isBlank()
                && year > 0
                && level != null && !level.isBlank()
                && section != null && !section.isBlank()
                && contact != null && !contact.isBlank();
    }

    private void logAction(String action, String description) {

        int userId = userDao.getUserIdByUsername(username);
        activityLogDao.logAction(userId, action, description);
    }

    private int readNumber() {

        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
