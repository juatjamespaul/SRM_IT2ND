package com.scc.ui;

import com.scc.dao.UserDao;
import java.util.Scanner;

public class StaffMenu {

    private final UserDao userDao;
    private final Scanner sc;
    private final String username;

    public StaffMenu(UserDao userDao, Scanner sc, String username) {
        this.userDao = userDao;
        this.sc = sc;
        this.username = username;
    }

    public void show() {

        while (true) {
            System.out.println("\n===== STAFF DASHBOARD =====");
            System.out.println("Welcome, " + username);
            System.out.println("1. (Add features here)");
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Logged out.");
                return;
            }

            System.out.println("This feature is not implemented yet.");
        }
    }
}