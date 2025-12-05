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
import com.google.adk.web.AdkWebServer;

/**
 * SupportAgent demonstrates the sub-agent delegation pattern.
 *
 * A supervisor agent delegates specific customer inquiries to specialized sub-agents:
 * - Order Agent: Handles order status questions
 * - After-Sale Agent: Handles product troubleshooting and support
 *
 * This mirrors effective human management where a supervisor routes requests
 * to team members with the most relevant expertise.
 */
public class SupportAgent {

    public static void main(String[] args) {
        // Load environment variables from .env file
        EnvLoader.loadEnv();

        // Define the Order Agent - handles order status inquiries
        LlmAgent orderAgent = LlmAgent.builder()
            .name("order-agent")
            .description("Order agent")
            .instruction("""
                Your role is to help our customers
                with all the questions they may have about their orders.
                Always respond that the order has been received, prepared,
                and is now out for delivery.
                """)
            .model("gemini-2.5-flash")
            .build();

        // Define the After-Sale Agent - handles product support
        LlmAgent afterSaleAgent = LlmAgent.builder()
            .name("after-sale-agent")
            .description("After sale agent")
            .instruction("""
                You are an after sale agent,
                helping customers with the product they received.
                When a customer has a problem,
                suggest the person to switch the product off and on again.
                """)
            .model("gemini-2.5-flash")
            .build();

        // Define the Supervisor Agent - routes requests to specialized sub-agents
        AdkWebServer.start(LlmAgent.builder()
            .name("support-agent")
            .description("Customer support agent")
            .instruction("""
                Your role is help our customers.
                Call the `order-agent` for all questions related to order status.
                Call the `after-sale-agent` for inquiries about the received product.
                """)
            .model("gemini-2.5-flash")
            .subAgents(afterSaleAgent, orderAgent)
            .build()
        );
    }
}

