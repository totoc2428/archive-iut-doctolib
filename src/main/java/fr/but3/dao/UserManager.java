package fr.but3.dao;

import java.util.ArrayList;

import fr.but3.dto.User;

public class UserManager {
    static private ArrayList<User> users = new ArrayList<User>();

    public static User getAUser(String email) {
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }

        return null;
    }

    public static ArrayList<User> getAllStaff() {
        ArrayList<User> staffUsers = new ArrayList<User>();

        for (User user : users) {
            if (user.isStaff()) {
                staffUsers.add(user);
            }
        }

        return staffUsers;
    }
}
