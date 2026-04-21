package org.malenikajkat.promo.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.malenikajkat.promo.model.OtpCode;

public class OtpCodeDao {
    private final Connection connection;

    public OtpCodeDao(Connection connection) {
        this.connection = connection;
    }

    public void save(OtpCode code) throws SQLException {
        String sql = "INSERT INTO otp_codes (user_id, code, status, created_at, expires_at, operation_id) VALUES ((SELECT id FROM users WHERE username = ?), ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, code.getUsername());
            ps.setString(2, code.getCode());
            ps.setString(3, code.getStatus());
            ps.setTimestamp(4, new Timestamp(code.getCreatedAt().getTime()));
            ps.setTimestamp(5, new Timestamp(code.getExpiresAt().getTime()));
            ps.setString(6, code.getOperationId());
            ps.executeUpdate();
        }
    }

    public OtpCode findByCode(String code) throws SQLException {
        String sql = "SELECT oc.code, u.username, oc.status, oc.created_at, oc.expires_at, oc.operation_id FROM otp_codes oc JOIN users u ON oc.user_id = u.id WHERE oc.code = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new OtpCode(
                        0,
                        rs.getString("username"),
                        rs.getString("code"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at"),
                        rs.getTimestamp("expires_at"),
                        rs.getString("operation_id")
                    );
                }
            }
        }
        return null;
    }

    public void updateStatus(String code, String status) throws SQLException {
        String sql = "UPDATE otp_codes SET status = ? WHERE code = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, code);
            ps.executeUpdate();
        }
    }

    public List<OtpCode> findExpired() throws SQLException {
        String sql = "SELECT oc.code, u.username, oc.status, oc.expires_at FROM otp_codes oc JOIN users u ON oc.user_id = u.id WHERE status = 'ACTIVE' AND expires_at < NOW()";
        List<OtpCode> expired = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                expired.add(new OtpCode(
                    0,
                    rs.getString("username"),
                    rs.getString("code"),
                    rs.getString("status"),
                    null,
                    rs.getTimestamp("expires_at"),
                    null
                ));
            }
        }
        return expired;
    }

    public void deleteByUserId(int userId) throws SQLException {
        String sql = "DELETE FROM otp_codes WHERE user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }
}