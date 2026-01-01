// File: com.eccomerce.utils.SessionManager.java
package com.eccomerce.Model;



public class Sessionmanager {
    private static UserDetails currentUser;

    public static void setCurrentUser(UserDetails user) {
        currentUser = user;
    }

    public static UserDetails getCurrentUser() {
        return currentUser;
    }

    public static void clear() {
        currentUser = null;
    }
}
