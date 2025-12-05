# Poet and Translator - Test Scenarios

## Quick Test Commands

Once you've started the agent with:
```bash
./src/main/resources/scripts/run-poet-and-translator.sh
```

Open **http://localhost:8080** and try these test cases:

---

## Test Case 1: Nature Theme
**Input:**
```
Write me a poem about nature
```

**Expected Behavior:**
1. Poet agent creates an English poem about nature (4-8 lines)
2. Translator agent converts it to French while maintaining rhyme
3. You see both versions in the response

---

## Test Case 2: Ocean Theme
**Input:**
```
Create a short poem about the ocean
```

**Expected Behavior:**
- English poem with ocean imagery
- French translation with preserved rhyme scheme
- Clear separation between original and translation

---

## Test Case 3: Love Theme
**Input:**
```
Compose a poem about love
```

**Expected Behavior:**
- Romantic English poem
- Emotional French translation
- Rhyme maintained in translation

---

## Test Case 4: Technology Theme
**Input:**
```
Write a poem about artificial intelligence
```

**Expected Behavior:**
- Modern/contemporary English poem
- French translation with technical vocabulary
- Creative approach to abstract concept

---

## Test Case 5: Haiku Request
**Input:**
```
Write a haiku about spring
```

**Expected Behavior:**
- Traditional haiku structure (5-7-5 syllables)
- French translation maintaining haiku essence
- Seasonal imagery preserved

---

## Test Case 6: Rhyme Scheme Request
**Input:**
```
Write a poem with ABAB rhyme scheme about friendship
```

**Expected Behavior:**
- English poem with clear ABAB pattern
- French translation attempting to maintain similar pattern
- Clear rhyme preservation effort

---

## What to Look For

### ✅ Success Indicators

1. **Two-Stage Response**: You should see the workflow execute in stages
2. **English Poem First**: Original poem displayed
3. **French Translation Second**: Translated version displayed
4. **Rhyme Preservation**: French version maintains poetic structure
5. **Semantic Accuracy**: Meaning preserved in translation

### ⚠️ Potential Issues

1. **Lost Rhyme**: If French doesn't rhyme, try regenerating or adjust instructions
2. **Too Long**: If poems are very long, specify "short poem" in request
3. **No Translation**: Check that {poem} placeholder is working correctly
4. **Timeout**: For complex requests, may need more processing time
5. **HTTP Header Too Large**: If you see "Request header is too large" error:
   - This is fixed in `application.properties` (header size increased to 64KB)
   - Clear browser cookies for localhost:8080
   - Try in incognito/private browsing mode
   - Restart the agent if the error persists

---

## Advanced Testing

### Test Sequential Order
Try asking:
```
Just translate this to French: "The sky is blue"
```

**Expected**: The poet agent should still create a poem first, then translator works. The sequential order is fixed and cannot be skipped.

### Test State Sharing
Check the Dev UI logs at http://localhost:8080 to see:
- Poet agent's output saved to `poem` key
- Translator agent receiving `{poem}` placeholder injection
- Final `translated-poem` output

### Test Multiple Requests
Send several requests in sequence:
1. "Write a poem about rain"
2. "Write a poem about sunshine"
3. "Write a poem about moonlight"

**Expected**: Each request creates a new poem and translation independently.

---

## Debugging Tips

### Enable Detailed Logging
Watch the terminal output for:
```
✓ Environment loaded from .env file
[INFO] Starting agent...
```

### Check Web UI Events
In the browser at http://localhost:8080:
- Click on "Events" or "Logs" tab
- See each agent's execution
- View the outputKey values
- Inspect placeholder injections

### Verify Shared State
Look for these keys in the event logs:
- `poem` - from poet agent
- `translated-poem` - from translator agent

---

## Performance Benchmarks

Typical response times:
- **Poet Agent**: 3-5 seconds
- **Translator Agent**: 3-5 seconds
- **Total Workflow**: 6-10 seconds

Factors affecting performance:
- Poem length request
- Model response time
- Network latency to Google AI

---

## Comparison Test

Try the same prompt with different agents:

### With PoetAndTranslator (Sequential):
```
Write a poem about stars
```
Result: English poem + French translation (deterministic)

### With a Single Agent:
```
Write a poem about stars in both English and French
```
Result: Single agent tries to do both (less reliable, may skip translation)

**Learning**: Sequential agents ensure both tasks are completed properly.

---

## Edge Cases

### Empty Request
**Input:** (blank)
**Expected**: Agent may ask for clarification or create a default poem

### Very Long Request
**Input:** 
```
Write a 50-line epic poem about the entire history of civilization from ancient times to modern day
```
**Expected**: May take longer, consider adding length constraints to poet agent

### Non-Poetry Request
**Input:**
```
What is the weather today?
```
**Expected**: Poet agent may create a poem about weather, translator translates it (agents follow their instructions regardless of input)

---

## Success Metrics

Track these to verify implementation:
- [ ] Both agents execute in correct order
- [ ] State sharing works (poem passed to translator)
- [ ] French translations maintain poetic quality
- [ ] Response time reasonable (<15 seconds)
- [ ] No errors in terminal logs
- [ ] Web UI shows both agent outputs

---

## Next Steps After Testing

1. **Extend the chain**: Add a poetry critic agent
2. **Parallel translation**: Modify to translate to multiple languages
3. **Loop refinement**: Add iteration to improve translation quality
4. **Add tools**: Connect to rhyme dictionary API
5. **Custom models**: Try gemini-2.5-pro for better translations

---

Happy testing! 🎭📝🇫🇷

