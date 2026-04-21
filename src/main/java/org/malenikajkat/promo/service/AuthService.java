package org.malenikajkat.promo.service;

import com.sun.net.httpserver.HttpExchange;
import org.malenikajkat.promo.dao.UserDao;
import org.malenikajkat.promo.model.User;
import org.malenikajkat.promo.config.JwtUtil;
import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AuthService {
    private final UserDao userDao;

    public AuthService(Connection connection) {
        this.userDao = new UserDao(connection);
    }

    public String registerUser(HttpExchange exchange) throws IOException, SQLException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))) {
            String line;
            while ((line = br.readLine()) != null) {
                body.append(line);
            }
        }

        String[] parts = body.toString().split("&");
        String username = null, password = null, role = null;
        for (String part : parts) {
            if (part.startsWith("username=")) username = part.substring(9);
            if (part.startsWith("password=")) password = part.substring(9);
            if (part.startsWith("role=")) role = part.substring(5);
        }

        if (username == null || password == null || role == null) {
            return "{\"error\": \"Missing parameters\"}";
        }

        if ("ADMIN".equals(role)) {
            List<User> admins = userDao.findUsersByRole("ADMIN");
            if (!admins.isEmpty()) {
                return "{\"error\": \"Admin already exists\"}";
            }
        }

        String hashedPassword = hashPassword(password);
        User user = new User(0, username, hashedPassword, role);
        try {
            userDao.save(user);
            return "{\"message\": \"User registered successfully\"}";
        } catch (SQLException e) {
            if (e.getMessage() != null && (e.getMessage().contains("duplicate key") || e.getMessage().contains("unique constraint"))) {
                return "{\"error\": \"Username already exists\"}";
            }
            throw e;
        }
    }

    public String loginUser(HttpExchange exchange) throws IOException, SQLException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))) {
            String line;
            while ((line = br.readLine()) != null) {
                body.append(line);
            }
        }

        String[] parts = body.toString().split("&");
        String username = null, password = null;
        for (String part : parts) {
            if (part.startsWith("username=")) username = part.substring(9);
            if (part.startsWith("password=")) password = part.substring(9);
        }

        if (username == null || password == null) {
            return "{\"error\": \"Missing credentials\"}";
        }

        User user = userDao.findByUsername(username);
        if (user != null && verifyPassword(password, user.getPasswordHash())) {
            try {
                String token = JwtUtil.generateToken(user.getUsername(), user.getRole());
                return String.format("{\"token\": \"%s\", \"role\": \"%s\"}", token, user.getRole());
            } catch (Exception e) {
                return "{\"error\": \"Authentication failed\"}";
            }
        }

        return "{\"error\": \"Invalid credentials\"}";
    }

    private String hashPassword(String password) {
        return password;
    }

    private boolean verifyPassword(String password, String hash) {
        return hashPassword(password).equals(hash);
    }
}