package io.github.kedrick07.deskperate.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/** Non-secret settings loaded from an optional local properties file. */
public record AppConfig(PaymentMode paymentMode) {

    /** Reads non-secret settings from {@code application.local.properties}. */
    public static AppConfig load() throws IOException {
        Properties properties = new Properties();
        Path localFile = Path.of("application.local.properties");
        if (Files.exists(localFile)) {
            try (InputStream input = Files.newInputStream(localFile)) {
                properties.load(input);
            }
        }
        String configuredMode = properties.getProperty("payment.mode", "mock");
        return new AppConfig(PaymentMode.parse(configuredMode));
    }

    public enum PaymentMode {
        MOCK,
        SANDBOX;

        private static PaymentMode parse(String value) {
            return switch (value.strip().toLowerCase(Locale.ROOT)) {
                case "mock" -> MOCK;
                case "sandbox" -> SANDBOX;
                default -> throw new IllegalArgumentException("payment.mode must be 'mock' or 'sandbox'");
            };
        }
    }
}
