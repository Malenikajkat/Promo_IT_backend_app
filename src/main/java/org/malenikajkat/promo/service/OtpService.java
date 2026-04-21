package org.malenikajkat.promo.service;

import org.malenikajkat.promo.dao.OtpCodeDao;
import org.malenikajkat.promo.dao.ConfigDao;
import org.malenikajkat.promo.model.OtpCode;
import org.malenikajkat.promo.config.DatabaseConfig;
import org.malenikajkat.promo.service.NotificationService;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class OtpService {
    private final OtpCodeDao otpCodeDao;
    private final ConfigDao configDao;
    private final NotificationService notificationService;

    public OtpService(Connection connection) {
        this.otpCodeDao = new OtpCodeDao(connection);
        this.configDao = new ConfigDao(connection);
        this.notificationService = new NotificationService();
    }

    public void generateAndSendCode(String username, String operationId, String channel) throws SQLException {
        var config = configDao.find();
        int length = config.getCodeLength();
        int expirySeconds = config.getExpirySeconds();

        String code = generateNumericCode(length);
        Date expiresAt = Date.from(LocalDateTime.now().plusSeconds(expirySeconds)
                .atZone(ZoneId.systemDefault()).toInstant());

        OtpCode otpCode = new OtpCode(0, username, code, "ACTIVE", new Date(), expiresAt, operationId);
        otpCodeDao.save(otpCode);

        notificationService.sendCode(username, code, channel);
    }

    public boolean validateCode(String code) throws SQLException {
        OtpCode otpCode = otpCodeDao.findByCode(code);
        if (otpCode == null || "USED".equals(otpCode.getStatus()) || "EXPIRED".equals(otpCode.getStatus())) {
            return false;
        }

        Date now = new Date();
        if (now.after(otpCode.getExpiresAt())) {
            otpCodeDao.updateStatus(code, "EXPIRED");
            return false;
        }

        otpCodeDao.updateStatus(code, "USED");
        return true;
    }

    public void expireOldCodes() throws SQLException {
        var expired = otpCodeDao.findExpired();
        for (var otpCode : expired) {
            otpCodeDao.updateStatus(otpCode.getCode(), "EXPIRED");
        }
    }

    private String generateNumericCode(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }
}