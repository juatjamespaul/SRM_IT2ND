package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.dao.ActivityLogDao;
import com.scc.model.User;
import com.scc.model.ActivityLog;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner sc;
    private final String username;

    public AdminMenu(UserDao userDao,
                     ActivityLogDao activityLogDao,
                     Scanner sc,
                     String username) {

        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.sc = sc;
        this.username = username;
    }

    public void show() {

        while (true) {
            System.out.println("\n===== ADMIN DASHBOARD =====");
            System.out.println("Welcome, " + username);
            System.out.println("1. View All Users");
            System.out.println("2. View Pending Users");
            System.out.println("3. Approve User");
            System.out.println("4. Update User Role and Status");
            System.out.println("5. Delete User Account");
            System.out.println("6. View All Activity Logs");
            System.out.println("7. Filter Activity Logs by User ID");
            System.out.println("8. Clear All Activity Logs");
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> viewAllUsers();
                case "2" -> viewPendingUsers();
                case "3" -> approveUser();
                case "4" -> updateUser();
                case "5" -> deleteUser();
                case "6" -> viewAllLogs();
                case "7" -> filterLogs();
                case "8" -> clearLogs();
                case "0" -> {
                    log("LOGOUT", username + " logged out.");
                    System.out.println("Admin logged out.");
                    return;
                }
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private void viewAllUsers() {

        System.out.println("\n===== ALL USERS =====");

        List<User> users = userDao.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for (User user : users) {
            printUser(user);
        }
    }

    private void viewPendingUsers() {

        System.out.println("\n===== PENDING USERS =====");

        List<User> users = userDao.getPendingUsers();

        if (users.isEmpty()) {
            System.out.println("No pending users found.");
            return;
        }

        for (User user : users) {
            printUser(user);
        }
    }

    private void approveUser() {

        System.out.println("\n===== APPROVE USER =====");

        viewPendingUsers();

        int id = readNumber("Enter User ID to approve: ");

        if (userDao.approveUser(id)) {
            System.out.println("User approved successfully!");
            log("APPROVE USER", "Approved user ID " + id + ".");
        } else {
            System.out.println("User not found or approval failed.");
        }
    }

    private void updateUser() {

        System.out.println("\n===== UPDATE USER =====");

        viewAllUsers();

        int id = readNumber("Enter User ID: ");

        System.out.println("\nSelect New Role:");
        System.out.println("1. ADMIN");
        System.out.println("2. TEACHER");
        System.out.println("3. STUDENT");
        System.out.println("4. STAFF");
        System.out.print("Choose role: ");

        int roleChoice = readNumber("");

        String role = switch (roleChoice) {
            case 1 -> "ADMIN";
            case 2 -> "TEACHER";
            case 3 -> "STUDENT";
            case 4 -> "STAFF";
            default -> null;
        };

        if (role == null) {
            System.out.println("Invalid role.");
            return;
        }

        System.out.println("\nSelect New Status:");
        System.out.println("1. APPROVED");
        System.out.println("2. PENDING");
        System.out.println("3. REJECTED");
        System.out.print("Choose status: ");

        int statusChoice = readNumber("");

        String status = switch (statusChoice) {
            case 1 -> "APPROVED";
            case 2 -> "PENDING";
            case 3 -> "REJECTED";
            default -> null;
        };

        if (status == null) {
            System.out.println("Invalid status.");
            return;
        }

        if (userDao.updateUserRoleAndStatus(id, role, status)) {
            System.out.println("User updated successfully!");
            log("UPDATE USER", "Updated role/status for user ID " + id + ".");
        } else {
            System.out.println("User not found or update failed.");
        }
    }

    private void deleteUser() {

        System.out.println("\n===== DELETE USER =====");

        viewAllUsers();

        int id = readNumber("Enter User ID to delete: ");

        System.out.print("Are you sure you want to delete this account? (Y/N): ");
        String confirm = sc.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {

            if (userDao.deleteUser(id)) {
                System.out.println("User account deleted successfully!");
                log("DELETE USER", "Deleted user account ID " + id + ".");
            } else {
                System.out.println("User not found or deletion failed.");
            }

        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void viewAllLogs() {

        System.out.println("\n===== ALL ACTIVITY LOGS =====");

        List<ActivityLog> logs = activityLogDao.getAllLogs();

        if (logs.isEmpty()) {
            System.out.println("No activity logs found.");
            return;
        }

        for (ActivityLog log : logs) {
            printLog(log);
        }
    }

    private void filterLogs() {

        System.out.println("\n===== FILTER ACTIVITY LOGS =====");

        int userId = readNumber("Enter User ID: ");

        List<ActivityLog> logs = activityLogDao.getLogsByUserId(userId);

        if (logs.isEmpty()) {
            System.out.println("No logs found for this user.");
            return;
        }

        for (ActivityLog log : logs) {
            printLog(log);
        }
    }

    private void clearLogs() {

        System.out.println("\n===== CLEAR ACTIVITY LOGS =====");

        System.out.print(
                "Are you sure you want to permanently clear all logs? (Y/N): "
        );

        String confirm = sc.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {

            if (activityLogDao.clearAllLogs()) {
                System.out.println("All activity logs cleared.");
                log("CLEAR LOGS", "Cleared all activity logs.");
            } else {
                System.out.println("Failed to clear activity logs.");
            }

        } else {
            System.out.println("Clear operation cancelled.");
        }
    }

    private void printUser(User user) {
        System.out.println("--------------------------------");
        System.out.println("User ID: " + user.id());
        System.out.println("Username: " + user.username());
        System.out.println("Role: " + user.role());
        System.out.println("Status: " + user.status());
        System.out.println("--------------------------------");
    }

    private void printLog(ActivityLog log) {
        System.out.println("--------------------------------");
        System.out.println("Log ID: " + log.id());
        System.out.println("User ID: " + log.userId());
        System.out.println("Action: " + log.actionType());
        System.out.println("Description: " + log.description());
        System.out.println("Timestamp: " + log.timestamp());
        System.out.println("--------------------------------");
    }

    private int readNumber(String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private void log(String action, String description) {
        int userId = userDao.getUserIdByUsername(username);
        activityLogDao.logAction(userId, action, description);
    }
}