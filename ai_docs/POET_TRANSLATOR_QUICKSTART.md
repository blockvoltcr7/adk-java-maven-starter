# Poet and Translator - Quick Start Guide

## What Is This?

A **SequentialAgent** workflow that demonstrates ordered, deterministic agent execution:
1. **Poet Agent** writes a short poem in English
2. **Translator Agent** translates it to French while preserving rhyme

This is like an assembly line where each step depends on the previous one.

## Quick Start

### 1. Run the Agent

```bash
./src/main/resources/scripts/run-poet-and-translator.sh
```

### 2. Open Browser

Navigate to: **http://localhost:8080**

### 3. Try It Out

Ask the agent:
- "Write me a poem about nature"
- "Create a short poem about the ocean"
- "Compose a poem about love"

## What Happens Behind the Scenes

```
Your Request
    ↓
Poet Agent (writes English poem)
    ↓
[Shared State: poem="..."]
    ↓
Translator Agent (translates to French)
    ↓
[Shared State: translated-poem="..."]
    ↓
Final Response (both poems)
```

## Key Features

- ✅ **Fixed Order**: Poet always runs before translator
- ✅ **Shared State**: First agent's output automatically passed to second
- ✅ **Deterministic**: Same request always follows same path
- ✅ **Maintainable**: Easy to debug and understand flow

## File Locations

- **Agent**: `src/main/java/com/example/agent/PoetAndTranslator.java`
- **Script**: `src/main/resources/scripts/run-poet-and-translator.sh`
- **Documentation**: `ai_docs/POET_TRANSLATOR_SEQUENTIAL.md`

## The Magic: outputKey & Placeholders

**Poet Agent saves its output:**
```java
.outputKey("poem")  // Save to shared state
```

**Translator Agent receives it:**
```java
.instruction("""
    Translate this poem:
    {poem}  // ← Automatically replaced with poet's output
    """)
```

## Compare with Other Patterns

| Pattern | Example | When to Use |
|---------|---------|-------------|
| **Sequential** | Poet → Translator | Fixed order, steps depend on each other |
| **Sub-Agents** | Support Agent delegates | User-driven, flexible routing |
| **Parallel** | Search multiple sources | Independent tasks, reduce latency |
| **Loop** | Self-correction | Iterative refinement |

## Troubleshooting

**Port 8080 in use?**
```bash
./src/main/resources/scripts/kill-port-8080.sh
```

**Need to stop the agent?**
- Press `Ctrl+C` in the terminal
- Or close the terminal window

**Want to see logs?**
- Terminal shows compilation and startup logs
- Web UI at http://localhost:8080 shows agent execution events

## Next Steps

1. ✅ **Extend the chain**: Add a poetry critic as a third agent
2. ✅ **Mix patterns**: Add parallel translation to multiple languages
3. ✅ **Add tools**: Give the poet access to a rhyme dictionary
4. ✅ **Loop refinement**: Add a loop agent to improve translation quality

## Full Documentation

For detailed implementation guide and advanced usage, see:
- `ai_docs/POET_TRANSLATOR_SEQUENTIAL.md`
- `ai_docs/MASTERING_AGENTIC_WORKFLOWS.md`

---

**Pro Tip**: The SequentialAgent pattern is perfect when you need guaranteed order of operations and when later steps depend on earlier results. It's the most predictable and debuggable workflow pattern!

