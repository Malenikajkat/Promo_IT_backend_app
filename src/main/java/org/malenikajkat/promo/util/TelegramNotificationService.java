package org.malenikajkat.promo.util;

import org.malenikajkat.promo.config.PropertiesLoader;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class TelegramNotificationService {
    private final String telegramApiUrl;
    private final String chatId;

    public TelegramNotificationService() {
        Properties props = PropertiesLoader.load("telegram.properties");
        String botToken = props.getProperty("telegram.bot.token");
        this.chatId = props.getProperty("telegram.chat.id");
        this.telegramApiUrl = "https://api.telegram.org/bot" + botToken + "/sendMessage";
    }

    public void sendCode(String recipient, String code) {
        String message = recipient + ", your confirmation code is: " + code;
        String encodedMessage = urlEncode(message);
        String url = String.format("%s?chat_id=%s&text=%s", telegramApiUrl, chatId, encodedMessage);
        sendTelegramRequest(url);
    }

    private void sendTelegramRequest(String url) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.err.println("Telegram API error: " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Error sending Telegram message: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}