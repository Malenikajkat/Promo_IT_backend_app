package org.malenikajkat.promo.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.malenikajkat.promo.service.AuthService;
import org.malenikajkat.promo.config.DatabaseConfig;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.SQLException;

public class AuthController implements HttpHandler {
    private final AuthService authService;

    public AuthController() {
        Connection connection = null;
        try {
            connection = DatabaseConfig.getConnection();
            this.authService = new AuthService(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Database connection failed in AuthController", e);
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if ("POST".equals(method) && "/api/auth/register".equals(path)) {
            handleRegister(exchange);
        } else if ("POST".equals(method) && "/api/auth/login".equals(path)) {
            handleLogin(exchange);
        } else {
            sendResponse(exchange, 404, "{}");
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        try {
            String response = authService.registerUser(exchange);
            sendResponse(exchange, 200, response);
        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\": \"Database error during registration\"}");
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        try {
            String response = authService.loginUser(exchange);
            sendResponse(exchange, 200, response);
        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\": \"Database error during login\"}");
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}