package org.malenikajkat.promo.service;

import org.malenikajkat.promo.util.EmailNotificationService;
import org.malenikajkat.promo.util.SmsNotificationService;
import org.malenikajkat.promo.util.TelegramNotificationService;
import org.malenikajkat.promo.util.FileNotificationService;

public class NotificationService {
    private final EmailNotificationService emailService = new EmailNotificationService();
    private final SmsNotificationService smsService = new SmsNotificationService();
    private final TelegramNotificationService telegramService = new TelegramNotificationService();
    private final FileNotificationService fileService = new FileNotificationService();

    public void sendCode(String recipient, String code, String channel) {
        switch (channel.toLowerCase()) {
            case "email":
                emailService.sendCode(recipient, code);
                break;
            case "sms":
                smsService.sendCode(recipient, code);
                break;
            case "telegram":
                telegramService.sendCode(recipient, code);
                break;
            case "file":
                fileService.saveCode(recipient, code);
                break;
        }
    }
}