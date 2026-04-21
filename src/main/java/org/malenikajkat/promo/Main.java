package org.malenikajkat.promo;

import com.sun.net.httpserver.HttpServer;
import org.malenikajkat.promo.controller.*;
import org.malenikajkat.promo.config.DatabaseConfig;
import org.malenikajkat.promo.service.SchedulerService;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicReference;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("Checking database connection...");
            Connection connection = DatabaseConfig.getConnection();
            if (connection.isValid(5)) {
                System.out.println("Database connected successfully.");
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        AtomicReference<HttpServer> serverRef = new AtomicReference<>();

        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress(8080), 0);
            serverRef.set(server);
        } catch (IOException e) {
            System.err.println("Could not start server on port 8080: " + e.getMessage());
            return;
        }

        server.createContext("/api/auth/register", new AuthController());
        server.createContext("/api/auth/login", new AuthController());
        server.createContext("/api/admin/users", new AdminController());
        server.createContext("/api/admin/config", new AdminController());
        server.createContext("/api/admin/user/", new AdminController());
        server.createContext("/api/user/generate-otp", new UserController());
        server.createContext("/api/user/validate-otp", new UserController());

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on port 8080");

        SchedulerService schedulerService = new SchedulerService();
        schedulerService.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down...");
            schedulerService.shutdown();
            HttpServer localServer = serverRef.get();
            if (localServer != null) {
                localServer.stop(5);
            }
        }));
    }
}