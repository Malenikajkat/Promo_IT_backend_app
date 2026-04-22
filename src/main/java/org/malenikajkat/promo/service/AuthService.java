package org.malenikajkat.promo.service;

import com.sun.net.httpserver.HttpExchange;
import org.malenikajkat.promo.dao.UserDao;
import org.malenikajkat.promo.model.User;
import org.malenikajkat.promo.config.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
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
            logger.warn("Registration failed: missing parameters from {}", exchange.getRemoteAddress());
            return "{\"error\": \"Missing parameters\"}";
        }

        if ("ADMIN".equals(role)) {
            List<User> admins = userDao.findUsersByRole("ADMIN");
            if (!admins.isEmpty()) {
                logger.warn("Admin registration blocked: admin already exists");
                return "{\"error\": \"Admin already exists\"}";
            }
        }

        String hashedPassword = hashPassword(password);
        User user = new User(0, username, hashedPassword, role);
        try {
            userDao.save(user);
            logger.info("User registered successfully: {}", username);
            return "{\"message\": \"User registered successfully\"}";
        } catch (SQLException e) {
            if (e.getMessage() != null && (e.getMessage().contains("duplicate key") || e.getMessage().contains("unique constraint"))) {
                logger.warn("Registration failed: username already exists - {}", username);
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
                logger.info("User logged in: {}", username);
                return String.format("{\"token\": \"%s\", \"role\": \"%s\"}", token, user.getRole());
            } catch (Exception e) {
                return "{\"error\": \"Authentication failed\"}";
            }
        }

        logger.warn("Login failed: invalid credentials for {}", username);
        return "{\"error\": \"Invalid credentials\"}";
    }

    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    private boolean verifyPassword(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }

    private static class BCrypt {
        public static String hashpw(String password, String salt) {
            return org.mindrot.jbcrypt.BCrypt.hashpw(password, salt);
        }

        public static boolean checkpw(String password, String hashed) {
            return org.mindrot.jbcrypt.BCrypt.checkpw(password, hashed);
        }

        public static String gensalt() {
            return org.mindrot.jbcrypt.BCrypt.gensalt();
        }
    }
}