package org.malenikajkat.promo;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OtpIntegrationTest {
    private static final String BASE_URL = "http://localhost:8080";
    private String token;

    @BeforeEach
    public void loginBeforeTest() throws Exception {
        postRequest("/api/auth/register", "username=otpuser&password=12345&role=USER");

        String loginResponse = postRequest("/api/auth/login", "username=otpuser&password=12345");

        assertNotNull(loginResponse, "Ответ от /login не должен быть null");
        assertTrue(loginResponse.contains("token"), "Ответ должен содержать токен");

        this.token = extractToken(loginResponse);
        assertNotNull(token, "Токен должен быть извлечён");
    }

    @Test
    @DisplayName("Генерация OTP: успешная")
    public void testGenerateOtp_Success() throws Exception {
        String response = postRequestWithAuth("/api/user/generate-otp", "");
        assertTrue(response.contains("operation_id"), "Ожидался operation_id");
        assertTrue(response.contains("OTP sent"), "Ожидалось сообщение об отправке");
    }

    @Test
    @DisplayName("Валидация OTP: успешная")
    public void testValidateOtp_Success() throws Exception {
        postRequestWithAuth("/api/user/generate-otp", "");
        String code = getLastGeneratedCode();
        assertNotNull(code, "Код должен быть записан в otp_codes.log");
        String validateResponse = validateOtp(code);
        assertEquals("{\"valid\": true}", validateResponse.trim(),
                "Код должен быть валидным");
    }

    @Test
    @DisplayName("Валидация OTP: повторная проверка — должна провалиться")
    public void testValidateOtp_UsedCode() throws Exception {
        postRequestWithAuth("/api/user/generate-otp", "");
        String code = getLastGeneratedCode();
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
        Pattern pattern = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(jsonResponse);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private String getLastGeneratedCode() {
        File log = new File("otp_codes.log");
        if (!log.exists()) return null;

        try (RandomAccessFile file = new RandomAccessFile(log, "r")) {
            long length = file.length();
            if (length == 0) return null;

            file.seek(length - 1);
            StringBuilder line = new StringBuilder();

            while (file.getFilePointer() > 0) {
                char c = (char) file.readByte();
                if (c == '\n' && line.length() > 0) break;
                line.append(c);
                file.seek(file.getFilePointer() - 2);
            }

            String lastLine = line.reverse().toString();
            String[] parts = lastLine.split(",");
            for (String part : parts) {
                if (part.trim().startsWith("Code:")) {
                    return part.trim().substring(5).trim();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}