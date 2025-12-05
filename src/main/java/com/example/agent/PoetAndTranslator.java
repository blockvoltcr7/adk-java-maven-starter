/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.agent;

import com.example.agent.util.EnvLoader;
import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.SequentialAgent;
import com.google.adk.web.AdkWebServer;

/**
 * PoetAndTranslator demonstrates the SequentialAgent pattern.
 *
 * This workflow executes agents in a fixed order:
 * 1. Poet Agent - Writes a short poem in English
 * 2. Translator Agent - Translates the poem into French while preserving rhyme
 *
 * The outputKey() mechanism saves the first agent's result to shared state,
 * which is then injected into the second agent's instructions using {poem} placeholder.
 *
 * This systematic decomposition ensures deterministic execution where each step
 * can depend on the previous one, like an assembly line.
 */
public class PoetAndTranslator {

    public static void main(String[] args) {
        // Load environment variables from .env file
        EnvLoader.loadEnv();

        // Define the Poet Agent - writes short poems in English
        LlmAgent poet = LlmAgent.builder()
            .name("poet-agent")
            .description("Poet writing poems")
            .model("gemini-2.5-flash")
            .instruction("""
                You are a talented poet,
                who writes short and beautiful poems.
                """)
            .outputKey("poem")  // Save result to shared state with key "poem"
            .build();

        // Define the Translator Agent - translates English to French
        LlmAgent translator = LlmAgent.builder()
            .name("translator-agent")
            .description("English to French translator")
            .model("gemini-2.5-flash")
            .instruction("""
                As an expert English-French translator,
                your role is to translate the following poem into French,
                ensuring the poem still rhymes even after translation:
                
                {poem}
                """)
            .outputKey("translated-poem")  // Save translation to shared state
            .build();

        // Create and start the Sequential Agent workflow
        AdkWebServer.start(SequentialAgent.builder()
            .name("poet-and-translator")
            .subAgents(poet, translator)  // Execute in order: poet -> translator
            .build());
    }
}

