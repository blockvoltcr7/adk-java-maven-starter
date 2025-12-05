# CodeRefiner Agent - Quickstart Guide

## Overview

The **CodeRefiner** agent demonstrates the **LoopAgent pattern** for iterative refinement in Google ADK. This agent implements a "generate → review → refine" cycle that automatically improves code quality through self-correction, closely mimicking human development workflows.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│              Code Refiner Assistant                          │
│                (SequentialAgent)                             │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │        Code Refiner Loop (LoopAgent)                │   │
│  │         maxIterations: 3                            │   │
│  │                                                      │   │
│  │  ┌──────────────────────────────────────────────┐  │   │
│  │  │  Iteration 1, 2, 3...                        │  │   │
│  │  │                                              │  │   │
│  │  │  1. Code Generator                          │  │   │
│  │  │     - Generates/refines Python code         │  │   │
│  │  │     - Uses {feedback?} from previous loop   │  │   │
│  │  │     - Saves to state: generated_code        │  │   │
│  │  │                                              │  │   │
│  │  │  2. Code Reviewer                           │  │   │
│  │  │     - Reviews generated_code from state     │  │   │
│  │  │     - Checks correctness, style, bugs       │  │   │
│  │  │     - If perfect: calls exit_loop tool      │  │   │
│  │  │     - If needs work: saves feedback         │  │   │
│  │  │                                              │  │   │
│  │  │  Loop back to step 1 unless exit_loop       │  │   │
│  │  └──────────────────────────────────────────────┘  │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  Final Presenter                                    │   │
│  │  - Displays polished code                           │   │
│  │  - Reads {generated_code} from state                │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

## Key Concepts

### 1. LoopAgent Pattern

The **LoopAgent** repeatedly executes sub-agents in sequence until:
- A sub-agent calls the `exit_loop` tool (success condition)
- The `maxIterations` limit is reached (safety net)

```java
var codeRefinerLoop = LoopAgent.builder()
    .name("code-refiner-loop")
    .description("Iteratively generates and reviews code until it is correct.")
    .subAgents(
        codeGenerator,
        codeReviewer
    )
    .maxIterations(3) // Prevents infinite loops
    .build();
```

### 2. Optional State Injection: `{key?}`

The `{feedback?}` syntax is critical for loops:
- **First iteration**: `feedback` key doesn't exist → injects empty string
- **Subsequent iterations**: `feedback` exists → injects the reviewer's feedback
- Without the `?`, the agent would error on the first iteration

```java
.instruction("""
    Your role is to write a Python function based on the user's request.
    In the first turn, write the initial version of the code.
    In subsequent turns, you will receive feedback on your code.
    Your task is to refine the code based on this feedback.
    
    Previous feedback (if any):
    {feedback?}
    """)
```

### 3. ExitLoopTool

The built-in `ExitLoopTool` allows any sub-agent to terminate the loop early:

```java
var codeReviewer = LlmAgent.builder()
    .name("code-reviewer")
    .tools(ExitLoopTool.INSTANCE)  // Gives reviewer power to stop loop
    .instruction("""
        ...
        If the code is perfect and meets the user's request,
        you MUST call the `exit_loop` tool.
        
        Otherwise, provide constructive feedback...
        """)
    .build();
```

### 4. Shared State via outputKey

Agents communicate through shared state:
- `codeGenerator` saves to `outputKey("generated_code")`
- `codeReviewer` reads `{generated_code}` and saves to `outputKey("feedback")`
- `finalPresenter` reads `{generated_code}` for final display

## Getting Started

### Prerequisites

1. **Java 17+** installed
2. **Maven 3.x** installed
3. **Google API Key** from [Google AI Studio](https://aistudio.google.com/apikey)

### Setup

1. **Configure environment variables**:
   ```bash
   # Create .env file in project root
   echo "GOOGLE_API_KEY=your_api_key_here" > .env
   echo "GOOGLE_GENAI_USE_VERTEXAI=FALSE" >> .env
   ```

2. **Run the agent**:
   ```bash
   # Option 1: Using the shell script (recommended)
   ./src/main/resources/scripts/run-code-refiner.sh
   
   # Option 2: Using Maven directly
   set -a; source .env; set +a
   mvn compile exec:java -Dexec.mainClass=com.example.agent.CodeRefiner
   ```

3. **Access the Web UI**:
   - Open browser: http://localhost:8080
   - The ADK Dev UI will show the agent interface

## Test Scenarios

### Scenario 1: Simple Function Generation

**User Request**:
```
Write a Python function that calculates the factorial of a number
```

**Expected Behavior**:
1. **Iteration 1**: Generator creates initial factorial function
2. **Review**: Reviewer might find missing edge case handling (n=0, negative numbers)
3. **Iteration 2**: Generator adds edge case handling
4. **Review**: Reviewer might suggest adding docstring
5. **Iteration 3**: Generator adds comprehensive docstring
6. **Review**: Reviewer calls `exit_loop` ✓
7. **Final Presenter**: Displays polished function

### Scenario 2: Function with Bug

**User Request**:
```
Write a Python function to check if a string is a palindrome
```

**Expected Behavior**:
1. **Iteration 1**: Generator might create function with case-sensitivity bug
2. **Review**: "Function doesn't handle uppercase letters correctly"
3. **Iteration 2**: Generator adds `.lower()` conversion
4. **Review**: Reviewer might suggest handling spaces/punctuation
5. **Iteration 3**: Generator adds comprehensive character filtering
6. **Review**: Reviewer calls `exit_loop` ✓

### Scenario 3: Complex Algorithm

**User Request**:
```
Write a Python function to implement binary search on a sorted list
```

**Expected Behavior**:
1. **Iteration 1**: Initial implementation
2. **Review**: "Edge cases for empty list not handled"
3. **Iteration 2**: Add empty list check
4. **Review**: "Consider adding type hints and better variable names"
5. **Iteration 3**: Refine with type hints and clear naming
6. **Review** (or max iterations): Final code presented

### Scenario 4: Max Iterations Safety Net

**User Request**:
```
Write a Python function for a complex neural network training loop
```

**Expected Behavior**:
- The task is very complex
- Reviewer keeps finding issues
- Loop reaches `maxIterations(3)`
- Final presenter shows best attempt
- User can restart conversation for another refinement cycle

## How It Works

### Flow Diagram

```
User Request: "Write a Python function to..."
         ↓
    [LoopAgent starts]
         ↓
┌────────────────────────┐
│ Code Generator (1)     │
│ - No feedback yet      │
│ - Generates v1 code    │
│ - Saves to state       │
└────────────────────────┘
         ↓
┌────────────────────────┐
│ Code Reviewer (1)      │
│ - Reviews v1 code      │
│ - Finds issues         │
│ - Saves feedback       │
└────────────────────────┘
         ↓
    [Loop continues]
         ↓
┌────────────────────────┐
│ Code Generator (2)     │
│ - Reads feedback       │
│ - Refines to v2        │
│ - Saves to state       │
└────────────────────────┘
         ↓
┌────────────────────────┐
│ Code Reviewer (2)      │
│ - Reviews v2 code      │
│ - Still has issues OR  │
│ - Calls exit_loop ✓    │
└────────────────────────┘
         ↓
    [Loop exits]
         ↓
┌────────────────────────┐
│ Final Presenter        │
│ - Shows final code     │
│ - Clean format         │
└────────────────────────┘
         ↓
    Response to User
```

### State Evolution Example

**Initial State**: `{}`

**After Generator (Iteration 1)**:
```json
{
  "generated_code": "def factorial(n):\n    if n == 0:\n        return 1\n    return n * factorial(n-1)"
}
```

**After Reviewer (Iteration 1)**:
```json
{
  "generated_code": "def factorial(n):\n    if n == 0:\n        return 1\n    return n * factorial(n-1)",
  "feedback": "Function lacks error handling for negative numbers and missing docstring"
}
```

**After Generator (Iteration 2)**:
```json
{
  "generated_code": "def factorial(n):\n    \"\"\"Calculate factorial of n.\"\"\"\n    if n < 0:\n        raise ValueError('n must be non-negative')\n    if n == 0:\n        return 1\n    return n * factorial(n-1)",
  "feedback": "Function lacks error handling for negative numbers and missing docstring"
}
```

**After Reviewer (Iteration 2)**:
- Calls `exit_loop` tool
- Loop terminates
- Final presenter displays the code

## Configuration Options

### Adjusting Max Iterations

For more complex tasks, increase the safety limit:

```java
.maxIterations(5)  // Allow up to 5 refinement cycles
```

**Recommended values**:
- Simple functions: `maxIterations(3)` ✓ (default)
- Medium complexity: `maxIterations(5)`
- Complex algorithms: `maxIterations(7)`

### Customizing Review Criteria

Modify the reviewer's instruction to focus on specific aspects:

```java
.instruction("""
    Your role is to act as a senior code reviewer.
    Analyze the provided Python code for:
    1. Correctness - Does it solve the problem?
    2. Edge cases - Are all inputs handled?
    3. Performance - Is it efficient?
    4. Style - Follows PEP 8?
    5. Documentation - Clear docstrings?
    
    Code to review:
    {generated_code}
    
    If ALL criteria are met, call the `exit_loop` tool.
    Otherwise, provide specific feedback on what needs improvement.
    """)
```

### Adding More Agents to the Loop

You can extend the loop with additional specialists:

```java
var securityAuditor = LlmAgent.builder()
    .name("security-auditor")
    .instruction("""
        Review the code for security vulnerabilities:
        - SQL injection risks
        - Input validation issues
        - Unsafe file operations
        
        Code to audit:
        {generated_code}
        """)
    .outputKey("security_feedback")
    .build();

var codeRefinerLoop = LoopAgent.builder()
    .subAgents(
        codeGenerator,
        codeReviewer,
        securityAuditor  // Additional specialist
    )
    .maxIterations(5)  // Increase for more agents
    .build();
```

## Troubleshooting

### Issue: Loop Runs Max Iterations Every Time

**Symptom**: Reviewer never calls `exit_loop`, always hits iteration limit

**Solutions**:
1. Make exit condition more explicit in reviewer instruction
2. Reduce complexity of generated code
3. Increase `maxIterations` value
4. Add example of when to call `exit_loop` in instruction

### Issue: Generator Ignores Feedback

**Symptom**: Same code repeated each iteration

**Solutions**:
1. Verify `{feedback?}` is in generator's instruction
2. Make feedback more specific and actionable
3. Add explicit instruction: "You MUST address all feedback points"

### Issue: Early Exit Before Quality Code

**Symptom**: Reviewer calls `exit_loop` too quickly

**Solutions**:
1. Make review criteria more strict
2. Add checklist to reviewer instruction
3. Require multiple passes before exit allowed

### Issue: Port 8080 Already in Use

**Solution**:
```bash
./src/main/resources/scripts/kill-port-8080.sh
```

## Performance Considerations

### Latency Analysis

Each iteration involves 2 LLM calls (generator + reviewer):
- **Per iteration**: ~2-5 seconds (depending on code complexity)
- **3 iterations max**: ~6-15 seconds total
- **Parallel agents**: Not applicable (sequential by design)

### Cost Optimization

To reduce API costs:
1. Use `gemini-2.5-flash` (already configured) instead of Pro
2. Set aggressive `maxIterations` limits
3. Make reviewer instructions very specific to reduce unnecessary iterations

### Token Usage

Approximate tokens per iteration:
- Generator prompt: 200-500 tokens
- Generated code: 100-1000 tokens
- Reviewer prompt: 300-700 tokens
- Feedback: 50-300 tokens

**Total per iteration**: ~650-2500 tokens  
**3 iterations**: ~2000-7500 tokens

## Best Practices

### ✅ DO

- **Always set `maxIterations`** to prevent infinite loops
- **Use `{key?}` syntax** for optional state references in loops
- **Make review criteria explicit** so LLM knows when to exit
- **Test with simple examples first** before complex tasks
- **Provide specific user requests** for better code generation

### ❌ DON'T

- **Don't omit maxIterations** - loops can run indefinitely
- **Don't use `{key}` without `?`** in loop context - will error on first iteration
- **Don't make reviewer too lenient** - code won't improve
- **Don't make reviewer too strict** - will always hit max iterations
- **Don't expect perfection** - LLMs have limitations

## Extending the Pattern

### Use Cases for LoopAgent

This pattern is ideal for:
- **Code generation and refinement** ✓ (this example)
- **Creative writing with editing cycles**
- **Data analysis with iterative hypothesis testing**
- **Design iteration** (generate mockup → critique → refine)
- **Query optimization** (write query → analyze performance → improve)
- **Test case generation** (write tests → check coverage → add more)

### Combining with Other Patterns

**LoopAgent + SequentialAgent**:
```
User Input → [Loop: Generate/Review] → Formatter → Output
```

**LoopAgent + ParallelAgent**:
```
User Input → [Parallel: Loop1, Loop2, Loop3] → Synthesizer → Output
```

**Nested LoopAgent**:
```
Outer Loop: [Design → Inner Loop: [Implement → Test] → Review]
```

## Related Documentation

- [MASTERING_AGENTIC_WORKFLOWS.md](MASTERING_AGENTIC_WORKFLOWS.md) - Overview of all workflow patterns
- [POET_TRANSLATOR_QUICKSTART.md](POET_TRANSLATOR_QUICKSTART.md) - SequentialAgent pattern
- [COMPANY_DETECTIVE_QUICKSTART.md](COMPANY_DETECTIVE_QUICKSTART.md) - ParallelAgent pattern
- [SUB_AGENT_DELEGATION.md](SUB_AGENT_DELEGATION.md) - Sub-agent pattern

## Resources

- **ADK Documentation**: https://google.github.io/adk-docs/
- **LoopAgent API**: https://google.github.io/adk-docs/api/loop-agent/
- **ExitLoopTool Reference**: https://google.github.io/adk-docs/api/tools/exit-loop/

---

**Updated**: November 29, 2025  
**ADK Version**: 0.3.0  
**Pattern**: LoopAgent - Iterative Refinement

