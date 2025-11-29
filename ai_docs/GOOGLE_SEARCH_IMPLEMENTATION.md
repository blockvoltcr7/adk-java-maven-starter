# Google Search Integration Implementation

## Overview

This document describes the implementation of Google Search capabilities in the ADK Java Maven template project. Two agents have been created to demonstrate different patterns of integrating Google Search functionality.

**Implementation Date:** November 28, 2025  
**ADK Version:** 0.3.0  
**Java Version:** 17

---

## Agents Implemented

### 1. LatestNews Agent

**File:** `src/main/java/com/example/agent/LatestNews.java`

A simple news search agent that uses `GoogleSearchTool` directly to answer questions about recent events and up-to-date information.

**Key Features:**
- Direct integration with `GoogleSearchTool`
- Current date context provided in system prompt
- Designed for searching recent news and events
- Uses Web UI mode for development

**Architecture:**
```java
LlmAgent.builder()
    .name("news-search-agent")
    .instruction("Use google_search tool for recent events. Today is " + LocalDate.now())
    .model("gemini-2.5-flash")
    .tools(new GoogleSearchTool())
    .build()
```

**Usage:**
```bash
# Run the agent
./src/main/resources/scripts/run-latest-news.sh

# Or with Maven directly
mvn compile exec:java -Dexec.mainClass=com.example.agent.LatestNews
```

**Example Queries:**
- "What are the latest developments in AI?"
- "What happened in sports today?"
- "Tell me about recent tech announcements"

---

### 2. SearchAgentAsTool Agent

**File:** `src/main/java/com/example/agent/SearchAgentAsTool.java`

An advanced hierarchical agent system demonstrating the Agent-as-Tool pattern. A specialized search sub-agent is wrapped and exposed as a tool to a main research agent.

**Key Features:**
- **Modular architecture** - Search logic encapsulated in dedicated agent
- **Hierarchical delegation** - Main agent delegates search tasks to sub-agent
- **Reusability** - Search agent can be reused across multiple parent agents
- **Intelligent routing** - Main agent decides when external search is needed

**Architecture:**
```java
// 1. Create specialized search agent
LlmAgent searchAgent = LlmAgent.builder()
    .name("news-search-agent-tool")
    .tools(new GoogleSearchTool())
    .build();

// 2. Wrap as tool
AgentTool searchTool = AgentTool.create(searchAgent);

// 3. Main agent uses search agent as tool
LlmAgent mainAgent = LlmAgent.builder()
    .name("main-researcher")
    .tools(searchTool)
    .build();
```

**Usage:**
```bash
# Run the agent
./src/main/resources/scripts/run-search-agent-as-tool.sh

# Or with Maven directly
mvn compile exec:java -Dexec.mainClass=com.example.agent.SearchAgentAsTool
```

**Example Queries:**
- "What is the capital of France?" (uses internal knowledge)
- "What are today's stock market trends?" (delegates to search agent)
- "Explain quantum computing and its recent breakthroughs" (combines both)

---

## Implementation Details

### Environment Setup

Both agents use the standard environment loading pattern:

```java
public static void main(String[] args) {
    // Load environment variables from .env file
    EnvLoader.loadEnv();
    
    // Start agent...
}
```

**Required Environment Variables:**
- `GOOGLE_API_KEY` - Your Google AI API key (get from https://aistudio.google.com/apikey)
- `GOOGLE_GENAI_USE_VERTEXAI` - Set to `FALSE` for AI Studio API

### Shell Scripts

Two launcher scripts created following the project's standard pattern:

**`run-latest-news.sh`**
- Loads `.env` environment variables
- Navigates to project root
- Runs `mvn compile exec:java` with `LatestNews` main class
- Opens Dev UI on `http://localhost:8080`

**`run-search-agent-as-tool.sh`**
- Same structure as above
- Runs `SearchAgentAsTool` main class

Both scripts are executable (`chmod +x`) and follow the project's error handling conventions.

### Prompt Engineering

**LatestNews Prompt Strategy:**
- Explicit instruction to use `google_search` tool
- Current date provided for temporal context
- Focus on recent events and information

**SearchAgentAsTool Prompt Strategy:**
- **Search Agent:** Concise, factual responses without commentary
- **Main Agent:** Intelligent decision-making about when to search vs. use internal knowledge
- Clear instruction to synthesize search results into final answer

### Date Context

Both agents include `LocalDate.now()` in their system prompts:
```java
"Today is %s".formatted(LocalDate.now())
```

This helps the LLM understand:
- Temporal context for "recent" queries
- When information might be outdated
- When to prefer search over internal knowledge

---

## Technical Patterns

### Pattern 1: Direct Tool Usage (LatestNews)

**When to Use:**
- Simple, single-purpose agents
- Direct search functionality needed
- No custom pre/post-processing required

**Advantages:**
- Simple implementation
- Minimal code
- Direct control over tool

**Code Pattern:**
```java
.tools(new GoogleSearchTool())
```

### Pattern 2: Agent-as-Tool (SearchAgentAsTool)

**When to Use:**
- Complex workflows with multiple steps
- Need to combine search with other logic
- Want reusable search components
- Building hierarchical agent systems

**Advantages:**
- Modular and reusable
- Separates concerns
- Can have different prompts/models for sub-agents
- Sub-agent can have its own tools

**Code Pattern:**
```java
LlmAgent subAgent = LlmAgent.builder()
    .tools(new GoogleSearchTool())
    .build();
    
AgentTool wrappedTool = AgentTool.create(subAgent);

LlmAgent mainAgent = LlmAgent.builder()
    .tools(wrappedTool)
    .build();
```

---

## Testing

### Compilation Test
✅ **PASSED** - Both agents compile successfully with `mvn clean compile`

```bash
[INFO] Compiling 6 source files with javac [debug target 17] to target/classes
[INFO] BUILD SUCCESS
```

### Recommended Manual Tests

**For LatestNews:**
1. Ask about recent news: "What happened today in technology?"
2. Ask about past events: "Tell me about events last week"
3. Ask general questions: "What is the weather in Paris?"

**For SearchAgentAsTool:**
1. Test internal knowledge: "What is 2 + 2?"
2. Test search delegation: "What are the latest iPhone features?"
3. Test synthesis: "Compare Python and Java, including recent updates"

### Port Management

If port 8080 is in use:
```bash
./src/main/resources/scripts/kill-port-8080.sh
```

---

## Comparison: LatestNews vs SearchAgentAsTool

| Aspect | LatestNews | SearchAgentAsTool |
|--------|------------|-------------------|
| **Complexity** | Simple | Advanced |
| **Lines of Code** | ~40 | ~65 |
| **Architecture** | Single agent | Hierarchical (2 agents) |
| **Use Case** | Always search | Intelligent routing |
| **Modularity** | Monolithic | Modular sub-agents |
| **Reusability** | Low | High (search agent reusable) |
| **Best For** | News search apps | Complex research workflows |

---

## Integration with Existing Agents

### Adding Search to Existing Agents

To add Google Search to an existing agent (e.g., `StockTicker`):

```java
// Option 1: Add GoogleSearchTool directly
.tools(
    FunctionTool.create(StockTicker.class, "lookupStockTicker"),
    new GoogleSearchTool()
)

// Option 2: Use SearchAgentAsTool pattern
LlmAgent searchAgent = ... // from SearchAgentAsTool
AgentTool searchTool = AgentTool.create(searchAgent);

.tools(
    FunctionTool.create(StockTicker.class, "lookupStockTicker"),
    searchTool
)
```

### Creating Multi-Tool Research Agents

Combine custom tools, search agents, and other ADK tools:

```java
LlmAgent researchAgent = LlmAgent.builder()
    .tools(
        FunctionTool.create(MyClass.class, "customTool"),
        new GoogleSearchTool(),
        AgentTool.create(specializedAgent)
    )
    .build();
```

---

## Troubleshooting

### Common Issues

**Issue: "API key not valid"**
- **Cause:** Environment variables not loaded before JVM starts
- **Solution:** Use shell scripts (`run-latest-news.sh`) or manually export: `set -a; source .env; set +a`

**Issue: Search tool not being called**
- **Cause:** Prompt doesn't explicitly mention the tool or search capability
- **Solution:** Update instruction to mention `google_search` tool explicitly

**Issue: Agent gives outdated information**
- **Cause:** LLM using internal knowledge instead of search
- **Solution:** Add stronger prompt instruction (e.g., "you MUST use") and current date context

**Issue: Port 8080 already in use**
- **Cause:** Another agent still running
- **Solution:** Run `./src/main/resources/scripts/kill-port-8080.sh`

---

## Best Practices

### Prompt Design for Search Agents

✅ **DO:**
- Explicitly mention the tool name in instructions
- Provide current date context
- Use strong language ("MUST use") for required tool calls
- Specify output format expectations

❌ **DON'T:**
- Assume LLM will know when to search
- Forget to mention tool availability
- Use vague instructions like "search if needed"

### Agent Architecture

✅ **DO:**
- Use direct `GoogleSearchTool` for simple search needs
- Use `AgentTool` pattern for complex, reusable search logic
- Separate concerns (search agent vs. synthesis agent)
- Follow project's environment loading pattern

❌ **DON'T:**
- Over-engineer simple agents with hierarchies
- Skip `EnvLoader.loadEnv()` in main method
- Forget Apache 2.0 license header

---

## Future Enhancements

### Potential Improvements

1. **Search Result Filtering**
   - Add custom tool to filter search results by date, domain, or relevance
   - Implement ranking logic for multi-source results

2. **Caching Layer**
   - Cache recent search results to reduce API calls
   - Implement time-based cache invalidation

3. **Multi-Modal Search**
   - Extend to image search with Gemini's vision capabilities
   - Add document search for specific file types

4. **Search Analytics**
   - Log search queries for analysis
   - Track search success rates and response times

5. **Advanced Agent Hierarchies**
   - Create specialized agents for different domains (news, academic, shopping)
   - Route queries to appropriate specialist agent

---

## Resources

- **ADK Documentation:** https://google.github.io/adk-docs/
- **Google AI Studio:** https://aistudio.google.com/
- **Get API Key:** https://aistudio.google.com/apikey
- **Gemini Models:** https://ai.google.dev/models/gemini

---

## File Checklist

Implementation includes:

- [x] `src/main/java/com/example/agent/LatestNews.java`
- [x] `src/main/java/com/example/agent/SearchAgentAsTool.java`
- [x] `src/main/resources/scripts/run-latest-news.sh`
- [x] `src/main/resources/scripts/run-search-agent-as-tool.sh`
- [x] Apache 2.0 license headers on Java files
- [x] Executable permissions on shell scripts
- [x] Environment loading with `EnvLoader.loadEnv()`
- [x] Consistent coding style with existing agents
- [x] Documentation (this file)

---

*Implementation completed: November 28, 2025*  
*Template: adk-java-maven-template*  
*ADK Version: 0.3.0*

