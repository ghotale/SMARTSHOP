package com.smartshop.util;

import java.util.Scanner;
import java.util.regex.Pattern;

public class InputValidator {
    private static Scanner scanner = new Scanner(System.in);

    // US 4.1 & 4.4: Validates that input is a numeric value 
    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter numeric values only."); 
            }
        }
    }

    // Validates 10-digit mobile number
    public static boolean isValidMobile(String mobile) {
        return Pattern.matches("\\d{10}", mobile);
    }

    // Validates basic email format 
    public static boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return Pattern.compile(emailRegex).matcher(email).matches();
    }
}