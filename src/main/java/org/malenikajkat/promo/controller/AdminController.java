package org.malenikajkat.promo.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.malenikajkat.promo.config.JwtUtil;
import org.malenikajkat.promo.service.AdminService;
import org.malenikajkat.promo.config.DatabaseConfig;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.SQLException;

public class AdminController implements HttpHandler {
    private final AdminService adminService;

    public AdminController() {
        Connection connection = null;
        try {
            connection = DatabaseConfig.getConnection();
            this.adminService = new AdminService(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Database connection failed in AdminController", e);
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (!hasAdminRole(exchange)) {
            sendResponse(exchange, 403, "{\"error\": \"Access denied\"}");
            return;
        }

        try {
            if ("GET".equals(method) && "/api/admin/users".equals(path)) {
                handleGetUsers(exchange);
            } else if ("PUT".equals(method) && "/api/admin/config".equals(path)) {
                handleUpdateConfig(exchange);
            } else if ("DELETE".equals(method) && path.startsWith("/api/admin/user/")) {
                handleDeleteUser(exchange);
            } else {
                sendResponse(exchange, 404, "{}");
            }
        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\": \"Database error\"}");
        }
    }

    private boolean hasAdminRole(HttpExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (JwtUtil.validateToken(token)) {
                return "ADMIN".equals(JwtUtil.parseToken(token).get("role", String.class));
            }
        }
        return false;
    }

    private void handleGetUsers(HttpExchange exchange) throws IOException, SQLException {
        String response = adminService.getAllUsers();
        sendResponse(exchange, 200, response);
    }

    private void handleUpdateConfig(HttpExchange exchange) throws IOException {
        try {
            String response = adminService.updateConfig(exchange);
            sendResponse(exchange, 200, response);
        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\": \"Database error during config update\"}");
        }
    }

    private void handleDeleteUser(HttpExchange exchange) throws IOException {
        try {
            String userId = exchange.getRequestURI().getPath().substring("/api/admin/user/".length());
            String response = adminService.deleteUser(userId);
            sendResponse(exchange, 200, response);
        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\": \"Database error during user deletion\"}");
        } catch (NumberFormatException e) {
            sendResponse(exchange, 400, "{\"error\": \"Invalid user ID\"}");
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