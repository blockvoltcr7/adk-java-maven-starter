# CompanyDetective Quickstart

## What is CompanyDetective?

A multi-agent system that researches companies by running three information-gathering agents **in parallel**, then synthesizes results into a comprehensive market research report.

## Quick Start

### Prerequisites

1. **Environment Setup**: Create `.env` file with your Google API key:
   ```bash
   cp .env.example .env
   # Edit .env and add your GOOGLE_API_KEY
   ```

2. **Get API Key**: https://aistudio.google.com/apikey

### Run the Agent

```bash
./src/main/resources/scripts/run-company-detective.sh
```

### Access the UI

Open http://localhost:8080 in your browser.

## Try These Queries

```
Research information about Tesla
Tell me about Apple Inc.
Investigate Microsoft Corporation
Give me details on Amazon
What can you tell me about Google?
```

## What Happens Behind the Scenes

When you ask about a company, the agent:

1. **Parallel Phase** (runs simultaneously):
   - 🔍 **Company Profiler** → Searches for mission, CEO, headquarters
   - 📰 **News Finder** → Finds latest 3-4 news headlines
   - 💰 **Financial Analyst** → Gathers stock trends and earnings data

2. **Sequential Phase** (after parallel completes):
   - 📝 **Report Compiler** → Synthesizes all information into final report

**Result**: Comprehensive market research report in ~5-7 seconds (vs. ~15-20 seconds if sequential)

## Architecture Diagram

```
User Query: "Research Tesla"
        ↓
SequentialAgent (company-detective)
        ↓
   [Step 1: Parallel]
   MarketResearcher
        ├── CompanyProfiler ⟶ {profile}
        ├── NewsFinder ⟶ {news}
        └── FinancialAnalyst ⟶ {financials}
        ↓
   [Step 2: Sequential]
   ReportCompiler
        ↓ (uses {profile}, {news}, {financials})
        ↓
   Final Report
```

## Expected Output Format

Your report will have three sections:

### 1. Company Profile
- Mission statement
- Headquarters location
- Current CEO
- Brief company description

### 2. Latest News
- 3-4 recent headlines
- Brief summaries
- Publication dates

### 3. Financial Snapshot
- Stock performance
- Recent earnings
- Market trends

## Key Features

- ⚡ **3x Faster**: Parallel execution vs. sequential
- 🔍 **Real-time Data**: Uses Google Search Tool for up-to-date information
- 🎯 **Comprehensive**: Three specialized agents, each expert in their domain
- 📊 **Well-Formatted**: Automatic synthesis into readable report

## Stopping the Agent

Press `Ctrl+C` in the terminal, or run:

```bash
./src/main/resources/scripts/kill-port-8080.sh
```

## Troubleshooting

### "API key not valid" Error
- Make sure `.env` file exists and contains valid `GOOGLE_API_KEY`
- Run using the shell script, not direct `mvn` command

### Port 8080 Already in Use
```bash
./src/main/resources/scripts/kill-port-8080.sh
```

### Partial or Incomplete Results
- Check Google Search API quota
- Verify internet connectivity
- Try a different company name

## How It Works (Technical)

### ParallelAgent
```java
var marketResearcher = ParallelAgent.builder()
    .name("market-researcher")
    .subAgents(
        companyProfiler,   // Runs concurrently
        newsFinder,        // Runs concurrently
        financialAnalyst   // Runs concurrently
    )
    .build();
```

### SequentialAgent
```java
AdkWebServer.start(SequentialAgent.builder()
    .name("company-detective")
    .subAgents(
        marketResearcher,  // Step 1: Parallel execution
        reportCompiler     // Step 2: Synthesis
    ).build());
```

### State Sharing via outputKey
```java
// Agent 1: Saves result
.outputKey("profile")

// Agent 2: Uses result
.instruction("""
    ## Company Profile
    {profile}    ← Automatically replaced with Agent 1's output
    """)
```

## Customization Ideas

### Add More Parallel Agents
- **Competitor Analysis**: Research main competitors
- **Customer Sentiment**: Analyze reviews and social media
- **Industry Position**: Compare to industry benchmarks
- **Leadership Team**: Research executive backgrounds

### Change Models
```java
.model("gemini-2.5-flash")  // Fast (default)
.model("gemini-2.5-pro")    // More accurate
```

### Adjust Instructions
Edit the `instruction()` blocks in `CompanyDetective.java` to:
- Focus on specific industries
- Request different report formats
- Emphasize certain types of information
- Add custom analysis criteria

## Next Steps

1. ✅ Run the agent with a test company
2. 📖 Read full documentation: `ai_docs/COMPANY_DETECTIVE_IMPLEMENTATION.md`
3. 🔧 Customize instructions for your use case
4. 🚀 Deploy as a web service or integrate into your application

## Related Examples

- **PoetAndTranslator**: Sequential workflow example
- **SearchAgentAsTool**: Sub-agent delegation pattern
- **SupportAgent**: Complex customer support workflow

## Resources

- **Full Implementation Guide**: `ai_docs/COMPANY_DETECTIVE_IMPLEMENTATION.md`
- **Agentic Workflows**: `ai_docs/MASTERING_AGENTIC_WORKFLOWS.md`
- **ADK Documentation**: https://google.github.io/adk-docs/
- **API Key**: https://aistudio.google.com/apikey

