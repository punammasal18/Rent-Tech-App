package com.eccomerce.Model;

public class LoggedInUserHolder {
    private static UserDetails user;
        private String email;
        private static LoggedInUserHolder instance;
        private String vendorName;
           public String getVendorName() {
            return vendorName;
        }
        public void setVendorName(String vendorName) {
            this.vendorName = vendorName;
        }
           private LoggedInUserHolder() {}
 public static LoggedInUserHolder getInstance() {
        if (instance == null) {
            instance = new LoggedInUserHolder();
        }
        return instance;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
    public static void setUser(UserDetails u) {
        user = u;
    }

    public static UserDetails getUser() {
        return user;
    }
}
