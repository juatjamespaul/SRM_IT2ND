
package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.dao.ActivityLogDao;
import com.scc.model.User;

import java.util.Scanner;

public class Authentication {

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner sc;

    private final String[] ROLES = {
            "ADMIN", "TEACHER", "STUDENT", "STAFF"
    };

    public Authentication(UserDao userDao,
                          ActivityLogDao activityLogDao,
                          Scanner sc) {

        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.sc = sc;
    }

    // MAIN LOGIN AND REGISTRATION MENU
    public void start() {

        while (true) {

            System.out.println("\n===== STUDENT RECORD MANAGEMENT SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            int choice = readInt();

            switch (choice) {

                case 1:
                    login();
                    break;

                case 2:
                    register();
                    break;

                case 3:
                    System.out.println("Thank you for using the system!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // LOGIN
    private void login() {

        System.out.println("\n===== LOGIN =====");

        System.out.print("Username: ");
        String username = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        String role = userDao.loginUser(username, password);

        if (role == null) {
            System.out.println("Invalid username/password or account not approved!");
            return;
        }

        int userId = userDao.getUserIdByUsername(username);

        System.out.println("\nLogin successful!");
        System.out.println("Welcome, " + username + "!");

        activityLogDao.logAction(
                userId,
                "LOGIN",
                username + " logged into the system."
        );

        routeByRole(role, username);
    }

    // REGISTRATION
    private void register() {

        System.out.println("\n===== REGISTRATION =====");

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Username and password cannot be empty!");
            return;
        }

        System.out.println("\nSelect Account Role:");

        for (int i = 0; i < ROLES.length; i++) {
            System.out.println((i + 1) + ". " + ROLES[i]);
        }

        System.out.print("Enter choice: ");
        int choice = readInt();

        if (choice < 1 || choice > ROLES.length) {
            System.out.println("Invalid role selection!");
            return;
        }

        String role = ROLES[choice - 1];

        if (userDao.registerUser(username, password, role)) {

            int userId = userDao.getUserIdByUsername(username);

            System.out.println("\nRegistration successful!");
            System.out.println("Your account is waiting for admin approval.");

            activityLogDao.logAction(
                    userId,
                    "REGISTER",
                    username + " registered as " + role + "."
            );

        } else {
            System.out.println("Registration failed! Username may already exist.");
        }
    }

    // ROLE-BASED DASHBOARD
    private void routeByRole(String role, String username) {

        switch (role.toUpperCase()) {

            case "ADMIN":
                new AdminMenu(
                        userDao,
                        activityLogDao,
                        sc,
                        username
                ).show();
                break;

            case "TEACHER":
                new TeacherMenu(
                        userDao,
                        activityLogDao,
                        sc,
                        username
                ).show();
                break;

            case "STUDENT":
                new StudentMenu(
                        userDao,
                        activityLogDao,
                        sc,
                        username
                ).show();
                break;

            case "STAFF":
                new StaffMenu(
                        userDao,
                        sc,
                        username
                ).show();
                break;

            default:
                System.out.println("Invalid account role!");
        }
    }

    // INTEGER INPUT VALIDATION
    private int readInt() {

        try {
            return Integer.parseInt(sc.nextLine());

        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
