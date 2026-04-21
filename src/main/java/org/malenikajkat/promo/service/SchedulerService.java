package org.malenikajkat.promo.service;

import org.malenikajkat.promo.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SchedulerService {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public void start() {
        scheduler.scheduleAtFixedRate(this::checkExpiredOtps, 0, 30, TimeUnit.SECONDS);
    }

    private void checkExpiredOtps() {
        try (Connection connection = DatabaseConfig.getConnection()) {
            OtpService otpService = new OtpService(connection);
            otpService.expireOldCodes();
        } catch (SQLException e) {
            System.err.println("Error checking expired OTP codes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}