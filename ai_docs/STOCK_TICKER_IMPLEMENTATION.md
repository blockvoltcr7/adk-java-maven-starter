# StockTicker Agent Implementation Guide

## Overview

The **StockTicker** agent demonstrates how to empower LLM agents with custom tools using the Google ADK framework. This implementation showcases:

- Creating custom Java methods as agent tools using `FunctionTool`
- Using `@Schema` annotations to help the LLM understand when and how to call tools
- Implementing proper error handling for tool responses
- Building a stock price lookup system with mock data

## Architecture

### Key Components

1. **LlmAgent Configuration**: Sets up the agent with name, instructions, model, and tools
2. **Custom Tool Method**: `lookupStockTicker()` - A static method annotated with `@Schema`
3. **Function Tool Registration**: `FunctionTool.create()` registers the method with the agent
4. **Environment Setup**: Uses `EnvLoader` to load API keys from `.env` file

## Implementation Details

### 1. Agent Configuration

```java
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
```

**Key Points:**
- Clear instructions tell the LLM **when** to use the tool
- The tool is registered using `FunctionTool.create()` with class and method name
- Uses Gemini 2.5 Flash model for fast responses

### 2. Custom Tool Method with @Schema Annotations

```java
@Schema(
    name = "lookup_stock_ticker",
    description = "Lookup stock price for a given company or ticker"
)
public static Map<String, String> lookupStockTicker(
    @Schema(name = "company_name_or_stock_ticker", 
            description = "The company name or stock ticker")
    String ticker) {
    // Implementation...
}
```

**Critical Concepts:**
- **Method-level `@Schema`**: Tells the LLM the tool's name and what it does
- **Parameter-level `@Schema`**: Describes each parameter so the LLM knows what to pass
- **Return Type**: Must be `Map<String, String>` for proper ADK integration

### 3. Response Format

The tool returns different map structures for success vs. error:

**Success Response:**
```java
Map.of(
    "success", "true",
    "stock_price", "$150.25",
    "ticker", "GOOGL"
)
```

**Error Response:**
```java
Map.of(
    "success", "false",
    "error", "Unable to retrieve stock price for 'XYZ'. Ticker not found in database."
)
```

**Why This Matters:**
- Consistent `success` field helps the LLM understand if the operation succeeded
- The `error` field provides context for failures
- The LLM uses these responses to generate appropriate user-facing messages

### 4. Mock Data Implementation

The current implementation includes a hardcoded stock database:

```java
Map<String, String> stockDatabase = Map.of(
    "GOOGL", "150.25",
    "AAPL", "180.50",
    "MSFT", "375.80",
    "TSLA", "245.30",
    "AMZN", "155.75"
    // ... and company name aliases
);
```

**Features:**
- Case-insensitive ticker matching (normalized to uppercase)
- Supports both ticker symbols (GOOGL) and company names (GOOGLE)
- Returns formatted prices with dollar signs

## Running the Agent

### Option 1: Using the Shell Script (Recommended)

```bash
./src/main/resources/scripts/run-stock-ticker.sh
```

This script:
1. Loads environment variables from `.env` file
2. Exports them before starting the JVM
3. Compiles and runs the agent via Maven

### Option 2: Using Maven Directly

```bash
mvn compile exec:java -Dexec.mainClass=com.example.agent.StockTicker
```

**Note:** Ensure `GOOGLE_API_KEY` is set in your environment or `.env` file.

### Accessing the Agent

Once running, open **http://localhost:8080** in your browser to access the ADK Dev UI.

## Testing the Agent

### Example Queries

Try these questions to see the tool in action:

1. **"What's the stock price of Google?"**
   - Agent should call `lookup_stock_ticker` with "Google"
   - Returns: $150.25

2. **"How much is AAPL trading at?"**
   - Agent calls the tool with "AAPL"
   - Returns: $180.50

3. **"Give me the price for XYZ"**
   - Agent calls the tool with "XYZ"
   - Returns error message about ticker not found

4. **"Compare prices of Microsoft and Tesla"**
   - Agent makes multiple tool calls
   - Presents comparative information

### What to Observe

- **Tool Invocation**: Watch the Dev UI show when the agent decides to call the tool
- **Parameter Extraction**: See how the LLM extracts the ticker from natural language
- **Response Formatting**: Notice how the agent presents the raw data in a user-friendly way
- **Error Handling**: Test with invalid tickers to see error handling

## Key Learning Points

### Why Agents Need Tools

LLMs have limitations:
- **Frozen Knowledge**: Training data is static and dated
- **No External Access**: Can't query APIs or databases
- **No Real-time Data**: Can't get current information

Tools solve these problems by letting agents:
- Access real-time data (stock prices, weather, news)
- Query private APIs and databases
- Perform actions (send emails, create files, etc.)

### How @Schema Works

The `@Schema` annotation creates a contract between your Java code and the LLM:

1. **Discovery**: The LLM sees tool descriptions in its context
2. **Decision**: Based on user input, it decides which tool to call
3. **Invocation**: The ADK framework calls your Java method with extracted parameters
4. **Response**: Your method returns data, which the LLM uses to formulate a response

### Best Practices

1. **Clear Tool Descriptions**: Be specific about what the tool does
2. **Explicit Instructions**: Tell the agent when to use tools in the instruction prompt
3. **Structured Responses**: Always include success/error indicators
4. **Error Handling**: Provide helpful error messages for debugging
5. **Type Safety**: Use appropriate Java types for parameters and return values

## Extending the Implementation

### Add Real API Integration

Replace the mock database with a real stock API:

```java
// Example: Integrate with Alpha Vantage, Yahoo Finance, etc.
public static Map<String, String> lookupStockTicker(String ticker) {
    try {
        String apiUrl = "https://api.example.com/stock/" + ticker;
        // Make HTTP request...
        // Parse response...
        return Map.of("success", "true", "stock_price", price);
    } catch (Exception e) {
        return Map.of("error", "API call failed: " + e.getMessage());
    }
}
```

### Add More Parameters

Extend the tool with additional parameters:

```java
@Schema(name = "date", description = "Optional date for historical prices")
String date
```

### Add More Tools

Register multiple tools for comprehensive functionality:

```java
.tools(
    FunctionTool.create(StockTicker.class, "lookupStockTicker"),
    FunctionTool.create(StockTicker.class, "getMarketNews"),
    FunctionTool.create(StockTicker.class, "compareStocks")
)
```

## Troubleshooting

### Tool Not Being Called

**Problem**: Agent doesn't use the tool when expected

**Solutions**:
1. Check instruction prompt - be explicit about when to use the tool
2. Verify `@Schema` name matches what you reference in instructions
3. Ensure tool description is clear and relevant

### API Key Errors

**Problem**: "API key not valid" errors

**Solutions**:
1. Verify `.env` file exists in project root
2. Use the shell script (loads env vars before JVM starts)
3. Check `GOOGLE_API_KEY` is correctly set

### Compilation Errors

**Problem**: Missing imports or annotations

**Solutions**:
1. Run `mvn clean compile` to refresh dependencies
2. Verify `google-adk` version in `pom.xml`
3. Check all imports are from `com.google.adk.*`

## Related Files

- **Main Implementation**: `src/main/java/com/example/agent/StockTicker.java`
- **Run Script**: `src/main/resources/scripts/run-stock-ticker.sh`
- **Environment Loader**: `src/main/java/com/example/agent/util/EnvLoader.java`
- **Project Config**: `pom.xml`

## Next Steps

1. **Test the Implementation**: Run the agent and try various stock queries
2. **Customize the Data**: Add more ticker symbols to the mock database
3. **Integrate Real APIs**: Connect to actual stock price services
4. **Add Error Scenarios**: Test edge cases and error handling
5. **Create More Tools**: Build additional financial analysis tools

---

**Congratulations!** You've successfully implemented a custom tool for an LLM agent. This pattern can be applied to any domain where you need to give agents the ability to interact with external systems or perform specialized computations.

