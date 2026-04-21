package org.malenikajkat.promo.service;

import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

public class UserService {
    private final OtpService otpService;

    public UserService(Connection connection) {
        this.otpService = new OtpService(connection);
    }

    public String generateOtp(HttpExchange exchange) throws IOException, SQLException {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);

        try {
            String username = org.malenikajkat.promo.config.JwtUtil.parseToken(token).getSubject();
            String operationId = UUID.randomUUID().toString();
            String channel = "file";
            otpService.generateAndSendCode(username, operationId, channel);
            return String.format("{\"operation_id\": \"%s\", \"message\": \"OTP sent\"}", operationId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate OTP", e);
        }
    }

    public String validateOtp(HttpExchange exchange) throws IOException, SQLException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))) {
            String line;
            while ((line = br.readLine()) != null) {
                body.append(line);
            }
        }

        String code = null;
        String[] parts = body.toString().split("&");
        for (String part : parts) {
            if (part.startsWith("code=")) {
                code = part.substring(5);
                break;
            }
        }

        if (code == null) {
            return "{\"error\": \"Code required\"}";
        }

        boolean isValid;
        try {
            isValid = otpService.validateCode(code);
        } catch (Exception e) {
            throw e;
        }

        return String.format("{\"valid\": %b}", isValid);
    }
}