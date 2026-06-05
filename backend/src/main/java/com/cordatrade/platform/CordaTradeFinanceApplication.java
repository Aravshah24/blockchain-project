package com.cordatrade.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@ConfigurationPropertiesScan
public class CordaTradeFinanceApplication {

    static {
        loadEnv();
    }

    private static void loadEnv() {
        try {
            java.nio.file.Path[] paths = {
                java.nio.file.Paths.get("../.env"),
                java.nio.file.Paths.get(".env")
            };
            for (java.nio.file.Path envPath : paths) {
                if (java.nio.file.Files.exists(envPath)) {
                    java.util.List<String> lines = java.nio.file.Files.readAllLines(envPath);
                    for (String line : lines) {
                        line = line.trim();
                        if (!line.isEmpty() && !line.startsWith("#") && line.contains("=")) {
                            int index = line.indexOf("=");
                            String key = line.substring(0, index).trim();
                            String value = line.substring(index + 1).trim();
                            if (value.startsWith("\"") && value.endsWith("\"")) {
                                value = value.substring(1, value.length() - 1);
                            } else if (value.startsWith("'") && value.endsWith("'")) {
                                value = value.substring(1, value.length() - 1);
                            }
                            System.setProperty(key, value);
                        }
                    }
                }
            }
            
            // Conditionally disable embedded MongoDB if a custom non-local MONGODB_URI is provided
            String mongoUri = System.getProperty("MONGODB_URI");
            if (mongoUri != null && !mongoUri.contains("localhost") && !mongoUri.contains("127.0.0.1")) {
                System.setProperty("app.mongodb.embedded", "false");
                System.out.println(">>> Detected custom MONGODB_URI. Disabling embedded Mongo server.");
            }
        } catch (Exception e) {
            System.err.println("Warning: Failed to load .env file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(CordaTradeFinanceApplication.class, args);
    }
}
