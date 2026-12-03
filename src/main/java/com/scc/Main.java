package com.scc;

import com.scc.dao.DatabaseInitializer;
import com.scc.dao.UserDao;
import com.scc.dao.ActivityLogDao;
import com.scc.ui.Authentication;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        DatabaseInitializer.initialize();

        Scanner sc = new Scanner(System.in);

        UserDao userDao = new UserDao();
        ActivityLogDao activityLogDao = new ActivityLogDao();

        Authentication authentication =
                new Authentication(userDao, activityLogDao, sc);

        authentication.start();

        sc.close();
    }
}