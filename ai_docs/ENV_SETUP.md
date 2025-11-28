# Environment Variables Setup Guide

## Why Use .env Files?

Instead of manually running `export GOOGLE_API_KEY=...` every time you open a new terminal, you can store your API keys and configuration in a `.env` file. This approach:

- ✅ Keeps sensitive credentials out of version control (via `.gitignore`)
- ✅ Makes it easy to switch between different API keys
- ✅ Follows the [12-factor app](https://12factor.net/) methodology
- ✅ Works consistently across team members

## Setup Steps

### 1. Create Your .env File

Copy the example file and add your actual API key:

```bash
cp .env.example .env
```

Then edit `.env` and replace `your_actual_api_key_here` with your actual API key from [Google AI Studio](https://aistudio.google.com/apikey).

### 2. Run Your Agent

Use one of these methods:

**Method A: Using the provided script (Recommended)**
```bash
./run-science-teacher.sh
```

**Method B: Manually sourcing the .env file**
```bash
set -a; source .env; set +a
mvn compile exec:java -Dexec.mainClass="com.example.agent.ScienceTeacher"
```

**Method C: One-liner**
```bash
(set -a; source .env; set +a; mvn compile exec:java -Dexec.mainClass="com.example.agent.ScienceTeacher")
```

## How It Works in Java

While the `.env` file is loaded using the shell commands above, the Java code also includes the `dotenv-java` library as a backup mechanism. However, due to Java's security model, the most reliable way to pass environment variables is through the shell before starting the JVM.

The `EnvLoader` utility class attempts to:
1. Load variables from `.env` using the dotenv-java library
2. Set them as System properties
3. Attempt to inject them into the environment (may fail on newer Java versions due to module restrictions)

## Security Best Practices

- ✅ **Never commit `.env`** - It's already in `.gitignore`
- ✅ **Use `.env.example`** - Commit this as a template (without real keys)
- ✅ **Rotate keys regularly** - Get new keys from Google AI Studio
- ✅ **Use different keys** - For development vs. production

## Troubleshooting

### "API key not valid" Error

This means the environment variable isn't being picked up. Try:

1. Verify your `.env` file exists:
   ```bash
   cat .env
   ```

2. Check the API key is correct (no extra spaces/quotes)

3. Make sure you're sourcing the `.env` file before running Maven:
   ```bash
   set -a; source .env; set +a
   echo $GOOGLE_API_KEY  # Should print your key
   ```

4. If using an IDE, you may need to restart it after modifying `.env`

### Environment Variable Not Found

The Java process only sees environment variables that existed when it started. You must:
- Source the `.env` file in the same terminal session
- Or use the `run-science-teacher.sh` script which does this automatically

## Alternative: IDE Configuration

If you're using IntelliJ IDEA:
1. Go to Run → Edit Configurations
2. Select your application
3. Under "Environment variables", click the folder icon
4. Load variables from `.env` file or add them manually

