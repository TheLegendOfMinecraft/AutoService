package com.autoservice.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class Validator {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("Câmpul '" + fieldName + "' este obligatoriu.");
        }
    }

    public static void validateEmail(String email) {
        validateNotEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Email-ul nu este valid. Exemplu: user@mail.com");
        }
    }

    public static void validatePhone(String phone) {
        validateNotEmpty(phone, "Telefon");
        if (!phone.trim().matches("\\d{9,15}")) {
            throw new ValidationException("Telefonul trebuie să conțină 9-15 cifre.");
        }
    }

    public static int validateYear(String yearStr) {
        validateNotEmpty(yearStr, "An");
        try {
            int year = Integer.parseInt(yearStr.trim());
            int currentYear = LocalDate.now().getYear();
            if (year < 1900 || year > currentYear) {
                throw new ValidationException("Anul trebuie să fie între 1900 și " + currentYear + ".");
            }
            return year;
        } catch (NumberFormatException e) {
            throw new ValidationException("Anul trebuie să fie un număr întreg.");
        }
    }

    public static double validatePrice(String priceStr) {
        validateNotEmpty(priceStr, "Preț");
        try {
            double price = Double.parseDouble(priceStr.trim().replace(",", "."));
            if (price < 0) {
                throw new ValidationException("Prețul nu poate fi negativ.");
            }
            return price;
        } catch (NumberFormatException e) {
            throw new ValidationException("Prețul trebuie să fie un număr valid (ex: 150.00).");
        }
    }

    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }
}
