package org.malenikajkat.promo;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class AuthIntegrationTest {
    private static final String BASE_URL = "http://localhost:8080";

    @Test
    @DisplayName("Регистрация: успешная регистрация пользователя")
    public void testRegisterUser_Success() throws Exception {
        String json = postRequest("/api/auth/register", "username=newtestuser&password=12345&role=USER");
        assertTrue(json.contains("User registered successfully"),
                "Ожидался успех при регистрации");
    }

    @Test
    @DisplayName("Регистрация: отсутствуют параметры")
    public void testRegisterUser_MissingParams() throws Exception {
        String json = postRequest("/api/auth/register", "username=");
        assertTrue(json.contains("Missing parameters"),
                "Ожидалась ошибка из-за отсутствия параметров");
    }

    @Test
    @DisplayName("Регистрация: дублирующийся пользователь")
    public void testRegisterUser_Duplicate() throws Exception {
        postRequest("/api/auth/register", "username=dupuser&password=12345&role=USER");
        String response = postRequest("/api/auth/register", "username=dupuser&password=12345&role=USER");
        assertTrue(response.contains("Username already exists"));
    }

    @Test
    @DisplayName("Логин: успешный вход")
    public void testLoginUser_Success() throws Exception {
        postRequest("/api/auth/register", "username=loginuser&password=12345&role=USER");
        String response = postRequest("/api/auth/login", "username=loginuser&password=12345");
        assertTrue(response.contains("token"), "Ожидался JWT-токен");
        assertTrue(response.contains("USER"), "Ожидалась роль USER");
    }

    @Test
    @DisplayName("Логин: неверные учетные данные")
    public void testLoginUser_InvalidCredentials() throws Exception {
        String response = postRequest("/api/auth/login", "username=unknown&password=wrong");
        assertTrue(response.contains("Invalid credentials"));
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
}