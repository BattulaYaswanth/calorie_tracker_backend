package org.yaswanth.calorie_tracker_backend.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailUtility {
    public static String emailTemplate(int token) {
        return "<h1>Welcome!</h1>" +
                "<p>Your OTP is: <b>" + token + "</b></p>" +
                "<p>About to expire in 5 minutes</p>";
    }
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        return matcher.matches();
    }
}
