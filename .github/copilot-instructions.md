# GitHub Copilot Instructions - ADK Java Agent Template

> **Roles:** Senior Java Developer | AI Agent Developer | Backend Engineer  
> **Generated:** 2025-11-28 UTC  
> **Primary Technology:** Java 17 with Google ADK (Agent Development Kit) 0.3.0

---

## Project Overview

This is a template project for building conversational AI agents using **Google's Agent Development Kit (ADK)** with Java and Maven. The project demonstrates how to create LLM-powered agents with custom tools/functions, supporting both CLI and web-based Dev UI interaction modes. Example agents include weather assistants, science teachers, and stock tickers that leverage Gemini models for natural language understanding.

---

## Technology Stack (Exact Versions)

| Category | Technology | Version | Purpose |
|----------|------------|---------|---------|
| Language | Java | 17 | Primary language (source & target) |
| Build Tool | Maven | 3.x | Dependency management & build lifecycle |
| Framework | Google ADK | 0.3.0 | Agent Development Kit for LLM agents |
| Framework | Google ADK Dev | 0.3.0 | Development web UI for agent debugging |
| Runtime | JVM | 17+ | Java execution environment |
| Config Library | dotenv-java | 3.2.0 | Load environment variables from .env files |
| LLM Model | Gemini 2.5 Flash | Latest | Google's generative AI model |
| Web Server | Spring Boot (embedded via ADK) | Embedded | Web server for Dev UI (port 8080) |

---

## Architecture Guidelines

**Layering:**
- **Agent Layer** (`com.example.agent`): Contains agent definitions with instructions, tools, and entry points
- **Utility Layer** (`com.example.agent.util`): Shared utilities like environment loading
- **Resources Layer** (`src/main/resources/scripts`): Shell scripts for launching agents

**Module Structure:**
```
src/main/java/com/example/agent/
├── [AgentName].java         # One agent per file, self-contained
└── util/
    └── EnvLoader.java       # Environment configuration helper
src/main/resources/scripts/
├── run-[agent-name].sh      # Launch script for each agent
└── kill-port-8080.sh        # Utility to free web server port
```

**Agent Architecture Pattern:**
Each agent follows this structure:
1. **Static Agent Initialization** - Build agent with `LlmAgent.builder()`
2. **Tool Methods** - Static methods annotated with `@Schema` for function calling
3. **Main Method** - Entry point that loads environment and starts agent (CLI or Web UI)

**Dependency Flow:**
- Agents depend on: ADK framework, tool methods, utility classes
- Tools are self-contained static methods
- Environment loading happens before agent initialization

**Cross-Module Communication:**
- Agents are standalone; no inter-agent communication
- Tools return `Map<String, String>` for structured responses
- Agent-to-LLM communication via ADK's Content/Part API

---

## General Coding Standards

**Naming Conventions:**
- Files: `PascalCase.java` matching class name (e.g., `StockTicker.java`, `HelloWeatherAgent.java`)
- Classes/Agents: `PascalCase` (e.g., `ScienceTeacher`, `HelloWeatherAgent`)
- Functions/Methods: `camelCase` (e.g., `getWeather`, `lookupStockTicker`, `loadEnv`)
- Variables: `camelCase` (e.g., `userInput`, `apiKey`, `stockDatabase`, `normalizedTicker`)
- Constants: `UPPER_SNAKE_CASE` (e.g., `ROOT_AGENT`, `PROJECT_ROOT`, `PORT`)

**Package Structure:**
- Base package: `com.example.agent`
- Utilities: `com.example.agent.util`
- All agents in same package level for simplicity

**Error Handling:**
Always provide graceful error responses in tool methods. Return structured error information rather than throwing exceptions:

```java
@Schema(name = "lookup_stock_ticker", description = "Lookup stock price for a given company or ticker")
public static Map<String, String> lookupStockTicker(
    @Schema(name = "company_name_or_stock_ticker", description = "The company name or stock ticker")
    String ticker) {
    
    String normalizedTicker = ticker.toUpperCase().trim();
    
    if (stockDatabase.containsKey(normalizedTicker)) {
        String price = stockDatabase.get(normalizedTicker);
        return Map.of(
            "success", "true",
            "stock_price", "$" + price,
            "ticker", normalizedTicker
        );
    } else {
        // Return error as structured data, not exception
        return Map.of(
            "success", "false",
            "error", "Unable to retrieve stock price for '" + ticker + "'. Ticker not found in database."
        );
    }
}
```

**Configuration Management:**
- **Always** use `.env` files for API keys and sensitive configuration
- Load environment via `EnvLoader.loadEnv()` at the start of `main()`
- Access environment variables through the exported shell environment (not System.getProperty)
- Example environment variables: `GOOGLE_API_KEY`, `GOOGLE_GENAI_USE_VERTEXAI`

**NEVER Do:**
- ❌ Hardcode API keys or secrets in source code
- ❌ Commit `.env` files to version control (already in `.gitignore`)
- ❌ Use `System.out.println` for logging in production (use proper logging if needed)
- ❌ Use `Thread.sleep` in agent code (use ADK's async/reactive patterns)
- ❌ Throw exceptions from tool methods (return error Maps instead)
- ❌ Modify environment variables at runtime (load before JVM starts via shell scripts)

---

## Framework-Specific Patterns (Google ADK)

**Agent Definition Pattern:**
Always define agents using the builder pattern with these required components:

```java
public class StockTicker {
    public static void main(String[] args) {
        // ALWAYS load environment first
        EnvLoader.loadEnv();

        AdkWebServer.start(
            LlmAgent.builder()
                .name("stock_agent")                    // Unique agent identifier
                .instruction("""                         // System prompt (multiline text block)
                    You are a stock exchange ticker expert.
                    When asked about the stock price of a company,
                    use the `lookup_stock_ticker` tool to find the information.
                    Present the results in a clear and professional manner.
                    """)
                .model("gemini-2.5-flash")              // Model name
                .tools(FunctionTool.create(StockTicker.class, "lookupStockTicker"))
                .build()
        );
    }
}
```

**Tool/Function Definition Pattern:**
Tools are static methods annotated with `@Schema`. Use this pattern:

```java
@Schema(
    name = "lookup_stock_ticker",                       // Tool name (snake_case)
    description = "Lookup stock price for a given company or ticker"
)
public static Map<String, String> lookupStockTicker(
    @Schema(name = "company_name_or_stock_ticker", description = "The company name or stock ticker")
    String ticker) {
    
    // 1. Normalize/validate input
    String normalizedTicker = ticker.toUpperCase().trim();
    
    // 2. Business logic
    Map<String, String> stockDatabase = Map.of(
        "GOOGL", "150.25",
        "AAPL", "180.50"
    );
    
    // 3. Return structured response with success indicator
    if (stockDatabase.containsKey(normalizedTicker)) {
        return Map.of(
            "success", "true",
            "stock_price", "$" + stockDatabase.get(normalizedTicker),
            "ticker", normalizedTicker
        );
    } else {
        return Map.of(
            "success", "false",
            "error", "Unable to retrieve stock price for '" + ticker + "'. Ticker not found."
        );
    }
}
```

**Two Agent Execution Modes:**

**Mode 1: Web UI (Recommended for Development)**
```java
public static void main(String[] args) {
    EnvLoader.loadEnv();
    AdkWebServer.start(ROOT_AGENT);
    // Starts server on http://localhost:8080
}
```

**Mode 2: Command-Line Interface**
```java
public static void main(String[] args) {
    EnvLoader.loadEnv();
    
    RunConfig runConfig = RunConfig.builder().build();
    InMemoryRunner runner = new InMemoryRunner(ROOT_AGENT);
    Session session = runner.sessionService()
        .createSession(runner.appName(), "user1234")
        .blockingGet();
    
    try (Scanner scanner = new Scanner(System.in, UTF_8)) {
        while (true) {
            System.out.print("\nYou > ");
            String userInput = scanner.nextLine();
            if ("quit".equalsIgnoreCase(userInput)) break;
            
            Content userMsg = Content.fromParts(Part.fromText(userInput));
            Flowable<Event> events = runner.runAsync(session.userId(), session.id(), userMsg, runConfig);
            
            System.out.print("\nAgent > ");
            events.blockingForEach(event -> {
                if (event.finalResponse()) {
                    System.out.println(event.stringifyContent());
                }
            });
        }
    }
}
```

**Agent Instructions Best Practices:**
- Use Java text blocks (`"""..."""`) for multiline instructions
- Be explicit about when to use tools (`you MUST use`, `use the \`tool_name\` function`)
- Describe the agent's persona/role clearly
- Include output formatting expectations
- Keep instructions concise but complete

**Model Selection:**
- Default: `"gemini-2.5-flash"` (fast, cost-effective)
- For more complex reasoning: `"gemini-2.5-pro"` (not currently used in repo)
- Always specify as string in `.model()` builder method

---

## Security & Best Practices

**Authentication & Authorization:**
- API authentication handled via `GOOGLE_API_KEY` environment variable
- No user authentication implemented in template (agents are open)
- If deploying publicly, add authentication layer before agent endpoints

**Secret Management:**
- **ALWAYS** store secrets in `.env` file (never in code)
- `.env` is in `.gitignore` to prevent accidental commits
- Use `.env.example` as a template without real credentials
- Secrets are loaded via shell script export before JVM starts

**Environment Loading Pattern:**
```java
public static void loadEnv() {
    Dotenv dotenv = Dotenv.configure()
        .ignoreIfMissing()              // Don't fail if .env missing
        .load();

    // Load into system properties as fallback
    dotenv.entries().forEach(entry -> {
        System.setProperty(entry.getKey(), entry.getValue());
    });

    // Verify critical variables
    String apiKey = dotenv.get("GOOGLE_API_KEY");
    if (apiKey != null && !apiKey.isBlank()) {
        System.out.println("✓ Environment loaded from .env file");
    } else {
        System.err.println("⚠ GOOGLE_API_KEY not found in .env file");
    }
}
```

**Input Validation:**
Always validate and sanitize user input in tool methods:

```java
public static Map<String, String> lookupStockTicker(String ticker) {
    // Normalize input to prevent injection or unexpected behavior
    String normalizedTicker = ticker.toUpperCase().trim();
    
    // Validate input bounds
    if (normalizedTicker.isEmpty() || normalizedTicker.length() > 10) {
        return Map.of("success", "false", "error", "Invalid ticker format");
    }
    
    // Use immutable collections when possible
    Map<String, String> stockDatabase = Map.of(...);
    
    // Safe lookup with proper error handling
    // ... rest of logic
}
```

**API Security:**
- Web UI runs on `localhost:8080` by default (not exposed externally)
- No CORS configuration in template (local development only)
- If deploying: add CORS restrictions, rate limiting, authentication
- WebSocket buffer size increased for large messages: `10485760` bytes (10MB)

**Required Security Practices:**
- ✅ Load all secrets from environment variables
- ✅ Validate and normalize all tool inputs
- ✅ Use immutable collections (`Map.of`, `List.of`) where possible
- ✅ Return structured errors rather than throwing exceptions
- ✅ Keep dependencies updated (check for ADK updates)
- ✅ Never log sensitive data (API keys, user data)

---

## Testing Conventions

**Current State:**
This template project does **not include tests**. Testing infrastructure is not configured.

**Recommended Testing Approach (when adding tests):**

**Test Structure:**
- Unit tests: `src/test/java/com/example/agent/` (mirror main structure)
- Test naming: `[ClassName]Test.java` (e.g., `StockTickerTest.java`)
- Method naming: `testMethodName_Scenario_ExpectedResult()`

**Recommended Framework:**
- **JUnit 5** (Jupiter) for unit testing
- **Mockito** for mocking ADK components
- **AssertJ** or standard JUnit assertions

**Example Test Pattern (when implemented):**
```java
package com.example.agent;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StockTickerTest {
    
    @Test
    void testLookupStockTicker_ValidTicker_ReturnsPrice() {
        // Given
        String ticker = "AAPL";
        
        // When
        Map<String, String> result = StockTicker.lookupStockTicker(ticker);
        
        // Then
        assertEquals("true", result.get("success"));
        assertNotNull(result.get("stock_price"));
        assertEquals("AAPL", result.get("ticker"));
    }
    
    @Test
    void testLookupStockTicker_InvalidTicker_ReturnsError() {
        // Given
        String ticker = "INVALID";
        
        // When
        Map<String, String> result = StockTicker.lookupStockTicker(ticker);
        
        // Then
        assertEquals("false", result.get("success"));
        assertTrue(result.get("error").contains("not found"));
    }
    
    @Test
    void testLookupStockTicker_CaseInsensitive_Normalizes() {
        // Given
        String ticker = "aapl";  // lowercase
        
        // When
        Map<String, String> result = StockTicker.lookupStockTicker(ticker);
        
        // Then
        assertEquals("true", result.get("success"));
        assertEquals("AAPL", result.get("ticker"));  // normalized to uppercase
    }
}
```

**Testing Tool Methods:**
- ✅ Test tool methods as pure functions (static methods with input/output)
- ✅ Test both success and error paths
- ✅ Test input normalization (case, whitespace, special characters)
- ✅ Test boundary conditions (empty, null, too long)
- ❌ Don't test ADK framework internals
- ❌ Don't test LLM behavior (non-deterministic)

**Mocking ADK Components (if needed):**
When testing agent initialization or execution:
- Mock `InMemoryRunner` for CLI mode tests
- Mock `AdkWebServer` for web mode tests
- Focus on testing business logic in tool methods, not ADK integration

**Coverage Requirements:**
- Not configured (no jacoco or similar)
- Recommended: 80%+ coverage for tool methods
- Focus on critical business logic over boilerplate

---

## Development Workflow

**Code Formatting:**
- No formatter configured (Prettier, Spotless, etc.)
- Follow standard Java conventions:
  - 4 spaces indentation (inferred from existing code)
  - Opening braces on same line
  - Line length: ~120 characters
  - UTF-8 encoding (`project.build.sourceEncoding=UTF-8`)

**Linting:**
- No linter configured (Checkstyle, PMD, SpotBugs)
- Follow standard Java best practices
- IntelliJ IDEA default inspections recommended

**Pre-commit Hooks:**
- None configured (no Husky equivalent for Java)
- Recommended: Add Maven plugin for format/lint checks

**Project Build:**
```bash
# Compile project
mvn compile

# Clean and compile
mvn clean compile

# Package (creates JAR in target/)
mvn package
```

**Running Agents:**

**Method 1: Shell Scripts (Recommended)**
```bash
# Run specific agent
./src/main/resources/scripts/run-hello-weather-agent.sh
./src/main/resources/scripts/run-science-teacher.sh
./src/main/resources/scripts/run-stock-ticker.sh

# Kill process on port 8080
./src/main/resources/scripts/kill-port-8080.sh
```

**Method 2: Maven Directly**
```bash
# Load .env and run (bash/zsh)
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass=com.example.agent.StockTicker
```

**Method 3: IDE Run Configuration**
- IntelliJ IDEA: Create "Application" run config
- Main class: `com.example.agent.StockTicker`
- Environment: Load from `.env` file or add variables manually

**Shell Script Pattern:**
All agent launcher scripts follow this pattern:

```bash
#!/bin/bash

# Get project root (4 levels up from src/main/resources/scripts/)
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../../../" && pwd)"
ENV_FILE="$PROJECT_ROOT/.env"

# Check .env exists
if [ -f "$ENV_FILE" ]; then
    # Export all variables from .env (skip comments)
    export $(cat "$ENV_FILE" | grep -v '^#' | xargs)
    echo "✓ Environment variables loaded from $ENV_FILE"
else
    echo "✗ .env file not found at $ENV_FILE"
    exit 1
fi

# Change to project root
cd "$PROJECT_ROOT"

# Run Maven with specific main class
mvn compile exec:java -Dexec.mainClass=com.example.agent.ClassName
```

**CI/CD Pipeline:**
- **Not configured** - No GitHub Actions, Jenkins, or other CI
- Template is designed for local development

**Recommended CI Steps (when adding CI):**
1. Checkout code
2. Set up Java 17
3. Load secrets (GOOGLE_API_KEY) from CI secrets
4. Run `mvn clean compile`
5. Run tests: `mvn test` (when tests exist)
6. Build artifact: `mvn package`
7. (Optional) Deploy JAR or Docker image

**Deployment:**
- Not configured in template
- Agents run as standalone Java applications
- Deployment options:
  - JAR file: `java -jar target/adk-agents-1.0-SNAPSHOT.jar`
  - Docker: Create Dockerfile with Java 17 base image
  - Cloud Run / App Engine: Deploy as containerized app
  - Kubernetes: Deploy as service with environment secrets

**Logging:**
- Current: `System.out.println` and `System.err.println` for basic output
- ADK Dev UI provides event logging automatically
- Recommended for production: Add SLF4J + Logback
  ```java
  private static final Logger logger = LoggerFactory.getLogger(StockTicker.class);
  logger.info("Agent started");
  logger.error("Failed to load environment", e);
  ```

**Port Management:**
- Web UI uses port **8080** by default
- To free the port: `./src/main/resources/scripts/kill-port-8080.sh`
- To change port: Set environment variable `SERVER_PORT=9090` (Spring Boot convention)

**Environment File Structure:**
```dotenv
# .env.example (committed to repo)
GOOGLE_API_KEY=your_actual_api_key_here
GOOGLE_GENAI_USE_VERTEXAI=FALSE

# .env (gitignored, local only)
GOOGLE_API_KEY=actual_key_here_abc123xyz
GOOGLE_GENAI_USE_VERTEXAI=FALSE
```

---

## Agent-Specific Patterns

**Creating a New Agent:**
1. Create new file: `src/main/java/com/example/agent/MyAgent.java`
2. Follow this template:

```java
package com.example.agent;

import com.example.agent.util.EnvLoader;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;
import com.google.adk.web.AdkWebServer;
import java.util.Map;

public class MyAgent {

    public static void main(String[] args) {
        EnvLoader.loadEnv();

        AdkWebServer.start(
            LlmAgent.builder()
                .name("my_agent")
                .instruction("""
                    You are a helpful assistant that [describe purpose].
                    When asked about [task], use the `my_tool` function.
                    [Additional instructions...]
                    """)
                .model("gemini-2.5-flash")
                .tools(FunctionTool.create(MyAgent.class, "myTool"))
                .build()
        );
    }

    @Schema(
        name = "my_tool",
        description = "Description of what this tool does"
    )
    public static Map<String, String> myTool(
        @Schema(name = "param_name", description = "Parameter description")
        String param) {
        
        // Business logic here
        
        return Map.of(
            "success", "true",
            "result", "some value"
        );
    }
}
```

3. Create launcher script: `src/main/resources/scripts/run-my-agent.sh`
4. Copy pattern from existing scripts, change main class name

**Multi-Tool Agents:**
To add multiple tools to an agent:

```java
.tools(
    FunctionTool.create(MyAgent.class, "toolOne"),
    FunctionTool.create(MyAgent.class, "toolTwo"),
    FunctionTool.create(MyAgent.class, "toolThree")
)
```

**Tool Return Types:**
- Always return `Map<String, String>` for consistent structure
- Include `"success"` key: `"true"` or `"false"`
- Include `"error"` key for failures
- Include relevant data keys for success cases
- Example:
  ```java
  // Success
  Map.of("success", "true", "city", "Paris", "forecast", "Sunny, 24°C")
  
  // Failure
  Map.of("success", "false", "error", "City not found")
  ```

**Agent Instructions Tips:**
- Mention tool names explicitly: "use the `get_weather` function"
- Specify output format: "Present results in a clear and professional manner"
- Define personality: "You are a friendly assistant" vs "You are an expert analyst"
- Use imperative language: "You MUST use the tool" (stronger than "you can")
- Keep focused: One agent, one purpose

---

## Maven Configuration

**Key Properties:**
```xml
<properties>
    <adk.version>0.3.0</adk.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    
    <!-- WebSocket buffer size (10MB for large messages) -->
    <org.apache.tomcat.websocket.DEFAULT_BUFFER_SIZE>10485760</org.apache.tomcat.websocket.DEFAULT_BUFFER_SIZE>
    
    <!-- Request timeout (10 minutes for long-running interactions) -->
    <spring.mvc.async.request-timeout>600000</spring.mvc.async.request-timeout>
</properties>
```

**Required Dependencies:**
```xml
<!-- Core ADK -->
<dependency>
    <groupId>com.google.adk</groupId>
    <artifactId>google-adk</artifactId>
    <version>${adk.version}</version>
</dependency>

<!-- Development Web UI -->
<dependency>
    <groupId>com.google.adk</groupId>
    <artifactId>google-adk-dev</artifactId>
    <version>${adk.version}</version>
    <scope>compile</scope>
</dependency>

<!-- Environment variable loading -->
<dependency>
    <groupId>io.github.cdimascio</groupId>
    <artifactId>dotenv-java</artifactId>
    <version>3.2.0</version>
</dependency>
```

**Project Coordinates:**
- GroupId: `com.example.agent`
- ArtifactId: `adk-agents`
- Version: `1.0-SNAPSHOT`

---

## Common Patterns & Anti-Patterns

**✅ DO:**
- Use text blocks (`"""..."""`) for multiline strings (instructions, prompts)
- Normalize user input in tools (`.trim()`, `.toUpperCase()`, etc.)
- Return structured Maps with success/error indicators
- Load environment before any agent initialization
- Use static methods for tools (required by `FunctionTool.create()`)
- Provide descriptive `@Schema` annotations for tools and parameters
- Use immutable collections (`Map.of()`, `List.of()`) in tools
- Create one launcher script per agent

**❌ DON'T:**
- Don't hardcode API keys (use `.env`)
- Don't throw exceptions from tool methods (return error Maps)
- Don't use mutable state in tool methods (keep them pure/stateless)
- Don't forget to call `EnvLoader.loadEnv()` in `main()`
- Don't use `System.getenv()` for API key (rely on ADK's env handling)
- Don't commit `.env` files (already gitignored)
- Don't use instance methods as tools (must be static)
- Don't skip `@Schema` annotations (LLM needs them for function calling)

**Common Mistakes & Solutions:**

| Problem | Cause | Solution |
|---------|-------|----------|
| "API key not valid" error | Environment not loaded before agent starts | Use shell script or `set -a; source .env` before `mvn` |
| Tool not being called | Missing/poor `@Schema` description | Add clear, descriptive annotations explaining when to use tool |
| Port 8080 already in use | Previous agent still running | Run `./src/main/resources/scripts/kill-port-8080.sh` |
| Agent gives incorrect info | No tool provided, LLM hallucinates | Add appropriate tool and instruct agent to use it |
| Large messages fail | Default buffer too small | Already configured: 10MB WebSocket buffer |

---

## File Headers & License

All source files include Apache 2.0 license header:

```java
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
```

**When to include:**
- ✅ All Java source files in `src/main/java/`
- ❌ Configuration files (`.env`, `pom.xml`)
- ❌ Shell scripts (optional, currently not included)
- ❌ Documentation files (README, Markdown)

---

## Quick Reference

**Create New Agent Checklist:**
1. [ ] Create Java class in `com.example.agent` package
2. [ ] Add Apache 2.0 license header
3. [ ] Import required ADK classes
4. [ ] Define tool methods with `@Schema` annotations
5. [ ] Create `main()` with `EnvLoader.loadEnv()`
6. [ ] Build agent with `LlmAgent.builder()`
7. [ ] Choose execution mode (CLI or Web UI)
8. [ ] Create launcher script in `src/main/resources/scripts/`
9. [ ] Test with `.env` file configured
10. [ ] Update documentation if needed

**Essential Imports:**
```java
import com.example.agent.util.EnvLoader;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;
import com.google.adk.web.AdkWebServer;
import java.util.Map;
```

**Common Maven Commands:**
```bash
mvn clean                    # Clean target directory
mvn compile                  # Compile sources
mvn package                  # Build JAR
mvn exec:java -Dexec.mainClass=...  # Run specific class
```

**Environment Variables:**
```bash
GOOGLE_API_KEY              # Required - Get from Google AI Studio
GOOGLE_GENAI_USE_VERTEXAI   # Optional - Set to FALSE for AI Studio API
SERVER_PORT                 # Optional - Override default port 8080
```

---

## Resources & Documentation

- **ADK Documentation**: https://google.github.io/adk-docs/
- **Getting Started Guide**: https://google.github.io/adk-docs/get-started/java/
- **Get API Key**: https://aistudio.google.com/apikey
- **Dotenv Java**: https://github.com/cdimascio/dotenv-java
- **Gemini API Docs**: https://ai.google.dev/docs

---

*Generated for `adk-java-maven-template` - A Google ADK template project for building Java-based AI agents with custom tools and functions.*

