# CompanyDetective Visual Guide with Mermaid Diagrams

This document provides visual diagrams using Mermaid to help understand the CompanyDetective agent architecture and workflows.

---

## 📊 Overall Architecture

```mermaid
graph TB
    User[👤 User Query<br/>'Research Tesla']
    
    CD[🤖 CompanyDetective<br/>SequentialAgent]
    
    MR[🔬 MarketResearcher<br/>ParallelAgent]
    
    CP[📋 CompanyProfiler<br/>LlmAgent]
    NF[📰 NewsFinder<br/>LlmAgent]
    FA[💰 FinancialAnalyst<br/>LlmAgent]
    
    GST1[🔍 GoogleSearchTool]
    GST2[🔍 GoogleSearchTool]
    GST3[🔍 GoogleSearchTool]
    
    State[(📦 Shared State<br/>profile, news, financials)]
    
    RC[📝 ReportCompiler<br/>LlmAgent]
    
    Report[📄 Final Report]
    
    User -->|Query| CD
    CD -->|Step 1| MR
    
    MR -.->|Parallel| CP
    MR -.->|Parallel| NF
    MR -.->|Parallel| FA
    
    CP -->|Uses| GST1
    NF -->|Uses| GST2
    FA -->|Uses| GST3
    
    CP -->|outputKey='profile'| State
    NF -->|outputKey='news'| State
    FA -->|outputKey='financials'| State
    
    MR -->|Step 2| RC
    State -->|Provides data| RC
    
    RC -->|Synthesizes| Report
    Report -->|Returns| User
    
    style CD fill:#e1f5ff
    style MR fill:#fff4e1
    style CP fill:#e8f5e8
    style NF fill:#e8f5e8
    style FA fill:#e8f5e8
    style RC fill:#ffe8f5
    style State fill:#f0f0f0
```

---

## ⚡ Parallel vs Sequential Execution

### Sequential Execution (Traditional Approach)

```mermaid
gantt
    title Sequential Execution Timeline
    dateFormat X
    axisFormat %Ls
    
    section Agents
    Company Profiler : 0, 5000
    News Finder      : 5000, 10000
    Financial Analyst: 10000, 15000
    Report Compiler  : 15000, 18000
    
    section Total Time
    Total Duration   : 0, 18000
```

**Total Time: ~18 seconds**

### Parallel Execution (CompanyDetective)

```mermaid
gantt
    title Parallel Execution Timeline
    dateFormat X
    axisFormat %Ls
    
    section Parallel Phase
    Company Profiler : 0, 5000
    News Finder      : 0, 5000
    Financial Analyst: 0, 5000
    
    section Sequential Phase
    Report Compiler  : 5000, 8000
    
    section Total Time
    Total Duration   : 0, 8000
```

**Total Time: ~8 seconds (2.25x faster!)**

---

## 🔄 Workflow State Machine

```mermaid
stateDiagram-v2
    [*] --> Idle
    
    Idle --> ParallelResearch : User submits query
    
    ParallelResearch --> ProfileSearch : Start parallel execution
    ParallelResearch --> NewsSearch : Start parallel execution
    ParallelResearch --> FinancialSearch : Start parallel execution
    
    ProfileSearch --> StateStorage : Save to 'profile'
    NewsSearch --> StateStorage : Save to 'news'
    FinancialSearch --> StateStorage : Save to 'financials'
    
    StateStorage --> WaitingForAll : Collecting results
    
    WaitingForAll --> ReportSynthesis : All agents complete
    
    ReportSynthesis --> ResponseReady : Report generated
    
    ResponseReady --> Idle : Return to user
    
    note right of ParallelResearch
        Three agents run
        concurrently
        (~5-7 seconds)
    end note
    
    note right of ReportSynthesis
        Sequential synthesis
        (~2-3 seconds)
    end note
```

---

## 🏗️ Component Interaction Diagram

```mermaid
sequenceDiagram
    actor User
    participant CD as CompanyDetective<br/>(SequentialAgent)
    participant MR as MarketResearcher<br/>(ParallelAgent)
    participant CP as CompanyProfiler
    participant NF as NewsFinder
    participant FA as FinancialAnalyst
    participant GST as GoogleSearchTool
    participant State as Shared State
    participant RC as ReportCompiler
    
    User->>CD: "Research Tesla"
    activate CD
    
    CD->>MR: Execute Step 1 (Parallel)
    activate MR
    
    par Parallel Execution
        MR->>CP: Start
        activate CP
        CP->>GST: Search company profile
        GST-->>CP: Return results
        CP->>State: Save to 'profile'
        deactivate CP
    and
        MR->>NF: Start
        activate NF
        NF->>GST: Search latest news
        GST-->>NF: Return results
        NF->>State: Save to 'news'
        deactivate NF
    and
        MR->>FA: Start
        activate FA
        FA->>GST: Search financials
        GST-->>FA: Return results
        FA->>State: Save to 'financials'
        deactivate FA
    end
    
    MR-->>CD: All parallel agents complete
    deactivate MR
    
    CD->>RC: Execute Step 2 (Sequential)
    activate RC
    RC->>State: Get 'profile', 'news', 'financials'
    State-->>RC: Return all data
    RC->>RC: Synthesize report
    RC-->>CD: Return formatted report
    deactivate RC
    
    CD-->>User: Final comprehensive report
    deactivate CD
```

---

## 📦 Data Flow Diagram

```mermaid
flowchart LR
    subgraph Input
        Q[User Query:<br/>'Research Tesla']
    end
    
    subgraph ParallelPhase["Parallel Research Phase (5-7s)"]
        direction TB
        A1[CompanyProfiler]
        A2[NewsFinder]
        A3[FinancialAnalyst]
    end
    
    subgraph DataLayer["Shared State Storage"]
        direction TB
        D1[profile:<br/>'Tesla is an EV company...']
        D2[news:<br/>'• New Model 3<br/>• Stock up 15%...']
        D3[financials:<br/>'TSLA: $245.50<br/>Earnings beat...']
    end
    
    subgraph SynthesisPhase["Sequential Synthesis Phase (2-3s)"]
        S[ReportCompiler:<br/>Combines all data]
    end
    
    subgraph Output
        R[Final Report:<br/>3 sections,<br/>formatted]
    end
    
    Q --> A1
    Q --> A2
    Q --> A3
    
    A1 -->|outputKey| D1
    A2 -->|outputKey| D2
    A3 -->|outputKey| D3
    
    D1 -->|profile data| S
    D2 -->|news data| S
    D3 -->|financials data| S
    
    S --> R
    
    style Q fill:#e1f5ff
    style ParallelPhase fill:#fff4e1
    style DataLayer fill:#f0f0f0
    style SynthesisPhase fill:#ffe8f5
    style R fill:#e8f5e8
```

---

## 🎯 Agent Hierarchy

```mermaid
graph TD
    Root[CompanyDetective<br/>Root SequentialAgent]
    
    Root --> Step1[Step 1: MarketResearcher<br/>ParallelAgent]
    Root --> Step2[Step 2: ReportCompiler<br/>LlmAgent]
    
    Step1 --> Agent1[CompanyProfiler<br/>LlmAgent]
    Step1 --> Agent2[NewsFinder<br/>LlmAgent]
    Step1 --> Agent3[FinancialAnalyst<br/>LlmAgent]
    
    Agent1 --> Tool1[GoogleSearchTool]
    Agent2 --> Tool2[GoogleSearchTool]
    Agent3 --> Tool3[GoogleSearchTool]
    
    Agent1 --> Out1[outputKey: 'profile']
    Agent2 --> Out2[outputKey: 'news']
    Agent3 --> Out3[outputKey: 'financials']
    
    Out1 --> Step2
    Out2 --> Step2
    Out3 --> Step2
    
    Step2 --> Final[Final Report]
    
    style Root fill:#4a90e2,color:#fff
    style Step1 fill:#f5a623
    style Step2 fill:#d0021b,color:#fff
    style Agent1 fill:#7ed321
    style Agent2 fill:#7ed321
    style Agent3 fill:#7ed321
    style Final fill:#50e3c2
```

---

## 🧪 Test Scenario Flow

```mermaid
flowchart TD
    Start([Start Test])
    
    Query{Test Type?}
    
    Basic[Basic Company Test<br/>e.g., 'Research Tesla']
    Edge[Edge Case Test<br/>e.g., 'Research SpaceX']
    Perf[Performance Test<br/>Monitor timing]
    Error[Error Handling Test<br/>Invalid company]
    
    Execute[Execute CompanyDetective]
    
    Parallel[Parallel Agents Execute]
    
    Check1{All agents<br/>complete?}
    
    Synthesize[Report Compilation]
    
    Check2{Report<br/>valid?}
    
    Validate[Validate Output]
    
    Success([✅ Test Passed])
    Failure([❌ Test Failed])
    
    Start --> Query
    
    Query -->|Basic| Basic
    Query -->|Edge| Edge
    Query -->|Performance| Perf
    Query -->|Error| Error
    
    Basic --> Execute
    Edge --> Execute
    Perf --> Execute
    Error --> Execute
    
    Execute --> Parallel
    
    Parallel --> Check1
    
    Check1 -->|Yes| Synthesize
    Check1 -->|No/Timeout| Failure
    
    Synthesize --> Check2
    
    Check2 -->|Yes| Validate
    Check2 -->|No| Failure
    
    Validate -->|Pass| Success
    Validate -->|Fail| Failure
    
    style Success fill:#7ed321
    style Failure fill:#d0021b,color:#fff
    style Execute fill:#4a90e2,color:#fff
```

---

## 🔍 outputKey State Management

```mermaid
graph LR
    subgraph Agents["Research Agents"]
        A1[CompanyProfiler]
        A2[NewsFinder]
        A3[FinancialAnalyst]
    end
    
    subgraph State["Shared State Object"]
        S1[profile: String]
        S2[news: String]
        S3[financials: String]
    end
    
    subgraph Compiler["Report Compiler"]
        RC[ReportCompiler<br/>with placeholders]
    end
    
    subgraph Template["Instruction Template"]
        T["## Company Profile<br/>{profile}<br/><br/>## Latest News<br/>{news}<br/><br/>## Financials<br/>{financials}"]
    end
    
    A1 -->|.outputKey('profile')| S1
    A2 -->|.outputKey('news')| S2
    A3 -->|.outputKey('financials')| S3
    
    S1 -.->|Replace profile| T
    S2 -.->|Replace news| T
    S3 -.->|Replace financials| T
    
    T --> RC
    
    RC --> Output[Final Formatted Report]
    
    style State fill:#f0f0f0
    style Template fill:#fff4e1
    style Output fill:#e8f5e8
```

---

## 🚦 Error Handling Flow

```mermaid
flowchart TD
    Start([User Query])
    
    Execute[Execute ParallelAgent]
    
    Agent1[CompanyProfiler]
    Agent2[NewsFinder]
    Agent3[FinancialAnalyst]
    
    Check1{Agent 1<br/>Success?}
    Check2{Agent 2<br/>Success?}
    Check3{Agent 3<br/>Success?}
    
    Data1[profile: Data]
    Data2[news: Data]
    Data3[financials: Data]
    
    Error1[profile: Error message]
    Error2[news: Error message]
    Error3[financials: Error message]
    
    Compile[Report Compiler]
    
    Partial[Generate Partial Report<br/>with available data]
    
    Complete[Generate Complete Report]
    
    User([Return to User])
    
    Start --> Execute
    
    Execute --> Agent1
    Execute --> Agent2
    Execute --> Agent3
    
    Agent1 --> Check1
    Agent2 --> Check2
    Agent3 --> Check3
    
    Check1 -->|Yes| Data1
    Check1 -->|No| Error1
    
    Check2 -->|Yes| Data2
    Check2 -->|No| Error2
    
    Check3 -->|Yes| Data3
    Check3 -->|No| Error3
    
    Data1 --> Compile
    Data2 --> Compile
    Data3 --> Compile
    Error1 --> Compile
    Error2 --> Compile
    Error3 --> Compile
    
    Compile -->|All successful| Complete
    Compile -->|Some failed| Partial
    
    Complete --> User
    Partial --> User
    
    style Data1 fill:#7ed321
    style Data2 fill:#7ed321
    style Data3 fill:#7ed321
    style Error1 fill:#f5a623
    style Error2 fill:#f5a623
    style Error3 fill:#f5a623
    style Complete fill:#7ed321
    style Partial fill:#f5a623
```

---

## 📈 Performance Comparison Chart

```mermaid
graph LR
    subgraph Sequential["Sequential Execution"]
        direction TB
        S1[Agent 1: 5s]
        S2[Agent 2: 5s]
        S3[Agent 3: 5s]
        S4[Compile: 3s]
        
        S1 --> S2 --> S3 --> S4
        
        Total1[Total: 18s]
        S4 --> Total1
    end
    
    subgraph Parallel["Parallel Execution"]
        direction TB
        P1[Agent 1: 5s]
        P2[Agent 2: 5s]
        P3[Agent 3: 5s]
        
        P4[Compile: 3s]
        
        P1 --> P4
        P2 --> P4
        P3 --> P4
        
        Total2[Total: 8s]
        P4 --> Total2
    end
    
    Improvement["⚡ 2.25x Faster!"]
    
    Total1 -.->|vs| Total2
    Total2 --> Improvement
    
    style Sequential fill:#ffebee
    style Parallel fill:#e8f5e9
    style Total1 fill:#d0021b,color:#fff
    style Total2 fill:#7ed321
    style Improvement fill:#4a90e2,color:#fff
```

---

## 🎨 Agent Instruction Flow

```mermaid
flowchart TD
    subgraph CP["CompanyProfiler"]
        CPI[Instruction:<br/>'Find mission, CEO,<br/>headquarters']
        CPT[GoogleSearchTool]
        CPO[Output:<br/>'Tesla Inc. is an<br/>EV company...']
        
        CPI --> CPT --> CPO
    end
    
    subgraph NF["NewsFinder"]
        NFI[Instruction:<br/>'Find top 3-4<br/>recent headlines']
        NFT[GoogleSearchTool]
        NFO[Output:<br/>'• Model 3 update<br/>• Stock rises...']
        
        NFI --> NFT --> NFO
    end
    
    subgraph FA["FinancialAnalyst"]
        FAI[Instruction:<br/>'Find stock trends,<br/>earnings']
        FAT[GoogleSearchTool]
        FAO[Output:<br/>'TSLA: $245.50<br/>+15% QoQ...']
        
        FAI --> FAT --> FAO
    end
    
    subgraph RC["ReportCompiler"]
        RCI[Instruction Template<br/>with placeholders]
        RCP[Replace:<br/>{profile} → CPO<br/>{news} → NFO<br/>{financials} → FAO]
        RCO[Synthesized Report]
        
        RCI --> RCP --> RCO
    end
    
    CPO -.-> RCP
    NFO -.-> RCP
    FAO -.-> RCP
    
    style CP fill:#e3f2fd
    style NF fill:#e8f5e9
    style FA fill:#fff3e0
    style RC fill:#f3e5f5
```

---

## 🔧 Tool Integration Architecture

```mermaid
graph TB
    subgraph Agents["Agent Layer"]
        A1[CompanyProfiler]
        A2[NewsFinder]
        A3[FinancialAnalyst]
    end
    
    subgraph Tools["Tool Layer"]
        GST[GoogleSearchTool]
    end
    
    subgraph External["External Services"]
        Google[Google Search API]
    end
    
    subgraph Config["Configuration"]
        ENV[.env file<br/>GOOGLE_API_KEY]
    end
    
    ENV -.->|Loads credentials| GST
    
    A1 -->|Query 1:<br/>'Tesla CEO'| GST
    A2 -->|Query 2:<br/>'Tesla news'| GST
    A3 -->|Query 3:<br/>'TSLA stock'| GST
    
    GST -->|3 concurrent requests| Google
    
    Google -.->|Response 1| A1
    Google -.->|Response 2| A2
    Google -.->|Response 3| A3
    
    style Agents fill:#e1f5ff
    style Tools fill:#fff4e1
    style External fill:#e8f5e8
    style Config fill:#ffe8f5
```

---

## 🏃‍♂️ Execution Timeline

```mermaid
gantt
    title CompanyDetective Execution Timeline (Example: "Research Tesla")
    dateFormat X
    axisFormat %Ls
    
    section User Interaction
    User submits query       : milestone, 0, 0
    
    section Parallel Phase
    CompanyProfiler starts   : active, p1, 0, 5000
    NewsFinder starts        : active, p2, 0, 5000
    FinancialAnalyst starts  : active, p3, 0, 5000
    
    section State Storage
    Save to 'profile'        : milestone, 5000, 5000
    Save to 'news'           : milestone, 5000, 5000
    Save to 'financials'     : milestone, 5000, 5000
    
    section Sequential Phase
    ReportCompiler executes  : active, s1, 5000, 8000
    
    section Response
    Return to user           : milestone, 8000, 8000
```

---

## 💡 Key Concepts Summary

```mermaid
mindmap
    root((CompanyDetective))
        Orchestration
            ParallelAgent
                Run agents concurrently
                Reduce latency
                3x faster
            SequentialAgent
                Fixed execution order
                Deterministic flow
                Synthesis step
        State Management
            outputKey
                Save agent results
                Named storage
            Placeholders
                {profile}
                {news}
                {financials}
        Tools
            GoogleSearchTool
                Real-time data
                Web search
                API integration
        Performance
            5-7 seconds
                Parallel phase
            2-3 seconds
                Synthesis phase
            Total: ~8 seconds
```

---

## 🎯 Decision Tree for Agent Selection

```mermaid
flowchart TD
    Start{Need to research<br/>company info?}
    
    Multi{Multiple data<br/>sources needed?}
    
    Independent{Are tasks<br/>independent?}
    
    Time{Time-sensitive<br/>application?}
    
    UseParallel[✅ Use ParallelAgent<br/>CompanyDetective pattern]
    
    UseSequential[Use SequentialAgent<br/>Step-by-step pattern]
    
    UseSingle[Use Single LlmAgent<br/>Simple pattern]
    
    UseSubAgent[Use Sub-Agent Delegation<br/>Dynamic routing]
    
    Start -->|Yes| Multi
    Start -->|No| UseSingle
    
    Multi -->|Yes| Independent
    Multi -->|No| UseSingle
    
    Independent -->|Yes| Time
    Independent -->|No| UseSequential
    
    Time -->|Yes| UseParallel
    Time -->|No| UseSequential
    
    Start -->|Need routing| UseSubAgent
    
    style UseParallel fill:#7ed321
    style Start fill:#4a90e2,color:#fff
```

---

## 📚 Documentation

For more details, see:
- **Implementation Guide**: `COMPANY_DETECTIVE_IMPLEMENTATION.md`
- **Quick Start**: `COMPANY_DETECTIVE_QUICKSTART.md`
- **Test Scenarios**: `COMPANY_DETECTIVE_TEST_SCENARIOS.md`
- **Summary**: `COMPANY_DETECTIVE_SUMMARY.md`

---

## 🚀 Quick Start

```bash
# Run the agent
./src/main/resources/scripts/run-company-detective.sh

# Open browser
http://localhost:8080

# Try a query
"Research information about Tesla"
```

---

**These Mermaid diagrams are interactive in most Markdown viewers (GitHub, GitLab, VS Code, etc.)**

