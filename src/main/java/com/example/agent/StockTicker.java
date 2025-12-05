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
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;
import com.google.adk.web.AdkWebServer;

import java.util.Map;

public class StockTicker {

    public static void main(String[] args) {
        // Load environment variables from .env file
        EnvLoader.loadEnv();

        AdkWebServer.start(
            LlmAgent.builder()
                .name("stock_agent")
                .instruction("""
                    You are a stock exchange ticker expert.
                    When asked about the stock price of a company,
                    use the `lookup_stock_ticker` tool to find the information.
                    Present the results in a clear and professional manner.
                    """)
                .model("gemini-2.5-flash")
                .tools(FunctionTool.create(StockTicker.class, "lookupStockTicker"))
                .build()
        );
    }

    @Schema(
        name = "lookup_stock_ticker",
        description = "Lookup stock price for a given company or ticker"
    )
    public static Map<String, String> lookupStockTicker(
        @Schema(name = "company_name_or_stock_ticker", description = "The company name or stock ticker")
        String ticker) {

        // Normalize ticker to uppercase for consistent matching
        String normalizedTicker = ticker.toUpperCase().trim();

        // Mock stock price database
        Map<String, String> stockDatabase = Map.of(
            "GOOGL", "150.25",
            "GOOGLE", "150.25",
            "AAPL", "180.50",
            "APPLE", "180.50",
            "MSFT", "375.80",
            "MICROSOFT", "375.80",
            "TSLA", "245.30",
            "TESLA", "245.30",
            "AMZN", "155.75",
            "AMAZON", "155.75"
        );

        // Check if ticker exists in our database
        if (stockDatabase.containsKey(normalizedTicker)) {
            String price = stockDatabase.get(normalizedTicker);
            return Map.of(
                "success", "true",
                "stock_price", "$" + price,
                "ticker", normalizedTicker
            );
        } else {
            // Return error for unknown ticker
            return Map.of(
                "success", "false",
                "error", "Unable to retrieve stock price for '" + ticker + "'. Ticker not found in database."
            );
        }
    }
}

