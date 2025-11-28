package com.example.agent.util;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Utility class to load environment variables from .env file
 * and make them available as system properties.
 *
 * NOTE: This class primarily loads into System.setProperty() for applications
 * that check system properties. The recommended approach is to use the shell
 * scripts (run-science-teacher.sh, run-hello-weather-agent.sh) which export
 * environment variables BEFORE the JVM starts. This is more reliable than
 * trying to modify the environment at runtime.
 */
public class EnvLoader {

    /**
     * Loads environment variables from .env file into system properties.
     *
     * The shell scripts handle exporting to actual environment variables,
     * so this mainly serves as a fallback for system properties access.
     */
    public static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

        // Load .env entries into system properties
        // This is useful for libraries that check System.getProperty()
        dotenv.entries().forEach(entry -> {
            String key = entry.getKey();
            String value = entry.getValue();
            System.setProperty(key, value);
        });

        // Log success status
        String apiKey = dotenv.get("GOOGLE_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            System.out.println("✓ Environment loaded from .env file");
        } else {
            System.err.println("⚠ GOOGLE_API_KEY not found in .env file");
        }
    }
}


