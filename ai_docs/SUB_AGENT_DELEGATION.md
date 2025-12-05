# Sub-Agent Delegation Pattern - SupportAgent Implementation

## Overview

The **SupportAgent** demonstrates the sub-agent delegation pattern in Google ADK, where a supervisor agent intelligently routes customer inquiries to specialized sub-agents based on their expertise. This mirrors effective human management practices where a manager delegates tasks to team members with the most relevant skills.

## Architecture

### Agent Hierarchy

```
support-agent (Supervisor)
├── order-agent (Order Status Specialist)
└── after-sale-agent (Product Support Specialist)
```

### Components

1. **Supervisor Agent (`support-agent`)**
   - Routes customer inquiries to appropriate sub-agents
   - Manages the overall conversation flow
   - Coordinates responses from specialized agents

2. **Order Agent (`order-agent`)**
   - Specializes in order status inquiries
   - Handles questions about delivery, shipping, and order tracking
   - Provides consistent order status updates

3. **After-Sale Agent (`after-sale-agent`)**
   - Specializes in product troubleshooting
   - Helps customers with product usage and technical issues
   - Provides technical support and solutions

## Implementation Details

### Key Code Pattern

The critical implementation detail is the `.subAgents()` method call:

```java
AdkWebServer.start(LlmAgent.builder()
    .name("support-agent")
    .description("Customer support agent")
    .instruction("""
        Your role is help our customers.
        Call the `order-agent` for all questions related to order status.
        Call the `after-sale-agent` for inquiries about the received product.
        """)
    .model("gemini-2.5-flash")
    .subAgents(afterSaleAgent, orderAgent)  // Delegate to specialized sub-agents
    .build()
);
```

### Agent Instructions

Each agent has focused instructions that define its role and behavior:

**Supervisor Instructions:**
- Clearly specifies when to delegate to each sub-agent
- Uses explicit tool names (`order-agent`, `after-sale-agent`)
- Acts as a router, not a responder

**Sub-Agent Instructions:**
- Focused on specific domain expertise
- Provides consistent, specialized responses
- No awareness of other agents or overall system

## Running the Agent

### Method 1: Using the Shell Script (Recommended)

```bash
./src/main/resources/scripts/run-support-agent.sh
```

### Method 2: Using Maven Directly

```bash
# Load environment variables first
set -a; source .env; set +a

# Run the agent
mvn compile exec:java -Dexec.mainClass=com.example.agent.SupportAgent
```

### Method 3: IntelliJ IDEA

1. Open Run Configuration
2. Main class: `com.example.agent.SupportAgent`
3. Load environment variables from `.env` file
4. Run the configuration

## Accessing the Agent

Once started, the agent runs on **http://localhost:8080** with the ADK Dev UI.

## Test Scenarios

### Order Status Questions
Try these queries to trigger the `order-agent`:

- "Where is my order?"
- "What's the status of my delivery?"
- "Has my package shipped yet?"
- "When will my order arrive?"

**Expected Behavior:** The supervisor routes to `order-agent`, which responds that the order has been received, prepared, and is out for delivery.

### Product Support Questions
Try these queries to trigger the `after-sale-agent`:

- "My product won't turn on, can you help?"
- "How do I use this product?"
- "The device is not working properly"
- "I'm having trouble with the product I received"

**Expected Behavior:** The supervisor routes to `after-sale-agent`, which suggests turning the product off and on again.

## Benefits of This Pattern

### 1. Specialization
Each sub-agent focuses on a specific domain, leading to:
- Better quality responses
- More consistent behavior
- Easier maintenance and updates

### 2. Scalability
Easy to add new specialized agents:
```java
.subAgents(orderAgent, afterSaleAgent, billingAgent, returnsAgent)
```

### 3. Separation of Concerns
- Supervisor doesn't need detailed knowledge of every domain
- Sub-agents don't need to understand routing logic
- Each agent can be developed and tested independently

### 4. Flexibility
Sub-agents can be:
- Updated independently
- Replaced with improved versions
- Composed with different tools
- Reused across multiple supervisors

## Comparison with Other Patterns

### vs. Single Multi-Purpose Agent
❌ Single agent tries to handle everything → lower quality, harder to maintain
✅ Sub-agents specialize → better responses, easier updates

### vs. Agent-as-Tool Pattern
- **Agent-as-Tool**: Parent agent uses child agent's output as input to its own reasoning
- **Sub-Agent Delegation**: Supervisor completely hands off the conversation to sub-agent

Both patterns are valid; choose based on your use case:
- Use **Agent-as-Tool** when you need the parent to synthesize or transform sub-agent outputs
- Use **Sub-Agent Delegation** when you want complete handoff to specialists

## Architecture Patterns

This implementation demonstrates:

✅ **Hierarchical Agent Structure** - Clear parent-child relationships
✅ **Domain-Driven Design** - Agents organized by business capability
✅ **Delegation Pattern** - Supervisor routes, specialists execute
✅ **Single Responsibility** - Each agent has one focused purpose

## Extending the Pattern

### Adding More Sub-Agents

```java
LlmAgent billingAgent = LlmAgent.builder()
    .name("billing-agent")
    .description("Billing and payment agent")
    .instruction("Handle all billing and payment inquiries...")
    .model("gemini-2.5-flash")
    .build();

LlmAgent returnsAgent = LlmAgent.builder()
    .name("returns-agent")
    .description("Returns and refunds agent")
    .instruction("Process return and refund requests...")
    .model("gemini-2.5-flash")
    .build();

AdkWebServer.start(LlmAgent.builder()
    .name("support-agent")
    .instruction("""
        Route to:
        - `order-agent` for order status
        - `after-sale-agent` for product support
        - `billing-agent` for billing questions
        - `returns-agent` for returns/refunds
        """)
    .subAgents(orderAgent, afterSaleAgent, billingAgent, returnsAgent)
    .build()
);
```

### Multi-Level Delegation

Sub-agents can themselves have sub-agents:

```java
LlmAgent hardwareAgent = LlmAgent.builder()
    .name("hardware-support")
    .instruction("Handle hardware issues...")
    .build();

LlmAgent softwareAgent = LlmAgent.builder()
    .name("software-support")
    .instruction("Handle software issues...")
    .build();

LlmAgent afterSaleAgent = LlmAgent.builder()
    .name("after-sale-agent")
    .instruction("Route hardware issues to hardware-support, software to software-support")
    .subAgents(hardwareAgent, softwareAgent)
    .build();
```

## Troubleshooting

### Port 8080 Already in Use
```bash
./src/main/resources/scripts/kill-port-8080.sh
```

### Environment Variables Not Loaded
Ensure you're using the shell script, or manually export before running:
```bash
set -a; source .env; set +a
```

### Supervisor Not Delegating Correctly
Check that:
1. Sub-agent names in `.name()` match references in supervisor instructions
2. Supervisor instructions clearly specify when to use each sub-agent
3. Use backticks around agent names in instructions: `` `order-agent` ``

## Key Takeaways

1. **`.subAgents()` is the core method** for delegation pattern
2. **Clear instructions** in supervisor are critical for routing
3. **Sub-agents remain focused** on their specific domain
4. **Pattern scales well** - easy to add more specialists
5. **Mirrors human organization** - manager delegates to specialists

## Related Documentation

- [MASTERING_AGENTIC_WORKFLOWS.md](../ai_docs/MASTERING_AGENTIC_WORKFLOWS.md) - Overview of all agentic patterns
- [Google ADK Documentation](https://google.github.io/adk-docs/) - Official ADK docs
- [SearchAgentAsTool.java](../src/main/java/com/example/agent/SearchAgentAsTool.java) - Agent-as-Tool pattern example

---

**Implementation Date:** November 28, 2025  
**ADK Version:** 0.3.0  
**Model:** gemini-2.5-flash

