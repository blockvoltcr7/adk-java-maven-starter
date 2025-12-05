# Mastering Agentic Workflows

## 6. Mastering Agentic Workflows

For complex problems, a single agent eventually hits limitations. When the goal consists of many sub-tasks, the prompt is overly detailed, or the agent has access to a huge number of functions, the LLM’s performance and accuracy degrade. The key is to divide and conquer by orchestrating multiple specialized agents.

ADK already ships with several orchestration helpers:

- **Sub-Agents**: Provided via `LlmAgent.subAgent()` to delegate responsibility to another agent. Ideal for user-driven, flexible tasks where the next step is not predetermined.
- **SequentialAgent**: Runs agents in a fixed order when the workflow has a strict sequence of steps.
- **ParallelAgent**: Executes agents at the same time, reducing latency for independent sub-tasks or data collection.
- **LoopAgent**: Repeats an agent’s logic until a condition is met, perfect for iterative refinement or self-correction.

The real power comes from combining these orchestrations—e.g., a `SequentialAgent` can invoke `ParallelAgent` steps while each parallel branch uses a `LoopAgent` for refinement.

### Workflow Overview

| Workflow | ADK Class | Use Case | Pros | Cons |
| --- | --- | --- | --- | --- |
| **Sub-Agents** | `LlmAgent` (with `.subAgent()`) | User-driven, flexible tasks where the next step is not always known. | High flexibility, conversational, great for user-facing bots. | Less predictable, relies on LLM reasoning for flow control. |
| **Sequential** | `SequentialAgent` | Fixed, multi-step processes where order is critical. | Predictable, reliable, easy to debug, guarantees order. | Inflexible, can be slower if tasks could be parallelized. |
| **Parallel** | `ParallelAgent` | Gathering data from multiple sources or running independent tasks. | Highly efficient, significantly reduces latency for I/O-bound work. | All tasks run; no short-circuiting. Less suitable for dependent tasks. |
| **Loop** | `LoopAgent` | Iterative refinement, self-correction, or processes that repeat until a condition is met. | Powerful for complex problem-solving, lets agents improve their own work. | Can lead to infinite loops if not designed carefully (always use `maxIterations`). |

### Guidance

- Start with a **sub-agent** when you need to offload specialized reasoning or tools from a conversational interface.
- Wrap repeatable, deterministic steps in a **SequentialAgent** to keep the workflow predictable.
- Use a **ParallelAgent** whenever you can safely run branches independently—e.g., fetching from multiple APIs or summarizing in different styles.
- Introduce a **LoopAgent** when the agent needs to refine its output, but always guard it with iteration caps or stop conditions.
- Mix and match: a Sequential workflow can include Parallel sub-branches and loops for refinement.

Combining these orchestrations gives you granular control over flow, latency, and reliability, ensuring the right agent handles each sub-task.

