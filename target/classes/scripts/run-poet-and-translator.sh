#!/bin/bash

# Script to run the PoetAndTranslator agent with environment variables from .env file
#
# This agent demonstrates the SequentialAgent pattern where:
# 1. A poet agent creates a poem in English
# 2. A translator agent converts it to French while maintaining rhyme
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

echo "Starting PoetAndTranslator agent..."
echo "Once running, open http://localhost:8080 in your browser to interact with the agent."
echo ""
echo "Try asking: 'Write me a poem about nature'"
echo "The agent will first create a poem in English, then translate it to French."
echo ""

# Run the PoetAndTranslator agent
mvn compile exec:java -Dexec.mainClass=com.example.agent.PoetAndTranslator

