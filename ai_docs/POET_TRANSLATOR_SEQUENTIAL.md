# Poet and Translator Sequential Agent - Implementation Guide

## Overview

This implementation demonstrates the **SequentialAgent** pattern in Google ADK, where agents execute in a fixed order like an assembly line. The workflow combines a poet agent and translator agent to create poems in English and then translate them to French while preserving rhyme.

## Architecture

### Sequential Workflow Pattern

```
User Request → Poet Agent → Translator Agent → Final Response
                  ↓              ↓
              (outputKey:      (outputKey:
               "poem")         "translated-poem")
```

### Key Concepts

1. **Fixed Order Execution**: Agents run in a predetermined sequence (poet → translator)
2. **Shared State**: The `outputKey()` mechanism saves results to shared state
3. **Placeholder Injection**: The `{poem}` placeholder injects the first agent's output into the second agent's instructions
4. **Deterministic Workflow**: Unlike sub-agents (user-driven), sequential agents always follow the same path

## Implementation Details

### File Structure

```
src/main/java/com/example/agent/
└── PoetAndTranslator.java          # Main sequential agent implementation

src/main/resources/scripts/
└── run-poet-and-translator.sh      # Launch script
```

### Agent 1: Poet Agent

```java
LlmAgent poet = LlmAgent.builder()
    .name("poet-agent")
    .description("Poet writing poems")
    .model("gemini-2.5-flash")
    .instruction("""
        You are a talented poet,
        who writes short and beautiful poems.
        """)
    .outputKey("poem")  // ← Saves result to shared state
    .build();
```

**Purpose**: Writes short, beautiful poems in English  
**Output Key**: `poem` (stored in shared state for next agent)

### Agent 2: Translator Agent

```java
LlmAgent translator = LlmAgent.builder()
    .name("translator-agent")
    .description("English to French translator")
    .model("gemini-2.5-flash")
    .instruction("""
        As an expert English-French translator,
        your role is to translate the following poem into French,
        ensuring the poem still rhymes even after translation:
        
        {poem}  // ← Placeholder injects first agent's output
        """)
    .outputKey("translated-poem")
    .build();
```

**Purpose**: Translates the English poem to French while maintaining rhyme  
**Input**: `{poem}` placeholder (injected from first agent's output)  
**Output Key**: `translated-poem`

### Sequential Agent Orchestration

```java
AdkWebServer.start(SequentialAgent.builder()
    .name("poet-and-translator")
    .subAgents(poet, translator)  // Order matters!
    .build());
```

**Execution Order**: Always executes `poet` first, then `translator`  
**No Branching**: Unlike sub-agents, the path is fixed and predictable

## Running the Agent

### Method 1: Using the Launch Script (Recommended)

```bash
./src/main/resources/scripts/run-poet-and-translator.sh
```

This script:
- Loads environment variables from `.env`
- Compiles the project
- Starts the agent on http://localhost:8080

### Method 2: Maven Directly

```bash
# Load environment and run
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass=com.example.agent.PoetAndTranslator
```

### Method 3: IDE Run Configuration

In IntelliJ IDEA:
1. Create new "Application" run configuration
2. Main class: `com.example.agent.PoetAndTranslator`
3. Load environment variables from `.env` file

## Testing the Agent

### Example Interactions

**User Input:**
```
Write me a poem about nature
```

**Expected Flow:**

1. **Poet Agent executes first:**
   - Creates an English poem about nature
   - Saves to shared state with key `poem`

2. **Translator Agent executes second:**
   - Receives the poem via `{poem}` placeholder
   - Translates to French while maintaining rhyme
   - Saves to shared state with key `translated-poem`

3. **Final Response:**
   - User sees both the original English poem and French translation

### Sample Test Cases

```
Test 1: "Write a poem about the ocean"
Test 2: "Create a short poem about love"
Test 3: "Compose a poem about technology"
Test 4: "Write a haiku about spring"
```

## Comparison with Other Patterns

| Pattern | Use Case | Control Flow | Example |
|---------|----------|--------------|---------|
| **Sequential** | Fixed multi-step process | Predetermined order | Poet → Translator |
| **Sub-Agents** | User-driven tasks | LLM decides routing | Support Agent delegates to specialized agents |
| **Parallel** | Independent tasks | All run simultaneously | Gather data from multiple sources |
| **Loop** | Iterative refinement | Repeat until condition met | Self-correction workflow |

## Key Benefits

✅ **Predictable**: Always executes in the same order  
✅ **Debuggable**: Easy to trace which step produced what output  
✅ **Reliable**: Guarantees order of operations  
✅ **Composable**: Can combine with other patterns (parallel steps within sequence)

## Common Issues & Solutions

### Issue: Placeholder Not Replaced

**Symptom**: `{poem}` appears literally in translator's output

**Solution**: Ensure:
- First agent has `.outputKey("poem")` configured
- Second agent's instruction uses exact placeholder name `{poem}`
- Placeholder name matches exactly (case-sensitive)

### Issue: Translation Doesn't Maintain Rhyme

**Symptom**: French translation loses rhyme structure

**Solution**: 
- Emphasize rhyme preservation in translator instructions
- Consider adding examples of rhyming French poetry
- Use a more capable model like `gemini-2.5-pro` for complex translations

### Issue: Poem Too Long

**Symptom**: Poet generates very long poems

**Solution**: Add length constraint to poet instructions:
```java
.instruction("""
    You are a talented poet,
    who writes short and beautiful poems.
    Keep poems to 4-8 lines maximum.
    """)
```

## Advanced Usage

### Extending the Sequential Chain

Add a third agent (e.g., poetry critic):

```java
LlmAgent critic = LlmAgent.builder()
    .name("critic-agent")
    .description("Poetry critic")
    .model("gemini-2.5-flash")
    .instruction("""
        Analyze the following French poem for its artistic merit:
        
        {translated-poem}
        
        Provide a brief critique focusing on rhyme, rhythm, and emotional impact.
        """)
    .outputKey("critique")
    .build();

// Add to sequence
.subAgents(poet, translator, critic)
```

### Combining with Parallel Agents

Create multiple translations simultaneously:

```java
ParallelAgent multiLingualTranslator = ParallelAgent.builder()
    .name("multi-lingual-translator")
    .subAgents(frenchTranslator, spanishTranslator, germanTranslator)
    .build();

SequentialAgent workflow = SequentialAgent.builder()
    .name("poet-and-multi-translator")
    .subAgents(poet, multiLingualTranslator)
    .build();
```

## Resources

- **ADK Documentation**: https://google.github.io/adk-docs/
- **Sequential Agents Guide**: https://google.github.io/adk-docs/agents/sequential/
- **Agentic Workflows**: See `ai_docs/MASTERING_AGENTIC_WORKFLOWS.md`

## Summary

The Poet and Translator implementation demonstrates how SequentialAgent provides:
- **Deterministic execution** through fixed ordering
- **State management** via outputKey/placeholder mechanism
- **Task decomposition** by breaking complex workflows into simple steps

This pattern is ideal when you need guaranteed order of operations and when later steps depend on earlier results.

