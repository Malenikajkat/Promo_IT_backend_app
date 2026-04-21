package org.malenikajkat.promo.service;

import com.sun.net.httpserver.HttpExchange;
import org.malenikajkat.promo.dao.UserDao;
import org.malenikajkat.promo.dao.OtpCodeDao;
import org.malenikajkat.promo.dao.ConfigDao;
import org.malenikajkat.promo.model.User;
import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private final UserDao userDao;
    private final OtpCodeDao otpCodeDao;
    private final ConfigDao configDao;

    public AdminService(Connection connection) {
        this.userDao = new UserDao(connection);
        this.otpCodeDao = new OtpCodeDao(connection);
        this.configDao = new ConfigDao(connection);
    }

    public String getAllUsers() throws SQLException {
        List<User> users = userDao.findAllExceptAdmin();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            sb.append(String.format("{\"id\":%d,\"username\":\"%s\",\"role\":\"%s\"}",
                    u.getId(), u.getUsername(), u.getRole()));
            if (i < users.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    public String updateConfig(HttpExchange exchange) throws IOException, SQLException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))) {
            String line;
            while ((line = br.readLine()) != null) {
                body.append(line);
            }
        }

        String[] parts = body.toString().split("&");
        Integer length = null, seconds = null;
        for (String part : parts) {
            if (part.startsWith("code_length=")) length = Integer.parseInt(part.substring(12));
            if (part.startsWith("expiry_seconds=")) seconds = Integer.parseInt(part.substring(15));
        }

        if (length != null && seconds != null) {
            configDao.update(length, seconds);
            return "{\"message\": \"Config updated\"}";
        }

        return "{\"error\": \"Invalid parameters\"}";
    }

    public String deleteUser(String userIdStr) throws SQLException {
        int userId = Integer.parseInt(userIdStr);
        otpCodeDao.deleteByUserId(userId);
        userDao.deleteById(userId);
        return "{\"message\": \"User deleted\"}";
    }
}