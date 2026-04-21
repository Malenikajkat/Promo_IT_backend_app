package org.malenikajkat.promo.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileNotificationService {
    private static final String LOG_FILE = "otp_codes.log";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void saveCode(String recipient, String code) {
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            String timestamp = LocalDateTime.now().format(formatter);
            out.printf("[%s] User: %s, Code: %s%n", timestamp, recipient, code);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write OTP code to file", e);
        }
    }
}