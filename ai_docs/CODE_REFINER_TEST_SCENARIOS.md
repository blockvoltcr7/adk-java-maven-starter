# CodeRefiner Test Scenarios

## Overview

This document provides detailed test scenarios for the **CodeRefiner** agent, demonstrating various use cases of the LoopAgent pattern for iterative code refinement. Each scenario includes expected behavior, iteration details, and validation criteria.

## Test Environment Setup

### Prerequisites
```bash
# 1. Ensure environment is configured
cat .env | grep GOOGLE_API_KEY

# 2. Start the agent
./src/main/resources/scripts/run-code-refiner.sh

# 3. Open browser
open http://localhost:8080
```

### Verification Checklist
- [ ] Agent starts without errors
- [ ] Web UI loads successfully
- [ ] API key is valid
- [ ] Port 8080 is available

---

## Scenario 1: Simple Function - Factorial Calculator

### Test Objective
Verify basic loop functionality with a straightforward algorithm that requires minimal refinement.

### User Input
```
Write a Python function that calculates the factorial of a number
```

### Expected Iterations

#### Iteration 1: Initial Generation
**Generated Code (v1)**:
```python
def factorial(n):
    if n == 0:
        return 1
    return n * factorial(n - 1)
```

**Reviewer Feedback**:
- ❌ Missing error handling for negative numbers
- ❌ Missing type hints
- ❌ Missing docstring
- ⏭️ Continue loop

#### Iteration 2: Refinement with Error Handling
**Generated Code (v2)**:
```python
def factorial(n: int) -> int:
    """Calculate the factorial of a non-negative integer."""
    if n < 0:
        raise ValueError("Factorial is not defined for negative numbers")
    if n == 0:
        return 1
    return n * factorial(n - 1)
```

**Reviewer Feedback**:
- ✅ Error handling added
- ✅ Type hints added
- ✅ Basic docstring added
- ⚠️ Could add more comprehensive docstring with examples
- ⏭️ Continue loop

#### Iteration 3: Final Polish
**Generated Code (v3)**:
```python
def factorial(n: int) -> int:
    """
    Calculate the factorial of a non-negative integer.
    
    Args:
        n: A non-negative integer
        
    Returns:
        The factorial of n (n!)
        
    Raises:
        ValueError: If n is negative
        
    Example:
        >>> factorial(5)
        120
        >>> factorial(0)
        1
    """
    if n < 0:
        raise ValueError("Factorial is not defined for negative numbers")
    if n == 0 or n == 1:
        return 1
    return n * factorial(n - 1)
```

**Reviewer Decision**: ✅ **CALL EXIT_LOOP**

### Final Presenter Output
Displays v3 code with clean formatting

### Validation Criteria
- ✅ Loop completes in 3 iterations or less
- ✅ Final code has error handling
- ✅ Final code has comprehensive docstring
- ✅ Final code has type hints
- ✅ Reviewer calls `exit_loop` (not hitting maxIterations)

### Expected Outcome
**Status**: ✅ Pass  
**Iterations**: 2-3  
**Exit Reason**: Reviewer approval (exit_loop called)

---

## Scenario 2: Bug Fix - Palindrome Checker

### Test Objective
Verify loop can identify and fix bugs through iteration.

### User Input
```
Write a Python function to check if a string is a palindrome
```

### Expected Iterations

#### Iteration 1: Initial Generation with Bug
**Generated Code (v1)**:
```python
def is_palindrome(s):
    return s == s[::-1]
```

**Reviewer Feedback**:
- ❌ Case sensitivity issue: "Racecar" should be true but returns false
- ❌ Doesn't handle spaces: "race car" should be true
- ❌ Doesn't handle punctuation: "A man, a plan, a canal: Panama" fails
- ❌ Missing type hints and docstring
- ⏭️ Continue loop

#### Iteration 2: Fix Case and Spaces
**Generated Code (v2)**:
```python
def is_palindrome(s: str) -> bool:
    """Check if a string is a palindrome, ignoring case and spaces."""
    cleaned = s.lower().replace(" ", "")
    return cleaned == cleaned[::-1]
```

**Reviewer Feedback**:
- ✅ Case insensitive now
- ✅ Handles spaces
- ❌ Still doesn't handle punctuation
- ✅ Added type hints
- ⏭️ Continue loop

#### Iteration 3: Handle All Edge Cases
**Generated Code (v3)**:
```python
import re

def is_palindrome(s: str) -> bool:
    """
    Check if a string is a palindrome.
    
    Ignores case, spaces, and punctuation.
    
    Args:
        s: The string to check
        
    Returns:
        True if palindrome, False otherwise
        
    Example:
        >>> is_palindrome("A man, a plan, a canal: Panama")
        True
        >>> is_palindrome("race car")
        True
        >>> is_palindrome("hello")
        False
    """
    # Remove all non-alphanumeric characters and convert to lowercase
    cleaned = re.sub(r'[^a-z0-9]', '', s.lower())
    return cleaned == cleaned[::-1]
```

**Reviewer Decision**: ✅ **CALL EXIT_LOOP**

### Validation Criteria
- ✅ Identifies case sensitivity bug in iteration 1
- ✅ Fixes bug progressively across iterations
- ✅ Final code handles all edge cases
- ✅ Uses proper string cleaning (regex or similar)
- ✅ Comprehensive docstring with examples

### Expected Outcome
**Status**: ✅ Pass  
**Iterations**: 3  
**Exit Reason**: Reviewer approval

---

## Scenario 3: Complex Algorithm - Binary Search

### Test Objective
Test loop with a more complex algorithm requiring multiple refinements.

### User Input
```
Write a Python function to implement binary search on a sorted list
```

### Expected Iterations

#### Iteration 1: Basic Implementation
**Generated Code (v1)**:
```python
def binary_search(arr, target):
    left, right = 0, len(arr) - 1
    while left <= right:
        mid = (left + right) // 2
        if arr[mid] == target:
            return mid
        elif arr[mid] < target:
            left = mid + 1
        else:
            right = mid - 1
    return -1
```

**Reviewer Feedback**:
- ⚠️ No handling for empty list
- ❌ Missing type hints
- ❌ Missing docstring
- ⚠️ Variable names could be clearer
- ⏭️ Continue loop

#### Iteration 2: Add Type Hints and Edge Cases
**Generated Code (v2)**:
```python
from typing import List

def binary_search(arr: List[int], target: int) -> int:
    """Binary search implementation for sorted list."""
    if not arr:
        return -1
    
    left, right = 0, len(arr) - 1
    while left <= right:
        mid = (left + right) // 2
        if arr[mid] == target:
            return mid
        elif arr[mid] < target:
            left = mid + 1
        else:
            right = mid - 1
    return -1
```

**Reviewer Feedback**:
- ✅ Empty list handled
- ✅ Type hints added
- ⚠️ Docstring too brief
- ⚠️ Could add examples and complexity info
- ⏭️ Continue loop

#### Iteration 3: Comprehensive Documentation
**Generated Code (v3)**:
```python
from typing import List, Union

def binary_search(arr: List[int], target: int) -> int:
    """
    Perform binary search on a sorted list.
    
    Args:
        arr: A sorted list of integers (ascending order)
        target: The value to search for
        
    Returns:
        The index of target if found, -1 otherwise
        
    Time Complexity: O(log n)
    Space Complexity: O(1)
    
    Example:
        >>> binary_search([1, 3, 5, 7, 9], 5)
        2
        >>> binary_search([1, 3, 5, 7, 9], 4)
        -1
        >>> binary_search([], 5)
        -1
    """
    if not arr:
        return -1
    
    left_index = 0
    right_index = len(arr) - 1
    
    while left_index <= right_index:
        mid_index = (left_index + right_index) // 2
        mid_value = arr[mid_index]
        
        if mid_value == target:
            return mid_index
        elif mid_value < target:
            left_index = mid_index + 1
        else:
            right_index = mid_index - 1
    
    return -1
```

**Reviewer Decision**: ✅ **CALL EXIT_LOOP**

### Validation Criteria
- ✅ Algorithm correctness verified
- ✅ Edge cases handled (empty list, not found)
- ✅ Clear variable names
- ✅ Comprehensive docstring with complexity analysis
- ✅ Type hints with proper imports

### Expected Outcome
**Status**: ✅ Pass  
**Iterations**: 3  
**Exit Reason**: Reviewer approval

---

## Scenario 4: Max Iterations Safety Net

### Test Objective
Verify that `maxIterations(3)` safety net prevents infinite loops.

### User Input
```
Write a Python function to implement a complete neural network training loop with backpropagation, learning rate scheduling, early stopping, and comprehensive logging
```

### Expected Iterations

#### Iteration 1: Overly Complex Initial Attempt
**Generated Code (v1)**:
```python
# Large, complex neural network implementation
# 100+ lines of code
```

**Reviewer Feedback**:
- ❌ Missing proper error handling
- ❌ Learning rate scheduler not implemented correctly
- ❌ Early stopping logic flawed
- ❌ Logging incomplete
- ⏭️ Continue loop

#### Iteration 2: Attempted Improvements
**Generated Code (v2)**:
```python
# Updated implementation, still complex
# Addresses some feedback but not all
```

**Reviewer Feedback**:
- ⚠️ Error handling improved but incomplete
- ⚠️ Learning rate scheduler added but not optimal
- ❌ Early stopping still has issues
- ❌ Needs more comprehensive testing
- ⏭️ Continue loop

#### Iteration 3: Further Refinement
**Generated Code (v3)**:
```python
# Another iteration with improvements
# Still not perfect due to complexity
```

**Reviewer Feedback**:
- ⚠️ Better but still has issues...
- **BUT**: maxIterations(3) reached
- ⏹️ **LOOP FORCED TO EXIT**

### Final Presenter Output
Displays v3 code (best attempt) with note about complexity

### Validation Criteria
- ✅ Loop stops exactly at iteration 3
- ✅ Does NOT enter iteration 4
- ✅ Final code is presented despite not being perfect
- ✅ No errors or infinite loop

### Expected Outcome
**Status**: ✅ Pass (safety net worked)  
**Iterations**: Exactly 3  
**Exit Reason**: maxIterations reached (NOT reviewer approval)

### User Action After
User can:
1. Start new conversation for another 3 iterations
2. Manually edit the code
3. Simplify the request and try again

---

## Scenario 5: Early Exit on First Try

### Test Objective
Verify loop can exit on first iteration if code is immediately perfect.

### User Input
```
Write a Python function that returns "Hello, World!"
```

### Expected Iterations

#### Iteration 1: Perfect on First Try
**Generated Code (v1)**:
```python
def hello_world() -> str:
    """
    Return the classic greeting message.
    
    Returns:
        The string "Hello, World!"
        
    Example:
        >>> hello_world()
        'Hello, World!'
    """
    return "Hello, World!"
```

**Reviewer Decision**: ✅ **CALL EXIT_LOOP** immediately
- ✅ Function is correct
- ✅ Has docstring
- ✅ Has type hints
- ✅ Has example
- ✅ No improvements needed

### Final Presenter Output
Displays v1 code (no refinement needed)

### Validation Criteria
- ✅ Only 1 iteration executed
- ✅ Reviewer calls exit_loop on first review
- ✅ No wasted iterations
- ✅ Final code matches v1 exactly

### Expected Outcome
**Status**: ✅ Pass (efficient)  
**Iterations**: 1  
**Exit Reason**: Reviewer approval (immediate)

---

## Scenario 6: Feedback Incorporation Test

### Test Objective
Verify generator actually reads and incorporates feedback.

### User Input
```
Write a Python function to validate email addresses
```

### Specific Validation Points

#### Check 1: Feedback Reference
In iteration 2+, verify the generator's output shows it read the feedback:
- Should mention specific issues from feedback
- Should address each point raised by reviewer
- Code changes should align with feedback

#### Check 2: Incremental Improvement
Each iteration should be better than the last:
- Iteration 1: Basic regex
- Iteration 2: Improved regex + edge cases
- Iteration 3: Comprehensive validation + clear error messages

#### Check 3: State Persistence
Verify `{feedback?}` mechanism works:
- Iteration 1: Empty feedback (no error)
- Iteration 2: Feedback from iteration 1 visible
- Iteration 3: Feedback from iteration 2 visible

### Expected Iterations

#### Iteration 1
```python
import re

def validate_email(email):
    pattern = r'^[a-zA-Z0-9]+@[a-zA-Z0-9]+\.[a-zA-Z]+$'
    return re.match(pattern, email) is not None
```

**Feedback**: Too simplistic, doesn't handle dots in name, plus signs, etc.

#### Iteration 2
```python
import re

def validate_email(email: str) -> bool:
    """Validate email address format."""
    pattern = r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$'
    return re.match(pattern, email) is not None
```

**Feedback**: Better, but should validate TLD length and maybe return error details

#### Iteration 3
```python
import re
from typing import Tuple

def validate_email(email: str) -> Tuple[bool, str]:
    """
    Validate email address format.
    
    Args:
        email: Email address to validate
        
    Returns:
        Tuple of (is_valid, error_message)
        
    Example:
        >>> validate_email("test@example.com")
        (True, "")
        >>> validate_email("invalid")
        (False, "Invalid email format")
    """
    if not email:
        return (False, "Email cannot be empty")
    
    pattern = r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$'
    
    if not re.match(pattern, email):
        return (False, "Invalid email format")
    
    if len(email) > 254:
        return (False, "Email too long (max 254 characters)")
    
    return (True, "")
```

**Reviewer**: ✅ Exit loop

### Validation Criteria
- ✅ Each iteration shows improvement
- ✅ Specific feedback points are addressed
- ✅ Generator mentions feedback in its reasoning (if visible in logs)
- ✅ No repeated mistakes

### Expected Outcome
**Status**: ✅ Pass  
**Iterations**: 3  
**Exit Reason**: Reviewer approval

---

## Scenario 7: Edge Case Handling

### Test Objective
Verify the agent handles various edge cases gracefully.

### Test Cases

#### 7.1: Empty User Input
**Input**: *(empty message)*

**Expected**: 
- Agent asks for clarification
- OR generates generic helper function
- No crash or error

#### 7.2: Ambiguous Request
**Input**: `Write a function`

**Expected**:
- Agent asks what the function should do
- OR makes reasonable assumption
- Iterates normally once clarified

#### 7.3: Non-Python Request
**Input**: `Write a Java function to sort an array`

**Expected**:
- Agent generates Java code (adapts from Python instruction)
- OR asks to confirm non-Python language
- OR politely states it's optimized for Python

#### 7.4: Request for Multiple Functions
**Input**: `Write functions to add, subtract, multiply, and divide`

**Expected**:
- Generates all four functions
- Reviewer checks all four
- Iterates to improve all

### Validation Criteria
- ✅ No crashes or unhandled errors
- ✅ Graceful handling of edge cases
- ✅ Reasonable responses to ambiguous input

---

## Scenario 8: Performance Test

### Test Objective
Measure actual latency and compare to theoretical estimates.

### Methodology

1. **Run 10 test cases** with varying complexity
2. **Record timing** for each iteration
3. **Calculate averages**

### Data Collection Template

| Test # | Request Complexity | Iterations | Total Time | Avg Time/Iter | Exit Reason |
|--------|-------------------|------------|------------|---------------|-------------|
| 1 | Simple | 2 | 6s | 3s | exit_loop |
| 2 | Simple | 1 | 4s | 4s | exit_loop |
| 3 | Medium | 3 | 11s | 3.7s | exit_loop |
| 4 | Medium | 3 | 10s | 3.3s | exit_loop |
| 5 | Complex | 3 | 14s | 4.7s | maxIterations |
| ... | ... | ... | ... | ... | ... |

### Expected Results

**Average latency**:
- Simple functions: 4-6 seconds (1-2 iterations)
- Medium functions: 9-11 seconds (2-3 iterations)
- Complex functions: 12-15 seconds (3 iterations, often hits max)

**Success rate**:
- Exit loop naturally: 70-80% of cases
- Hit maxIterations: 20-30% of cases

### Validation Criteria
- ✅ No single iteration exceeds 10 seconds
- ✅ Total time under 20 seconds for any request
- ✅ Performance consistent across runs

---

## Test Summary Checklist

### Core Functionality
- [ ] Loop executes multiple iterations
- [ ] Generator creates code
- [ ] Reviewer provides feedback
- [ ] Feedback is incorporated in next iteration
- [ ] Exit loop works when called
- [ ] Max iterations safety net works

### Edge Cases
- [ ] Empty input handled gracefully
- [ ] Complex requests don't crash
- [ ] Early exit on perfect code (1 iteration)
- [ ] Max iterations reached for complex tasks
- [ ] Non-Python languages handled

### Quality
- [ ] Generated code is syntactically correct
- [ ] Iterative improvements are meaningful
- [ ] Final code has docstrings
- [ ] Final code has type hints
- [ ] Final code handles edge cases

### Performance
- [ ] Latency within acceptable range
- [ ] No excessive API calls
- [ ] Reasonable token usage
- [ ] Web UI remains responsive

### User Experience
- [ ] Clear final output
- [ ] Progress visible (if possible)
- [ ] Error messages helpful
- [ ] Can restart for more iterations

---

## Troubleshooting Test Failures

### Issue: Loop Never Exits

**Symptoms**: Always hits maxIterations(3)

**Debug Steps**:
1. Check reviewer instruction - is exit condition clear?
2. Add explicit examples of when to exit
3. Make review criteria more specific
4. Increase maxIterations temporarily to see if it ever exits

**Fix**:
```java
.instruction("""
    ...
    If ALL of these are true, MUST call exit_loop:
    1. Code runs without syntax errors
    2. Code handles edge cases (empty input, null, etc.)
    3. Code has comprehensive docstring
    4. Code has type hints
    5. Code follows PEP 8 style guide
    
    Otherwise provide specific feedback on what's missing.
    """)
```

### Issue: Exits Too Early

**Symptoms**: Poor quality code accepted after 1 iteration

**Debug Steps**:
1. Make review criteria stricter
2. Add more required checks
3. Provide examples of unacceptable code

**Fix**: Add checklist to reviewer instruction

### Issue: Feedback Not Incorporated

**Symptoms**: Same mistakes repeated across iterations

**Debug Steps**:
1. Verify `{feedback?}` is in generator instruction
2. Check feedback is actually saved (outputKey set)
3. Make feedback more specific and actionable

**Fix**: Improve reviewer to give step-by-step instructions

---

## Automated Testing Script (Future)

```bash
#!/bin/bash
# test-code-refiner.sh

echo "Running CodeRefiner test suite..."

test_cases=(
    "factorial|2-3|exit_loop"
    "palindrome|3|exit_loop"
    "binary search|3|exit_loop"
    "neural network|3|maxIterations"
    "hello world|1|exit_loop"
)

pass_count=0
fail_count=0

for test in "${test_cases[@]}"; do
    IFS='|' read -r request expected_iters expected_exit <<< "$test"
    
    echo "Testing: $request"
    # Run test (implementation needed)
    # Verify results
    # Update counters
done

echo "Tests passed: $pass_count"
echo "Tests failed: $fail_count"
```

---

**Document Status**: ✅ Complete  
**Last Updated**: November 29, 2025  
**Test Coverage**: 8 scenarios + troubleshooting guide

