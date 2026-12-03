
package com.scc.ui;

import com.scc.dao.StudentDao;
import com.scc.dao.UserDao;
import com.scc.dao.ActivityLogDao;
import com.scc.model.Student;

import java.util.Scanner;

public class StudentMenu {

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final StudentDao studentDao;
    private final Scanner sc;
    private final String username;

    public StudentMenu(UserDao userDao, ActivityLogDao activityLogDao,
                       Scanner sc, String username) {

        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.sc = sc;
        this.username = username;
        this.studentDao = new StudentDao();
    }

    public void show() {

        while (true) {

            System.out.println("\n===== STUDENT DASHBOARD =====");
            System.out.println("1. Create Profile");
            System.out.println("2. View My Profile");
            System.out.println("3. Update My Profile");
            System.out.println("4. Delete My Profile");
            System.out.println("0. Logout");
            System.out.print("Enter choice: ");

            int choice = readNumber();

            switch (choice) {

                case 1:
                    createProfile();
                    break;

                case 2:
                    viewProfile();
                    break;

                case 3:
                    updateProfile();
                    break;

                case 4:
                    deleteProfile();
                    break;

                case 0:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void createProfile() {

        int userId = getUserId();

        if (studentDao.getStudentByUserId(userId) != null) {
            System.out.println("You already have a student profile!");
            return;
        }

        System.out.println("\n===== CREATE STUDENT PROFILE =====");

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
            System.out.println("Please enter valid profile information.");
            return;
        }

        if (studentDao.addStudent(userId, name, course, year,
                level, section, contact)) {

            System.out.println("Profile created successfully!");
            logAction("CREATE PROFILE", "Created student profile.");

        } else {
            System.out.println("Failed to create profile.");
        }
    }

    private void viewProfile() {

        int userId = getUserId();
        Student student = studentDao.getStudentByUserId(userId);

        if (student == null) {
            System.out.println("You do not have a profile yet.");
            return;
        }

        displayStudent(student);
    }

    private void updateProfile() {

        int userId = getUserId();
        Student student = studentDao.getStudentByUserId(userId);

        if (student == null) {
            System.out.println("Please create your profile first.");
            return;
        }

        System.out.println("\n===== UPDATE MY PROFILE =====");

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
            System.out.println("Please enter valid profile information.");
            return;
        }

        if (studentDao.updateOwnProfile(userId, name, course, year,
                level, section, contact)) {

            System.out.println("Profile updated successfully!");
            logAction("UPDATE PROFILE", "Updated own student profile.");

        } else {
            System.out.println("Failed to update profile.");
        }
    }

    private void deleteProfile() {

        int userId = getUserId();

        Student student = studentDao.getStudentByUserId(userId);

        if (student == null) {
            System.out.println("You do not have a profile to delete.");
            return;
        }

        System.out.print("Are you sure you want to delete your profile? (Y/N): ");
        String answer = sc.nextLine();

        if (answer.equalsIgnoreCase("Y")) {

            if (studentDao.deleteOwnProfile(userId)) {
                System.out.println("Profile deleted successfully!");
                logAction("DELETE PROFILE", "Deleted own student profile.");
            } else {
                System.out.println("Failed to delete profile.");
            }

        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void displayStudent(Student student) {

        System.out.println("\n===== MY STUDENT PROFILE =====");
        System.out.println("Student ID: " + student.studentId());
        System.out.println("Name: " + student.studentName());
        System.out.println("Course: " + student.course());
        System.out.println("Year: " + student.year());
        System.out.println("Level: " + student.level());
        System.out.println("Section: " + student.section());
        System.out.println("Contact Number: " + student.contactNumber());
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

    private int getUserId() {
        return userDao.getUserIdByUsername(username);
    }

    private void logAction(String action, String description) {
        activityLogDao.logAction(getUserId(), action, description);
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
