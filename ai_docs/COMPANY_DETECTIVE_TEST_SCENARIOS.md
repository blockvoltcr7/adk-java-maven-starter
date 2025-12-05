# CompanyDetective Test Scenarios

## Overview

This document provides comprehensive test scenarios for the CompanyDetective agent, including expected behaviors, edge cases, and validation criteria.

## Basic Functionality Tests

### Test 1: Standard Company Research

**Query**: "Research information about Tesla"

**Expected Behavior**:
1. Parallel agents activate simultaneously
2. All three research tasks complete within 5-7 seconds
3. Report compiler synthesizes results

**Expected Output Structure**:
```
## Company Profile
- Mission: [Tesla's mission about sustainable energy]
- Headquarters: [Austin, Texas / Palo Alto, California]
- CEO: [Elon Musk]
- Description: [Brief overview of electric vehicles and energy products]

## Latest News
- [3-4 recent headlines with dates]
- [Brief summaries]
- [Sources]

## Financial Snapshot
- Stock symbol: TSLA
- Recent performance: [Current trends]
- Earnings: [Recent quarterly results]
```

**Success Criteria**:
- ✅ All three sections present
- ✅ Information is current (within last few months)
- ✅ Report is coherent and well-formatted
- ✅ No duplicate information across sections

---

### Test 2: Tech Company

**Query**: "Tell me about Apple Inc."

**Expected Output**:
- CEO: Tim Cook
- Headquarters: Cupertino, California
- Recent iPhone/Mac/Services news
- Stock performance and quarterly earnings
- Market cap information

**Success Criteria**:
- ✅ Recognizes "Apple Inc." as technology company
- ✅ Finds relevant product news (iPhone, Mac, iPad, etc.)
- ✅ Includes AAPL stock information
- ✅ Report covers consumer electronics focus

---

### Test 3: Retail/E-commerce Company

**Query**: "Investigate Amazon"

**Expected Output**:
- CEO: Andy Jassy
- Headquarters: Seattle, Washington
- AWS, e-commerce, Prime news
- AMZN stock trends
- Retail and cloud computing focus

**Success Criteria**:
- ✅ Covers both e-commerce and cloud businesses
- ✅ Recent news about AWS or retail operations
- ✅ Stock and earnings information
- ✅ Mentions Prime or other services

---

### Test 4: Financial Services Company

**Query**: "Give me details on JPMorgan Chase"

**Expected Output**:
- CEO: Jamie Dimon
- Headquarters: New York, New York
- Banking and financial services news
- JPM stock performance
- Earnings and regulatory news

**Success Criteria**:
- ✅ Identifies as financial institution
- ✅ Banking-specific news and analysis
- ✅ Regulatory environment mentioned
- ✅ Financial metrics appropriate to industry

---

## Edge Cases and Error Handling

### Test 5: Private Company

**Query**: "Research information about SpaceX"

**Expected Behavior**:
- Company profile retrieved successfully
- News found (launches, contracts, etc.)
- Financial analyst returns: "SpaceX is a private company, stock not publicly traded"

**Success Criteria**:
- ✅ Report still generated with available information
- ✅ Graceful handling of missing stock data
- ✅ Focus on company operations and news instead

---

### Test 6: Subsidiary Company

**Query**: "Tell me about YouTube"

**Expected Behavior**:
- Recognizes YouTube as Google/Alphabet subsidiary
- Provides YouTube-specific news and updates
- May redirect to parent company (Alphabet) for financials

**Success Criteria**:
- ✅ Clarifies relationship to parent company
- ✅ Finds YouTube-specific news
- ✅ Handles stock info (uses GOOGL/GOOG)

---

### Test 7: Ambiguous Company Name

**Query**: "Research Apple"

**Expected Behavior**:
- Assumes "Apple Inc." (most likely interpretation)
- Provides tech company information
- Does not confuse with other entities

**Success Criteria**:
- ✅ Correctly identifies Apple Inc.
- ✅ No confusion with unrelated entities
- ✅ Complete report generated

---

### Test 8: Non-Existent Company

**Query**: "Tell me about XYZ123FakeCompany"

**Expected Behavior**:
- GoogleSearchTool returns no/minimal results
- Agents return error messages or empty data
- Report compiler handles gracefully

**Possible Outputs**:
```
## Company Profile
Unable to find information about XYZ123FakeCompany. 
Please verify the company name is correct.

## Latest News
No recent news found for XYZ123FakeCompany.

## Financial Snapshot
No financial data available for XYZ123FakeCompany.
```

**Success Criteria**:
- ✅ No crash or exception
- ✅ Clear message about missing information
- ✅ Suggests verifying company name

---

### Test 9: International Company

**Query**: "Research information about Samsung"

**Expected Output**:
- Headquarters: Seoul, South Korea
- Conglomerate structure mentioned
- News about electronics, semiconductors
- Stock information (may be limited for non-US)

**Success Criteria**:
- ✅ Correctly identifies as South Korean company
- ✅ Finds international news
- ✅ Handles currency/exchange rate information
- ✅ Mentions major business divisions

---

### Test 10: Recently Rebranded Company

**Query**: "Tell me about Meta"

**Expected Behavior**:
- Recognizes "Meta" as Facebook's parent company
- May mention "formerly Facebook"
- Provides current Meta focus (metaverse, VR, social media)

**Success Criteria**:
- ✅ Correctly identifies as Meta Platforms Inc.
- ✅ May reference Facebook history
- ✅ Current CEO: Mark Zuckerberg
- ✅ Stock symbol: META

---

## Performance Tests

### Test 11: Parallel Execution Verification

**Setup**: Monitor timing and execution order

**Query**: "Research information about Microsoft"

**Validation**:
1. Check logs/events for parallel agent start times
2. Verify all three agents start within ~same timeframe
3. Confirm total execution < 10 seconds
4. Verify report compiler waits for all agents to complete

**Success Criteria**:
- ✅ Parallel agents start nearly simultaneously (< 1 second apart)
- ✅ Total time: 5-7 seconds (not 15-20 seconds)
- ✅ No sequential bottleneck in parallel phase
- ✅ Report synthesis begins only after all agents complete

---

### Test 12: Multiple Consecutive Queries

**Queries** (run back-to-back):
1. "Research Tesla"
2. "Tell me about Google"
3. "Investigate Netflix"

**Expected Behavior**:
- Each query executes independently
- No state contamination between queries
- Consistent performance across all three

**Success Criteria**:
- ✅ No data from previous query appears in next
- ✅ Performance remains consistent (5-7 sec each)
- ✅ All three reports are complete and accurate

---

## Integration Tests

### Test 13: Google Search Tool Integration

**Query**: "Research information about a company founded in 2020"

**Expected Behavior**:
- GoogleSearchTool successfully queries Google
- Returns current, up-to-date information
- No stale or cached data

**Success Criteria**:
- ✅ Search results are recent (current year)
- ✅ No "information not available" errors
- ✅ API key authentication works
- ✅ Search quota not exceeded

---

### Test 14: State Management Between Agents

**Query**: "Tell me about Nvidia"

**Validation Points**:
1. companyProfiler saves to `outputKey("profile")`
2. newsFinder saves to `outputKey("news")`
3. financialAnalyst saves to `outputKey("financials")`
4. reportCompiler receives all three via placeholders

**Success Criteria**:
- ✅ All outputKeys contain data
- ✅ Placeholders {profile}, {news}, {financials} replaced correctly
- ✅ No placeholder strings visible in final output
- ✅ All sections properly formatted

---

## Stress Tests

### Test 15: Very Popular Company (High Search Volume)

**Query**: "Research information about Amazon"

**Expected Behavior**:
- GoogleSearchTool returns many results
- Agents filter and summarize effectively
- No information overload

**Success Criteria**:
- ✅ Report remains concise (not overwhelming)
- ✅ Most relevant information prioritized
- ✅ Top 3-4 news items, not all possible news
- ✅ Clear, focused financial snapshot

---

### Test 16: Company with Controversial News

**Query**: "Tell me about [company with recent controversy]"

**Expected Behavior**:
- News finder includes relevant recent controversies
- Professional, neutral tone maintained
- Balanced reporting of events

**Success Criteria**:
- ✅ Recent controversial news included
- ✅ Neutral, factual presentation
- ✅ No editorial bias
- ✅ Complete report despite sensitive content

---

## User Experience Tests

### Test 17: Vague Query

**Query**: "Company info"

**Expected Behavior**:
- Agent asks for clarification: "Which company would you like me to research?"
- Provides examples of valid queries
- Waits for specific company name

**Success Criteria**:
- ✅ Prompts user for company name
- ✅ Helpful guidance provided
- ✅ No attempted research with missing info

---

### Test 18: Multiple Companies in One Query

**Query**: "Compare Tesla and Ford"

**Expected Behavior** (Current Implementation):
- May research only first company mentioned
- Or may ask to research one at a time

**Future Enhancement**:
- Could run two parallel instances of market research
- Provide side-by-side comparison

**Success Criteria**:
- ✅ Graceful handling of multiple companies
- ✅ Clear communication about limitations
- ✅ Suggestion to ask about companies individually

---

## Error Recovery Tests

### Test 19: API Rate Limit Reached

**Scenario**: GoogleSearchTool quota exhausted

**Expected Behavior**:
- Agents return error messages in outputKeys
- Report compiler acknowledges limited data
- No complete failure

**Success Criteria**:
- ✅ Error message explains rate limit issue
- ✅ Partial results (if any) still presented
- ✅ Suggestion to try again later
- ✅ No application crash

---

### Test 20: Network Timeout

**Scenario**: Slow/unstable internet connection

**Expected Behavior**:
- GoogleSearchTool may timeout
- Agents handle timeout gracefully
- Some agents may succeed while others fail

**Success Criteria**:
- ✅ Partial results presented (from successful agents)
- ✅ Timeout clearly indicated for failed agents
- ✅ Report generated with available data
- ✅ No indefinite hanging

---

## Validation Checklist

For each test, verify:

- [ ] **Correctness**: Information is accurate and current
- [ ] **Completeness**: All three sections present (or graceful degradation)
- [ ] **Performance**: Parallel execution evident (< 10 seconds total)
- [ ] **Formatting**: Report is well-structured and readable
- [ ] **Error Handling**: Graceful handling of failures
- [ ] **State Management**: No cross-contamination between queries
- [ ] **Tool Integration**: GoogleSearchTool working properly
- [ ] **User Experience**: Clear, helpful responses

---

## Automated Testing Commands

```bash
# Test 1: Standard company
echo "Research information about Tesla" | test-script.sh

# Test 2: Tech company
echo "Tell me about Apple Inc." | test-script.sh

# Test 5: Private company
echo "Research information about SpaceX" | test-script.sh

# Test 8: Non-existent company
echo "Tell me about XYZ123FakeCompany" | test-script.sh

# Test 11: Performance verification
time echo "Research information about Microsoft" | test-script.sh
```

---

## Known Limitations

1. **Sequential Synthesis**: Report compiler runs sequentially, adding latency
   - *Impact*: ~2-3 seconds for final synthesis
   - *Mitigation*: Use faster model (gemini-2.5-flash)

2. **API Rate Limits**: Three concurrent Google Search requests per query
   - *Impact*: May hit quota faster than single-agent approaches
   - *Mitigation*: Implement caching or rate limiting

3. **Private Companies**: Limited financial data for non-public companies
   - *Impact*: Incomplete financial section
   - *Mitigation*: Graceful degradation with available data

4. **International Companies**: Some data may be US-centric
   - *Impact*: Less detailed info for non-US companies
   - *Mitigation*: Improved search queries with regional focus

---

## Success Metrics

**Target Performance**:
- Average response time: < 7 seconds
- Successful completion rate: > 95%
- Information accuracy: > 90%
- User satisfaction: "Report is comprehensive and helpful"

**Comparison to Baseline**:
- Sequential execution: ~15-20 seconds
- CompanyDetective (parallel): ~5-7 seconds
- **Improvement**: 2-3x faster

---

This test suite ensures the CompanyDetective agent delivers reliable, accurate, and efficient company research reports across a wide range of scenarios.

