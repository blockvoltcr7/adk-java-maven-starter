# SupportAgent - Quick Start Guide

## What is SupportAgent?

A customer support agent that demonstrates **sub-agent delegation** - where a supervisor intelligently routes customer questions to specialized sub-agents:

- **Order Agent** - Handles order status questions
- **After-Sale Agent** - Handles product troubleshooting

## Quick Start

### 1. Run the Agent

```bash
./src/main/resources/scripts/run-support-agent.sh
```

### 2. Open Browser

Navigate to **http://localhost:8080**

### 3. Test It Out

Try these example queries:

**For Order Status (routes to order-agent):**
- "Where is my order?"
- "What's the status of my delivery?"
- "Has my package shipped?"

**For Product Support (routes to after-sale-agent):**
- "My product won't turn on"
- "How do I use this product?"
- "The device is not working"

## What to Observe

Watch the Dev UI to see:
1. Your message goes to the **support-agent** (supervisor)
2. The supervisor decides which sub-agent to call
3. The appropriate sub-agent (order-agent or after-sale-agent) responds
4. The response is returned to you

## Key Code

The magic happens in one line:

```java
.subAgents(afterSaleAgent, orderAgent)
```

This tells the supervisor agent which specialists it can delegate to.

## Stopping the Agent

Press `Ctrl+C` in the terminal, or run:

```bash
./src/main/resources/scripts/kill-port-8080.sh
```

## Files Created

- **Agent**: `src/main/java/com/example/agent/SupportAgent.java`
- **Launcher**: `src/main/resources/scripts/run-support-agent.sh`
- **Documentation**: `ai_docs/SUB_AGENT_DELEGATION.md`

## Pattern Summary

**Sub-Agent Delegation** = Supervisor routes entire conversations to specialists

This is different from:
- **Agent-as-Tool** = Parent uses child's output as input for its own reasoning
- **Single Agent** = One agent tries to handle everything

## Next Steps

- Read the full documentation: `ai_docs/SUB_AGENT_DELEGATION.md`
- Extend with more sub-agents (billing, returns, etc.)
- Try multi-level delegation (sub-agents with their own sub-agents)

---

**Created:** November 28, 2025  
**Pattern:** Agentic Workflow #7 - Sub-Agent Delegation

