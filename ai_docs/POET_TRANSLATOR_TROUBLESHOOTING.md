# Troubleshooting Guide - Poet and Translator Agent

## Common Issues and Solutions

### ❌ Issue: "Request header is too large" Error

**Error Message:**
```
java.lang.IllegalArgumentException: Request header is too large
    at org.apache.coyote.http11.Http11InputBuffer.fill(Http11InputBuffer.java:777)
```

**Cause:** Browser sending large cookies or headers that exceed default Tomcat limit (8KB)

**✅ Solution:**

The project now includes `application.properties` with increased header size limits:

```properties
server.max-http-request-header-size=65536  # 64KB
server.max-http-header-size=65536
server.tomcat.max-http-header-size=65536
```

**If still experiencing issues:**

1. **Clear browser cookies for localhost:8080**
   - Chrome: DevTools → Application → Cookies → localhost:8080 → Delete all
   - Firefox: DevTools → Storage → Cookies → localhost:8080 → Delete all
   - Safari: Develop → Show Web Inspector → Storage → Cookies

2. **Try incognito/private browsing mode**
   - Opens fresh session without existing cookies
   - Chrome: Cmd+Shift+N (Mac) / Ctrl+Shift+N (Windows)
   - Firefox: Cmd+Shift+P (Mac) / Ctrl+Shift+P (Windows)

3. **Restart the agent**
   - Stop: Press `Ctrl+C` in terminal
   - Start: `./src/main/resources/scripts/run-poet-and-translator.sh`

4. **Clear browser cache**
   - May have cached old configuration
   - Hard refresh: Cmd+Shift+R (Mac) / Ctrl+Shift+R (Windows)

---

### ❌ Issue: Port 8080 Already in Use

**Error Message:**
```
Port 8080 is already in use
```

**✅ Solution:**

```bash
# Use the kill script
./src/main/resources/scripts/kill-port-8080.sh

# Or manually
lsof -ti:8080 | xargs kill -9
```

---

### ❌ Issue: API Key Not Valid

**Error Message:**
```
API key not valid
```

**✅ Solution:**

1. **Check .env file exists:**
   ```bash
   ls -la .env
   ```

2. **Verify GOOGLE_API_KEY is set:**
   ```bash
   cat .env | grep GOOGLE_API_KEY
   ```

3. **Get API key from:** https://aistudio.google.com/apikey

4. **Ensure .env format is correct:**
   ```
   GOOGLE_API_KEY=your_actual_key_here
   GOOGLE_GENAI_USE_VERTEXAI=FALSE
   ```

5. **Restart using the shell script** (don't use Maven directly):
   ```bash
   ./src/main/resources/scripts/run-poet-and-translator.sh
   ```

---

### ❌ Issue: Poem Not Translated

**Symptom:** Only English poem shown, no French translation

**Possible Causes:**

1. **Placeholder not replaced:**
   - Check `{poem}` is spelled correctly in translator agent
   - Verify poet agent has `.outputKey("poem")`

2. **Sequential order broken:**
   - Ensure `SequentialAgent.builder().subAgents(poet, translator)`
   - Order matters: poet must be first

**✅ Solution:**

Check the implementation:
```java
// Poet must have outputKey
.outputKey("poem")

// Translator must reference correct placeholder
.instruction("""
    ...
    {poem}
    """)

// Sequential agent must have correct order
.subAgents(poet, translator)  // poet first!
```

---

### ❌ Issue: French Translation Doesn't Rhyme

**Symptom:** Translation is accurate but loses rhyme structure

**✅ Solutions:**

1. **Emphasize rhyme in instructions:**
   ```java
   .instruction("""
       As an expert English-French translator,
       your role is to translate the following poem into French.
       
       IMPORTANT: The French translation MUST maintain the rhyme scheme.
       Even if you need to adapt some words, prioritize rhyming.
       
       {poem}
       """)
   ```

2. **Try a more capable model:**
   ```java
   .model("gemini-2.5-pro")  // Better at creative tasks
   ```

3. **Request specific rhyme scheme:**
   ```
   User: "Write an ABAB rhyme scheme poem about nature"
   ```

4. **Regenerate:** Try the same request again (LLM output varies)

---

### ❌ Issue: Poems Too Long

**Symptom:** Poems are 20+ lines instead of short verses

**✅ Solution:**

Update poet agent instructions:
```java
.instruction("""
    You are a talented poet,
    who writes short and beautiful poems.
    
    IMPORTANT: Keep poems to 4-8 lines maximum.
    Focus on quality and imagery rather than length.
    """)
```

---

### ❌ Issue: Timeout / Slow Response

**Symptom:** Agent takes >30 seconds or times out

**Possible Causes:**
- Complex poem request
- Model latency
- Network issues

**✅ Solutions:**

1. **Simplify request:**
   ```
   Instead of: "Write an epic 20-line poem..."
   Try: "Write a short poem about..."
   ```

2. **Check timeout configuration** (already set to 10 minutes):
   ```properties
   spring.mvc.async.request-timeout=600000
   ```

3. **Check network connectivity:**
   ```bash
   ping google.com
   ```

4. **Verify API quota:** Check Google AI Studio for rate limits

---

### ❌ Issue: Browser Shows "Cannot Connect"

**Symptom:** Browser can't reach localhost:8080

**✅ Solution:**

1. **Verify agent is running:**
   - Check terminal for "Tomcat started on port 8080"
   - Look for this message: `Started PoetAndTranslator in X seconds`

2. **Check correct URL:**
   ```
   http://localhost:8080
   NOT https://localhost:8080 (no SSL)
   ```

3. **Check firewall settings:**
   - macOS: System Preferences → Security → Firewall
   - Allow Java/Maven to accept incoming connections

4. **Try 127.0.0.1 instead:**
   ```
   http://127.0.0.1:8080
   ```

---

### ❌ Issue: WebSocket Errors

**Error Message:**
```
WebSocket connection failed
```

**✅ Solution:**

WebSocket buffer size already configured (10MB):
```xml
<org.apache.tomcat.websocket.DEFAULT_BUFFER_SIZE>10485760</org.apache.tomcat.websocket.DEFAULT_BUFFER_SIZE>
```

If still having issues:
1. Check browser console for specific WebSocket errors
2. Disable browser extensions that might block WebSockets
3. Try different browser
4. Check proxy settings (proxies may block WebSocket)

---

### ❌ Issue: Compilation Errors

**Error Message:**
```
[ERROR] Failed to compile
```

**✅ Solution:**

1. **Clean and recompile:**
   ```bash
   mvn clean compile
   ```

2. **Check Java version:**
   ```bash
   java -version  # Should be 17+
   ```

3. **Verify dependencies:**
   ```bash
   mvn dependency:tree
   ```

4. **Check for syntax errors:**
   - Look at error message for file and line number
   - Common issues: missing semicolons, bracket mismatches

---

## Debugging Workflow

### Step 1: Check Logs

**Terminal Output:**
```
✓ Environment loaded from .env file
[INFO] Starting PoetAndTranslator...
[INFO] Tomcat started on port 8080
[INFO] Started PoetAndTranslator in X seconds
```

**Web UI (http://localhost:8080):**
- Click "Events" tab
- See agent execution flow
- Check for error messages

### Step 2: Verify Configuration

```bash
# Check .env file
cat .env

# Check application.properties was compiled
ls target/classes/application.properties

# Check agent class was compiled
ls target/classes/com/example/agent/PoetAndTranslator.class
```

### Step 3: Test Basic Functionality

```
Simple test: "Write a short poem about a cat"
Expected: English poem + French translation
```

### Step 4: Check Agent Flow

In Web UI events, look for:
1. `poet-agent` execution
2. Output saved to `poem` key
3. `translator-agent` execution
4. Input received from `{poem}` placeholder
5. Output saved to `translated-poem` key

---

## Performance Optimization

### If responses are slow:

1. **Use flash model** (already configured):
   ```java
   .model("gemini-2.5-flash")  // Faster than pro
   ```

2. **Simplify instructions:**
   - Remove unnecessary details
   - Keep instructions focused

3. **Limit poem length:**
   - Add "4-8 lines" constraint
   - Avoid requests for epic poems

---

## Getting Help

If issues persist:

1. **Check agent logs** in terminal
2. **Check browser console** (F12 → Console tab)
3. **Verify environment setup:**
   - `.env` file present
   - API key valid
   - Port 8080 free

4. **Try other agents** to isolate issue:
   ```bash
   ./src/main/resources/scripts/run-stock-ticker.sh
   ```

5. **Review documentation:**
   - `ai_docs/POET_TRANSLATOR_SEQUENTIAL.md`
   - `ai_docs/POET_TRANSLATOR_QUICKSTART.md`
   - `README.md`

---

## Quick Fixes Checklist

- [ ] `.env` file exists with valid GOOGLE_API_KEY
- [ ] Port 8080 is available
- [ ] Browser cookies cleared for localhost:8080
- [ ] Agent started with shell script (not Maven directly)
- [ ] Using latest compiled version (mvn clean compile)
- [ ] Browser cache cleared / hard refresh
- [ ] Firewall allows connections to port 8080
- [ ] Java 17+ installed and configured
- [ ] Internet connection working

---

## Success Indicators

When everything is working correctly:

✅ Terminal shows: `Started PoetAndTranslator in X seconds`  
✅ Browser loads: http://localhost:8080  
✅ Can send messages in the UI  
✅ Poet agent creates English poem  
✅ Translator agent creates French translation  
✅ Both outputs visible in response  
✅ Response time < 15 seconds  
✅ No errors in terminal or browser console  

---

**Happy debugging! 🔧✅**

