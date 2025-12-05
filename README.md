# Template project for building Java agents with ADK

This GitHub repository is a project template to get started creating your first 
agent with [ADK](https://google.github.io/adk-docs/) for Java, the open source
Agent Development Kit, and building with [Maven](https://maven.apache.org).

![](https://google.github.io/adk-docs/assets/agent-development-kit.png)

# Instructions

The following screenshot of the GitHub interface shows how you can use this template project to get started:

![](use-template.png)

> [!TIP]
> * Check out the GitHub [documentation](https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/working-with-forks/fork-a-repo)
> about forking and cloning template projects.
> * Read the [getting started guide](https://google.github.io/adk-docs/get-started/java/).
> * Be sure to read the [ADK documentation](https://google.github.io/adk-docs/get-started/quickstart/#set-up-the-model) 
> to better understand how to configure the model and API key.

# Setup

To use Gemini (or other supported models), you must set up the right environment variables for the model to be properly configured.

## Option 1: Using a .env file (Recommended)

Create a `.env` file in the root of your project with the following content:

```shell
GOOGLE_API_KEY=your_actual_api_key_here
GOOGLE_GENAI_USE_VERTEXAI=FALSE
```

> [!TIP]
> You can get an API key in [Google AI Studio](https://aistudio.google.com/apikey).

> [!IMPORTANT]
> - Never commit your `.env` file to version control! It's already in `.gitignore`.
> - Be sure to replace `your_actual_api_key_here` with your actual API key.
> - See [ENV_SETUP.md](ai_docs/ENV_SETUP.md) for detailed setup instructions and troubleshooting.

## Option 2: Using export commands

Alternatively, set up the following environment variables in your shell:

```shell
export GOOGLE_API_KEY="your_actual_api_key_here"
export GOOGLE_GENAI_USE_VERTEXAI=FALSE
```

# Running the agent

The `HelloWeatherAgent` class is a simple agent configured with one tool to request a canned weather forecast from any city.

There are two options to run your agent:
* from the command-line (default)
* using the ADK Dev UI

## Running the agent from the command-line

By default, the `main()` method of this agent is configured to run in your terminal.

Run the following script to launch the agent:

```shell
./src/main/resources/scripts/run-hello-weather-agent.sh
```

Or run it directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.HelloWeatherAgent"
```

Type `quit` to exit the agent conversation.

## Running the agent from the Dev UI

The Dev UI offers a useful chat interface to interact with your agent. To use it, you must first edit `src/main/java/com/example/agent/HelloWeatherAgent.java`:
1.  Comment out the command-line run loop.
2.  Uncomment the `AdkWebServer.start(ROOT_AGENT);` line.

Then, run the provided script to launch the server:

```shell
./src/main/resources/scripts/run-hello-weather-agent.sh
```

Or run it directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass=com.example.agent.HelloWeatherAgent
```

Open a browser at `http://localhost:8080/`.

In your browser, you can select the agent in the top left-hand corner and chat with it in the main chat space.
In the left panel, you can explore the various events, including function calls, LLM requests, and responses,
to understand what happens when a user converses with the agent.

# Running the ScienceTeacher agent

First, make sure your `.env` file exists with your API key. If not, copy `.env.example` to `.env` and add your key.

Start the Dev UI-backed science teacher by running:

```shell
./src/main/resources/scripts/run-science-teacher.sh
```

Or, if you prefer to run it directly with Maven (make sure your `.env` file exists first):

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.ScienceTeacher"
```

Then open `http://localhost:8080` and ask your science questions.

> [!NOTE]
> The script automatically loads environment variables from your `.env` file.
> If you haven't created a `.env` file yet, copy `.env.example` to `.env` and add your API key.

# Running the StockTicker agent

The StockTicker agent demonstrates how to create custom function tools that lookup stock prices from a mock database.

```shell
./src/main/resources/scripts/run-stock-ticker.sh
```

Or run directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.StockTicker"
```

# Running the Google Search agents

This template includes two agents that demonstrate Google Search integration:

## LatestNews Agent (Simple Pattern)

A straightforward news search agent that uses `GoogleSearchTool` directly for up-to-date information.

```shell
./src/main/resources/scripts/run-latest-news.sh
```

Or run directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.LatestNews"
```

**Example queries:**
- "What are the latest AI developments?"
- "Tell me about recent tech news"
- "What happened today in sports?"

## SearchAgentAsTool Agent (Advanced Pattern)

An advanced hierarchical agent system where a specialized search sub-agent is wrapped as a tool for a main research agent.

```shell
./src/main/resources/scripts/run-search-agent-as-tool.sh
```

Or run directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.SearchAgentAsTool"
```

**Example queries:**
- "What is the capital of France?" (uses internal knowledge)
- "What are today's stock market trends?" (delegates to search)
- "Explain quantum computing and recent breakthroughs" (combines both)

> [!TIP]
> See [GOOGLE_SEARCH_IMPLEMENTATION.md](ai_docs/GOOGLE_SEARCH_IMPLEMENTATION.md) for detailed documentation on both Google Search patterns.

# Running the SupportAgent (Sub-Agent Delegation Pattern)

The SupportAgent demonstrates **sub-agent delegation**, where a supervisor agent intelligently routes customer questions to specialized sub-agents:
- **Order Agent** - Handles order status inquiries
- **After-Sale Agent** - Handles product troubleshooting

```shell
./src/main/resources/scripts/run-support-agent.sh
```

Or run directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.SupportAgent"
```

**Example queries:**
- "Where is my order?" (routes to order-agent)
- "What's the status of my delivery?" (routes to order-agent)
- "My product won't turn on" (routes to after-sale-agent)
- "How do I use this product?" (routes to after-sale-agent)

> [!TIP]
> See [SUB_AGENT_DELEGATION.md](ai_docs/SUB_AGENT_DELEGATION.md) for detailed documentation on the sub-agent delegation pattern, or check out [SUPPORT_AGENT_QUICKSTART.md](ai_docs/SUPPORT_AGENT_QUICKSTART.md) for a quick start guide.

# Running the CompanyDetective (Parallel + Sequential Workflows)

The CompanyDetective demonstrates **combining ParallelAgent and SequentialAgent** for efficient multi-step workflows. Three research agents run in parallel to gather company information, then a synthesis agent compiles the results into a comprehensive report:
- **Company Profiler** - Gathers mission, CEO, headquarters (runs in parallel)
- **News Finder** - Finds latest 3-4 news headlines (runs in parallel)
- **Financial Analyst** - Analyzes stock trends and earnings (runs in parallel)
- **Report Compiler** - Synthesizes all information into final report (runs sequentially after parallel phase)

```shell
./src/main/resources/scripts/run-company-detective.sh
```

Or run directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.CompanyDetective"
```

**Example queries:**
- "Research information about Tesla"
- "Tell me about Apple Inc."
- "Investigate Microsoft Corporation"
- "Give me details on Amazon"

**Performance:** ~5-7 seconds (parallel) vs. ~15-20 seconds (sequential) — **3x faster!**

> [!TIP]
> See [COMPANY_DETECTIVE_IMPLEMENTATION.md](ai_docs/COMPANY_DETECTIVE_IMPLEMENTATION.md) for detailed documentation on combining parallel and sequential workflows, or check out [COMPANY_DETECTIVE_QUICKSTART.md](ai_docs/COMPANY_DETECTIVE_QUICKSTART.md) for a quick start guide.

# Running the PoetAndTranslator (Sequential Workflow)

The PoetAndTranslator demonstrates the **SequentialAgent pattern** for multi-step pipelines. A poet agent creates a poem in English, then a translator agent converts it to French while preserving rhyme:
- **Poet Agent** - Writes short poems in English
- **Translator Agent** - Translates to French while maintaining rhyme

```shell
./src/main/resources/scripts/run-poet-and-translator.sh
```

Or run directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.PoetAndTranslator"
```

**Example queries:**
- "Write a poem about the ocean"
- "Create a poem about spring flowers"
- "Write a short poem about coding"

> [!TIP]
> See [POET_TRANSLATOR_QUICKSTART.md](ai_docs/POET_TRANSLATOR_QUICKSTART.md) for detailed documentation on the sequential workflow pattern.

# Running the CodeRefiner (Loop Workflow - Iterative Refinement)

The CodeRefiner demonstrates the **LoopAgent pattern** for iterative code refinement through a "generate → review → refine" cycle. The agent automatically improves code quality until it meets high standards:
- **Code Generator** - Writes and refines Python code based on user requests and feedback
- **Code Reviewer** - Reviews code for correctness, style, and bugs, then either:
  - Calls `exit_loop` tool if code is perfect ✓
  - Provides feedback for next iteration ⏭️
- **Loop continues** until code approved or `maxIterations(3)` reached
- **Final Presenter** - Displays the polished, reviewed code

```shell
./src/main/resources/scripts/run-code-refiner.sh
```

Or run directly with Maven:

```shell
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.CodeRefiner"
```

**Example queries:**
- "Write a Python function to calculate factorial"
- "Create a function to check if a string is a palindrome"
- "Implement binary search on a sorted list"
- "Write a function to validate email addresses"

**Key Features:**
- **Iterative improvement**: Code gets better with each review cycle
- **Self-correction**: Automatically identifies and fixes bugs
- **Safety net**: `maxIterations(3)` prevents infinite loops
- **Quality assurance**: Final code includes error handling, type hints, and docstrings

> [!TIP]
> See [CODE_REFINER_QUICKSTART.md](ai_docs/CODE_REFINER_QUICKSTART.md) for detailed documentation on the LoopAgent pattern, test scenarios in [CODE_REFINER_TEST_SCENARIOS.md](ai_docs/CODE_REFINER_TEST_SCENARIOS.md), or visual diagrams in [CODE_REFINER_VISUAL_GUIDE.md](ai_docs/CODE_REFINER_VISUAL_GUIDE.md).

Here's a screenshot of the Dev UI in action for your `HelloWeatherAgent` agent:

![](adk-dev-ui.png)


<details>
<summary>Expand to see the output</summary>

```
[INFO] Scanning for projects...
[INFO] 
[INFO] --------------------< com.example.agent:adk-agents >--------------------
[INFO] Building adk-agents 1.0-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ adk-agents ---
[INFO] skip non existing resourceDirectory /Users/glaforge/Projects/adk-java-maven-template/src/main/resources
[INFO] 
[INFO] --- compiler:3.13.0:compile (default-compile) @ adk-agents ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- exec:3.6.1:java (default-cli) @ adk-agents ---

You > What's the weather in Paris?

Agent > The weather in Paris is sunny with a clear blue sky, and the temperature will be up to 24°C.

You > quit
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  51.659 s
[INFO] Finished at: 2025-10-12T13:07:47+02:00
[INFO] ------------------------------------------------------------------------
```

</details>

---

> [!NOTE]  
> This template project is not an official Google project
