#!/bin/bash

# Script to run the CodeRefiner agent with environment variables from .env file
#
# This agent demonstrates the LoopAgent pattern for iterative refinement:
# 1. A code generator agent creates Python code based on user request
# 2. A code reviewer agent reviews the code and provides feedback
# 3. The loop continues until code is perfect or maxIterations is reached
# 4. A final presenter displays the polished code
#
# Why this script is needed:
# The Google GenAI SDK requires environment variables to be set BEFORE the JVM starts.
# This script exports variables from .env to the shell session, which then passes them
# to Maven and the Java process, preventing the "API key not valid" error.

# Get the project root directory (parent directories up from this script location)
# This script is at: src/main/resources/scripts/
# We need to go up 4 levels to reach the project root
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../../../" && pwd)"
ENV_FILE="$PROJECT_ROOT/.env"

# Check if .env file exists in the project root
if [ -f "$ENV_FILE" ]; then
    # Load and export all variables from .env file:
    # - cat $ENV_FILE: read the file
    # - grep -v '^#': filter out comment lines
    # - xargs: convert to KEY=VALUE format
    # - export: make variables available to child processes (Maven/Java)
    export $(cat "$ENV_FILE" | grep -v '^#' | xargs)
    echo "✓ Environment variables loaded from $ENV_FILE"
else
    echo "✗ .env file not found at $ENV_FILE"
    echo "  Please create a .env file in the project root or copy from .env.example"
    exit 1
fi

# Change to project root directory for Maven execution
cd "$PROJECT_ROOT"

# Run the CodeRefiner agent
echo "Starting CodeRefiner agent..."
echo "Web UI will be available at: http://localhost:8080"
echo ""

mvn compile exec:java -Dexec.mainClass=com.example.agent.CodeRefiner

