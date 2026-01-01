/* package com.eccomerce.controller;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;

public class UserAuthHelper {

    public static String authenticateUser(String email, String password) {
        try {
            JSONParser parser = new JSONParser();
            JSONArray users = (JSONArray) parser.parse(new FileReader("src\\main\\java\\com\\eccomerce\\controller\\user.json"));

            for (Object obj : users) {
                JSONObject user = (JSONObject) obj;
                String storedEmail = (String) user.get("email");
                String storedPassword = (String) user.get("password");
                String role = (String) user.get("role");

                if (storedEmail.equalsIgnoreCase(email) && storedPassword.equals(password)) {
                    return role; // Return role if authenticated
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // invalid credentials
    }
}
 */