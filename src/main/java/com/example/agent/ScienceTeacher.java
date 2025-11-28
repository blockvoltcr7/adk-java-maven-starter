package com.example.agent;

import com.example.agent.util.EnvLoader;
import com.google.adk.agents.LlmAgent;
import com.google.adk.web.AdkWebServer;

import io.github.cdimascio.dotenv.Dotenv;

public class ScienceTeacher {

    public static void main(String[] args) {
        // Load environment variables from .env file
        Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .systemProperties()  // Load into system properties
            .load();

        // Debug: Print if API key was loaded
        String apiKey = dotenv.get("GOOGLE_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            System.out.println("✓ GOOGLE_API_KEY loaded from .env file (length: " + apiKey.length() + ")");
        } else {
            System.err.println("✗ GOOGLE_API_KEY not found in .env file");
        }

        AdkWebServer.start(
            LlmAgent.builder()
                .name("science-teacher")
                .description("A friendly science teacher")
                .instruction("""
                    You are a science teacher for teenagers.
                    You explain science concepts in a simple, concise and direct way.
                    """)
                .model("gemini-2.5-flash")
                .build()
        );
    }
}
