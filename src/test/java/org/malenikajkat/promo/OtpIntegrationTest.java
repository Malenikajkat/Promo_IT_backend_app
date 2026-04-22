package org.malenikajkat.promo;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Scanner;

public class OtpIntegrationTest {
    private static final String BASE_URL = "http://localhost:8080";
    private String token;

    @BeforeEach
    public void loginBeforeTest() throws Exception {
        postRequest("/api/auth/register", "username=otpuser&password=12345&role=USER");

        String loginResponse = postRequest("/api/auth/login", "username=otpuser&password=12345");
        assertNotNull(loginResponse);
        assertTrue(loginResponse.contains("token"));
        this.token = extractToken(loginResponse);
    }

    @Test
    @DisplayName("Генерация OTP: успешная")
    public void testGenerateOtp_Success() throws Exception {
        String response = postRequestWithAuth("/api/user/generate-otp", "");
        assertTrue(response.contains("operation_id"));
        assertTrue(response.contains("OTP sent"));
    }

    @Test
    @DisplayName("Валидация OTP: успешная")
    public void testValidateOtp_Success() throws Exception {
        postRequestWithAuth("/api/user/generate-otp", "");
        String code = getLatestOtpCodeFromDb("otpuser");
        assertNotNull(code);
        String validateResponse = validateOtp(code);
        assertEquals("{\"valid\": true}", validateResponse.trim());
    }

    @Test
    @DisplayName("Валидация OTP: повторная проверка — должна провалиться")
    public void testValidateOtp_UsedCode() throws Exception {
        postRequestWithAuth("/api/user/generate-otp", "");
        String code = getLatestOtpCodeFromDb("otpuser");
        assertNotNull(code);
        assertEquals("{\"valid\": true}", validateOtp(code).trim());
        assertEquals("{\"valid\": false}", validateOtp(code).trim());
    }

    private String postRequest(String path, String body) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(BASE_URL + path);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setDoOutput(true);

            if (body != null && !body.isEmpty()) {
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = body.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
            }

            try (Scanner scanner = new Scanner(conn.getInputStream(), StandardCharsets.UTF_8.name())) {
                return scanner.useDelimiter("\\A").next();
            }
        } catch (IOException e) {
            if (conn != null && conn.getErrorStream() != null) {
                try (Scanner scanner = new Scanner(conn.getErrorStream(), StandardCharsets.UTF_8.name())) {
                    return scanner.useDelimiter("\\A").next();
                }
            }
            return "{\"error\": \"Request failed\"}";
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String postRequestWithAuth(String path, String body) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(BASE_URL + path);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setDoOutput(true);

            if (body != null && !body.isEmpty()) {
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = body.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
            } else {
                conn.getOutputStream().close();
            }

            try (Scanner scanner = new Scanner(conn.getInputStream(), StandardCharsets.UTF_8.name())) {
                return scanner.useDelimiter("\\A").next();
            }
        } catch (IOException e) {
            if (conn != null && conn.getErrorStream() != null) {
                try (Scanner scanner = new Scanner(conn.getErrorStream(), StandardCharsets.UTF_8.name())) {
                    return scanner.useDelimiter("\\A").next();
                }
            }
            return "{\"error\": \"Request failed\"}";
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String validateOtp(String code) {
        return postRequestWithAuth("/api/user/validate-otp", "code=" + code);
    }

    private String extractToken(String jsonResponse) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
        java.util.regex.Matcher matcher = pattern.matcher(jsonResponse);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private String getLatestOtpCodeFromDb(String username) throws SQLException {
        String sql = "SELECT oc.code FROM otp_codes oc JOIN users u ON oc.user_id = u.id " +
                     "WHERE u.username = ? ORDER BY created_at DESC LIMIT 1";
        try (Connection conn = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/promoit", "postgres", "password");
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("code");
            }
        }
        return null;
    }
}