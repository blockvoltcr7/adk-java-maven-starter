# CompanyDetective Implementation Guide

## Overview

The **CompanyDetective** agent demonstrates the powerful combination of **ParallelAgent** and **SequentialAgent** orchestration patterns in Google's ADK framework. This implementation showcases how to efficiently gather multiple types of information concurrently and then synthesize them into a comprehensive report.

## Architecture Pattern

```
CompanyDetective (SequentialAgent)
├── Step 1: MarketResearcher (ParallelAgent)
│   ├── CompanyProfiler (LlmAgent) → outputKey: "profile"
│   ├── NewsFinder (LlmAgent) → outputKey: "news"
│   └── FinancialAnalyst (LlmAgent) → outputKey: "financials"
└── Step 2: ReportCompiler (LlmAgent)
    └── Synthesizes {profile}, {news}, {financials} → Final Report
```

## Key Components

### 1. Parallel Research Agents

Three specialized agents run **concurrently** to gather different types of information:

#### Company Profiler
- **Purpose**: General company overview
- **Data Collected**: Mission statement, headquarters location, current CEO
- **Output Key**: `profile`
- **Tool**: GoogleSearchTool

#### News Finder
- **Purpose**: Recent news headlines
- **Data Collected**: Top 3-4 recent news articles
- **Output Key**: `news`
- **Tool**: GoogleSearchTool

#### Financial Analyst
- **Purpose**: Financial performance snapshot
- **Data Collected**: Stock trends, earnings reports
- **Output Key**: `financials`
- **Tool**: GoogleSearchTool

### 2. Market Researcher (ParallelAgent)

The `marketResearcher` is a `ParallelAgent` that orchestrates the three research agents:

```java
var marketResearcher = ParallelAgent.builder()
    .name("market-researcher")
    .description("Performs comprehensive market research on a company.")
    .subAgents(
        companyProfiler,
        newsFinder,
        financialAnalyst
    )
    .build();
```

**Benefits of Parallel Execution:**
- Reduces total latency by ~3x compared to sequential execution
- All three Google Search operations happen simultaneously
- Each agent operates independently with no dependencies

### 3. Report Compiler (Synthesis Agent)

The `reportCompiler` receives the outputs from all three parallel agents and synthesizes them:

```java
var reportCompiler = LlmAgent.builder()
    .name("report-compiler")
    .description("Compiles a final market research report.")
    .instruction("""
        Your role is to synthesize the provided information into a coherent market research report.
        Combine the company profile, latest news, and financial analysis into a single, well-formatted report.

        ## Company Profile
        {profile}

        ## Latest News
        {news}

        ## Financial Snapshot
        {financials}
        """)
    .model("gemini-2.5-flash")
    .build();
```

**Key Features:**
- Uses placeholder variables `{profile}`, `{news}`, `{financials}`
- Automatically receives values from previous agents' `outputKey` settings
- Synthesizes all information into a coherent narrative

### 4. Sequential Workflow Orchestration

The root agent combines parallel and sequential patterns:

```java
AdkWebServer.start(SequentialAgent.builder()
    .name("company-detective")
    .description("Collects various information about a company.")
    .subAgents(
        marketResearcher,  // Step 1: Run in parallel
        reportCompiler     // Step 2: Synthesize results
    ).build());
```

## Workflow Execution Flow

1. **User Input**: "Research information about Tesla"

2. **Parallel Phase** (marketResearcher):
   - All three agents start simultaneously
   - Each agent performs Google searches independently
   - Results saved to shared state with their respective `outputKey` values

3. **Sequential Phase** (reportCompiler):
   - Waits for all parallel agents to complete
   - Receives `profile`, `news`, and `financials` from shared state
   - Synthesizes information into final report
   - Returns comprehensive market research report to user

## Running the Agent

### Method 1: Using Shell Script (Recommended)

```bash
./src/main/resources/scripts/run-company-detective.sh
```

### Method 2: Maven Direct Execution

```bash
# Load environment variables first
set -a; source .env; set +a

# Run the agent
mvn compile exec:java -Dexec.mainClass=com.example.agent.CompanyDetective
```

### Method 3: IDE Run Configuration

- **Main Class**: `com.example.agent.CompanyDetective`
- **Environment**: Load from `.env` file or set `GOOGLE_API_KEY` manually

## Testing the Agent

Once running, open http://localhost:8080 and try these queries:

### Basic Queries
- "Research information about Tesla"
- "Tell me about Apple Inc."
- "Investigate Microsoft Corporation"
- "Give me details on Amazon"

### Expected Output Structure
The agent will provide a comprehensive report with three sections:

1. **Company Profile**
   - Mission/vision statement
   - Headquarters location
   - Current CEO name
   - Brief company description

2. **Latest News**
   - 3-4 recent news headlines
   - Brief summary of each
   - Dates/sources

3. **Financial Snapshot**
   - Current stock performance
   - Recent earnings highlights
   - Market trends

## Performance Characteristics

### Latency Comparison

| Execution Mode | Approximate Time | Efficiency |
|---------------|------------------|------------|
| **Sequential** (hypothetical) | ~15-20 seconds | 1x baseline |
| **Parallel** (CompanyDetective) | ~5-7 seconds | **3x faster** |

**Why Parallel is Faster:**
- Three Google Search operations happen simultaneously
- Network I/O operations overlap
- No waiting for previous agent to complete

### Resource Usage
- **API Calls**: 3 concurrent Google Search requests per query
- **LLM Calls**: 4 total (3 parallel + 1 synthesis)
- **Memory**: Shared state holds 3 intermediate results

## Error Handling

### Partial Failures
If one parallel agent fails:
- ParallelAgent continues executing other agents
- Failed agent's `outputKey` may be empty or contain error message
- ReportCompiler receives partial results and adapts output

### Complete Failures
- GoogleSearchTool API limits exceeded: All agents may fail
- Network timeout: Parallel agents retry independently
- Invalid API key: Fails at startup with clear error message

## Advanced Customization

### Adding More Parallel Agents

```java
var competitorAnalyst = LlmAgent.builder()
    .name("competitor-analyst")
    .description("Identifies main competitors.")
    .instruction("Find the top 3 competitors for the given company...")
    .model("gemini-2.5-flash")
    .tools(new GoogleSearchTool())
    .outputKey("competitors")
    .build();

var marketResearcher = ParallelAgent.builder()
    .name("market-researcher")
    .subAgents(
        companyProfiler,
        newsFinder,
        financialAnalyst,
        competitorAnalyst  // Added 4th parallel agent
    )
    .build();
```

Don't forget to update the `reportCompiler` instructions to include `{competitors}`.

### Nesting Parallel and Sequential Workflows

```java
// Create a nested sequential workflow within each parallel branch
var detailedProfiler = SequentialAgent.builder()
    .name("detailed-profiler")
    .subAgents(basicProfiler, executiveTeamResearcher)
    .build();

var marketResearcher = ParallelAgent.builder()
    .subAgents(
        detailedProfiler,  // Sequential agent as parallel sub-agent
        newsFinder,
        financialAnalyst
    )
    .build();
```

### Changing Models for Different Agents

```java
// Use faster model for simple tasks
var newsFinder = LlmAgent.builder()
    .model("gemini-2.5-flash")  // Fast for news gathering
    // ...

// Use more powerful model for complex analysis
var reportCompiler = LlmAgent.builder()
    .model("gemini-2.5-pro")  // Better synthesis quality
    // ...
```

## Comparison with Other Patterns

### vs. SequentialAgent Only (PoetAndTranslator)
- **Sequential**: Guaranteed order, but slower (each step waits for previous)
- **CompanyDetective**: Faster parallel execution, sequential only for synthesis

### vs. Sub-Agents (SearchAgentAsTool)
- **Sub-Agents**: User-driven delegation, flexible but unpredictable flow
- **CompanyDetective**: Deterministic parallel execution, fixed workflow

### vs. Single LlmAgent with Multiple Tools
- **Single Agent**: LLM must coordinate all tasks, prone to errors
- **CompanyDetective**: Specialized agents, clear responsibilities, parallel efficiency

## Best Practices

### When to Use This Pattern
✅ Multiple independent data gathering tasks  
✅ I/O-bound operations (API calls, web searches)  
✅ Need for final synthesis/aggregation step  
✅ Time-sensitive applications requiring low latency  

### When NOT to Use This Pattern
❌ Sequential dependencies (step B needs step A's output)  
❌ CPU-bound tasks (parallel won't help)  
❌ API rate limits prevent concurrent requests  
❌ Simple single-step queries  

### Design Guidelines
1. **Keep parallel agents independent** - No dependencies between them
2. **Use descriptive outputKey names** - Makes debugging easier
3. **Guard against partial failures** - Report compiler should handle missing data
4. **Set appropriate timeouts** - Don't let slow agents block forever
5. **Monitor API usage** - Parallel execution increases API call rate

## Troubleshooting

### Issue: "API key not valid" Error
**Cause**: Environment variables not loaded before JVM starts  
**Solution**: Use the shell script instead of direct `mvn` command

### Issue: Port 8080 Already in Use
**Cause**: Previous agent still running  
**Solution**: Run `./src/main/resources/scripts/kill-port-8080.sh`

### Issue: Partial Results in Final Report
**Cause**: One or more parallel agents failed or timed out  
**Solution**: Check Google Search API quota, network connectivity

### Issue: Slow Performance Despite Parallel Execution
**Cause**: Sequential bottleneck in synthesis step  
**Solution**: Optimize reportCompiler instructions, use faster model

## Related Documentation

- **Agentic Workflows Overview**: `ai_docs/MASTERING_AGENTIC_WORKFLOWS.md`
- **Sequential Pattern**: `ai_docs/POET_TRANSLATOR_SEQUENTIAL.md`
- **Sub-Agent Delegation**: `ai_docs/SUB_AGENT_DELEGATION.md`
- **Google Search Tool**: `ai_docs/GOOGLE_SEARCH_IMPLEMENTATION.md`
- **ADK Official Docs**: https://google.github.io/adk-docs/

## Summary

The CompanyDetective implementation demonstrates:

1. **Parallel Execution**: Three agents run simultaneously for 3x speed improvement
2. **Sequential Synthesis**: Final report compiler ensures coherent output
3. **State Management**: `outputKey` mechanism passes data between workflow stages
4. **Tool Integration**: GoogleSearchTool provides real-time information
5. **Workflow Composition**: Combining orchestration patterns for optimal efficiency

This pattern is ideal for information aggregation tasks where multiple independent data sources need to be queried and synthesized into a comprehensive response.

