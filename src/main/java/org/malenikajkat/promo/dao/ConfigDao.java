package org.malenikajkat.promo.dao;

import java.sql.*;
import org.malenikajkat.promo.model.OtpConfig;

public class ConfigDao {
    private final Connection connection;

    public ConfigDao(Connection connection) {
        this.connection = connection;
    }

    public OtpConfig find() throws SQLException {
        String sql = "SELECT code_length, expiry_seconds FROM otp_config WHERE id = 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return new OtpConfig(
                    rs.getInt("code_length"),
                    rs.getInt("expiry_seconds")
                );
            }
        }
        return null;
    }

    public void update(int codeLength, int expirySeconds) throws SQLException {
        String sql = "UPDATE otp_config SET code_length = ?, expiry_seconds = ? WHERE id = 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, codeLength);
            ps.setInt(2, expirySeconds);
            ps.executeUpdate();
        }
    }
}