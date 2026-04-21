package org.malenikajkat.promo.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.malenikajkat.promo.config.JwtUtil;
import org.malenikajkat.promo.service.UserService;
import org.malenikajkat.promo.config.DatabaseConfig;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.SQLException;

public class UserController implements HttpHandler {
    private final UserService userService;

    public UserController() {
        Connection connection = null;
        try {
            connection = DatabaseConfig.getConnection();
            this.userService = new UserService(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Database connection failed in UserController", e);
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (!hasUserRole(exchange)) {
            sendResponse(exchange, 403, "{\"error\": \"Access denied\"}");
            return;
        }

        try {
            if ("POST".equals(method)) {
                if ("/api/user/generate-otp".equals(path)) {
                    handleGenerateOtp(exchange);
                } else if ("/api/user/validate-otp".equals(path)) {
                    handleValidateOtp(exchange);
                } else {
                    sendResponse(exchange, 404, "{}");
                }
            } else {
                sendResponse(exchange, 405, "{}");
            }
        } catch (Exception e) {
            System.err.println("Unexpected error during request processing: " + e.getMessage());
            e.printStackTrace();
            sendResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
        }
    }

    private boolean hasUserRole(HttpExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                if (JwtUtil.validateToken(token)) {
                    String role = JwtUtil.parseToken(token).get("role", String.class);
                    return "USER".equals(role) || "ADMIN".equals(role);
                }
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    private void handleGenerateOtp(HttpExchange exchange) {
        try {
            String response = userService.generateOtp(exchange);
            sendResponse(exchange, 200, response);
        } catch (Exception e) {
            System.err.println("Error in handleGenerateOtp: " + e.getMessage());
            e.printStackTrace();
            try {
                sendResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            } catch (IOException ioEx) {
                System.err.println("Failed to send error response: " + ioEx.getMessage());
            }
        }
    }

    private void handleValidateOtp(HttpExchange exchange) {
        try {
            String response = userService.validateOtp(exchange);
            sendResponse(exchange, 200, response);
        } catch (Exception e) {
            System.err.println("Error in handleValidateOtp: " + e.getMessage());
            e.printStackTrace();
            try {
                sendResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            } catch (IOException ioEx) {
                System.err.println("Failed to send error response: " + ioEx.getMessage());
            }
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