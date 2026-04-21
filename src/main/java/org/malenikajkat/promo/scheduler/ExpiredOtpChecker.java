package org.malenikajkat.promo.scheduler;

import org.malenikajkat.promo.dao.OtpCodeDao;
import org.malenikajkat.promo.model.OtpCode;
import org.malenikajkat.promo.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.Connection;
import java.util.List;

public class ExpiredOtpChecker implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ExpiredOtpChecker.class);
    private final OtpCodeDao otpCodeDao;

    public ExpiredOtpChecker() {
        try {
            Connection connection = DatabaseConfig.getConnection();
            this.otpCodeDao = new OtpCodeDao(connection);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize ExpiredOtpChecker", e);
        }
    }

    @Override
    public void run() {
        try {
            List<OtpCode> expiredCodes = otpCodeDao.findExpired();
            for (OtpCode code : expiredCodes) {
                otpCodeDao.updateStatus(code.getCode(), "EXPIRED");
                logger.info("Marked OTP code {} as EXPIRED", code.getCode());
            }
        } catch (Exception e) {
            logger.error("Error checking expired OTP codes", e);
        }
    }
}