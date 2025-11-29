#!/bin/bash

# Script to run the CompanyDetective agent with environment variables from .env file
#
# This agent demonstrates combining ParallelAgent and SequentialAgent patterns:
# 1. Three research agents run in parallel (company profiler, news finder, financial analyst)
# 2. A report compiler synthesizes all results into a comprehensive market research report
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

# Change to project root before running Maven
cd "$PROJECT_ROOT"

echo "Starting CompanyDetective agent..."
echo "Once running, open http://localhost:8080 in your browser to interact with the agent."
echo ""
echo "Try asking: 'Research information about Tesla' or 'Tell me about Apple Inc.'"
echo "The agent will run three research tasks in parallel, then compile a comprehensive report."
echo ""

# Run the CompanyDetective agent
mvn compile exec:java -Dexec.mainClass=com.example.agent.CompanyDetective

